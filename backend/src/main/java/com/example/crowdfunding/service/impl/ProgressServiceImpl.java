package com.example.crowdfunding.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.example.crowdfunding.common.ResultCode;
import com.example.crowdfunding.dto.ProgressCreateDTO;
import com.example.crowdfunding.entity.Progress;
import com.example.crowdfunding.entity.Project;
import com.example.crowdfunding.entity.User;
import com.example.crowdfunding.exception.BusinessException;
import com.example.crowdfunding.mapper.ProgressMapper;
import com.example.crowdfunding.mapper.ProjectMapper;
import com.example.crowdfunding.mapper.SupporterMapper;
import com.example.crowdfunding.mapper.UserMapper;
import com.example.crowdfunding.service.MessageService;
import com.example.crowdfunding.service.ProgressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * 进度Service实现类
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@Slf4j
@Service
public class ProgressServiceImpl implements ProgressService {
    
    @Autowired
    private ProgressMapper progressMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private SupporterMapper supporterMapper;
    
    @Autowired
    private MessageService messageService;
    
    @Override
    @Transactional
    public void createProgress(Long userId, ProgressCreateDTO dto) {
        // 查询项目
        Project project = projectMapper.selectById(dto.getProjectId());
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 验证权限（发起人或管理员）
        User user = userMapper.selectById(userId);
        if (!project.getCreatorId().equals(userId) && !"admin".equals(user.getRole())) {
            throw new BusinessException(ResultCode.NOT_PROJECT_CREATOR);
        }
        
        // 验证项目状态和进度阶段顺序
        validateProgressStage(project, dto.getStage());
        
        // 创建进度记录
        Progress progress = new Progress();
        BeanUtil.copyProperties(dto, progress);
        
        // 如果是发货阶段且没有提供物流单号，自动生成
        if ("shipping".equals(dto.getStage()) && (dto.getLogisticsNo() == null || dto.getLogisticsNo().isEmpty())) {
            progress.setLogisticsNo(generateLogisticsNo());
        }
        
        int result = progressMapper.insert(progress);
        if (result <= 0) {
            throw new BusinessException("进度记录创建失败");
        }
        
        // 更新项目状态
        updateProjectStatus(project, dto.getStage());
        
        log.info("用户[{}]为项目[{}]创建了进度记录，阶段：{}", userId, dto.getProjectId(), dto.getStage());
        
        // 发送通知给所有支持者
        sendProgressNotification(project, dto.getStage(), dto.getDescription(), progress.getLogisticsNo());
    }
    
    @Override
    @Transactional
    public void updateProgress(Long userId, Long progressId, ProgressCreateDTO dto) {
        // 查询进度记录
        Progress progress = progressMapper.selectById(progressId);
        if (progress == null) {
            throw new BusinessException("进度记录不存在");
        }
        
        // 查询项目
        Project project = projectMapper.selectById(progress.getProjectId());
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 验证权限
        User user = userMapper.selectById(userId);
        if (!project.getCreatorId().equals(userId) && !"admin".equals(user.getRole())) {
            throw new BusinessException(ResultCode.NOT_PROJECT_CREATOR);
        }
        
        // 更新进度记录
        progress.setDescription(dto.getDescription());
        progress.setImageUrls(dto.getImageUrls());
        progress.setLogisticsNo(dto.getLogisticsNo());
        progress.setEstimatedTime(dto.getEstimatedTime());
        
        int result = progressMapper.updateById(progress);
        if (result <= 0) {
            throw new BusinessException("进度记录更新失败");
        }
        
        log.info("用户[{}]更新了进度记录[{}]", userId, progressId);
    }
    
    @Override
    @Transactional
    public void deleteProgress(Long userId, Long progressId) {
        // 查询进度记录
        Progress progress = progressMapper.selectById(progressId);
        if (progress == null) {
            throw new BusinessException("进度记录不存在");
        }
        
        // 查询项目
        Project project = projectMapper.selectById(progress.getProjectId());
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 验证权限
        User user = userMapper.selectById(userId);
        if (!project.getCreatorId().equals(userId) && !"admin".equals(user.getRole())) {
            throw new BusinessException(ResultCode.NOT_PROJECT_CREATOR);
        }
        
        int result = progressMapper.deleteById(progressId);
        if (result <= 0) {
            throw new BusinessException("进度记录删除失败");
        }
        
        log.info("用户[{}]删除了进度记录[{}]", userId, progressId);
    }
    
    @Override
    public List<Progress> getProjectProgress(Long projectId) {
        return progressMapper.selectByProjectId(projectId);
    }
    
    @Override
    public Progress getProgressDetail(Long progressId) {
        Progress progress = progressMapper.selectById(progressId);
        if (progress == null) {
            throw new BusinessException("进度记录不存在");
        }
        return progress;
    }
    
    /**
     * 验证进度阶段顺序
     */
    private void validateProgressStage(Project project, String newStage) {
        String status = project.getStatus();
        
        // 只有成功或producing/shipped状态的项目才能更新进度
        if ("design_confirm".equals(newStage)) {
            // 设计稿确认：项目必须是success状态
            if (!"success".equals(status)) {
                throw new BusinessException("项目必须是众筹成功状态才能确认设计稿");
            }
            // 不能重复确认设计稿
            Progress existing = progressMapper.selectByProjectIdAndStage(project.getId(), "design_confirm");
            if (existing != null) {
                throw new BusinessException("设计稿已确认，不能重复确认");
            }
        } else if ("producing".equals(newStage)) {
            // 生产中：项目必须已确认设计稿
            if (!"producing".equals(status)) {
                throw new BusinessException("项目必须先确认设计稿");
            }
            // producing阶段可以多次更新
        } else if ("shipping".equals(newStage)) {
            // 发货：项目必须是producing状态
            if (!"producing".equals(status)) {
                throw new BusinessException("项目必须在生产中状态才能发货");
            }
        }
    }
    
    /**
     * 根据进度阶段更新项目状态
     */
    private void updateProjectStatus(Project project, String stage) {
        String newStatus = null;
        
        if ("design_confirm".equals(stage)) {
            // 设计稿确认后，项目进入制作中状态
            newStatus = "producing";
        } else if ("shipping".equals(stage)) {
            // 发货后，项目进入已发货状态
            newStatus = "shipped";
        }
        
        if (newStatus != null) {
            project.setStatus(newStatus);
            project.setUpdateTime(LocalDateTime.now());
            projectMapper.updateById(project);
            log.info("项目[{}]状态更新为：{}", project.getId(), newStatus);
        }
    }
    
    /**
     * 生成物流单号
     */
    private String generateLogisticsNo() {
        // 格式：YD + 时间戳(14位) + 随机数(6位)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        int random = 100000 + new Random().nextInt(900000);
        return "YD" + timestamp + random;
    }
    
    /**
     * 发送进度通知给所有支持者
     */
    private void sendProgressNotification(Project project, String stage, String description, String logisticsNo) {
        try {
            String title;
            String content;
            
            switch (stage) {
                case "design_confirm":
                    title = "项目进度更新";
                    content = String.format("项目「%s」已确认设计稿，即将进入生产阶段！", project.getTitle());
                    break;
                case "producing":
                    title = "项目进度更新";
                    content = String.format("项目「%s」生产进度更新：%s", project.getTitle(), description);
                    break;
                case "shipping":
                    title = "发货通知";
                    content = String.format("好消息！您支持的项目「%s」已发货，物流单号：%s", project.getTitle(), logisticsNo);
                    break;
                default:
                    return;
            }
            
            // 查询所有支持该项目的用户
            List<Long> supporterIds = supporterMapper.selectDistinctUserIdsByProject(project.getId());
            
            // 批量发送通知
            for (Long supporterId : supporterIds) {
                messageService.sendMessage(supporterId, "progress_update", title, content, project.getId());
            }
            
            // 也通知项目发起人
            messageService.sendMessage(project.getCreatorId(), "progress_update", title, content, project.getId());
            
            log.info("已向{}位用户发送进度通知", supporterIds.size() + 1);
        } catch (Exception e) {
            log.error("发送进度通知失败", e);
            // 不影响主流程
        }
    }
    
}
