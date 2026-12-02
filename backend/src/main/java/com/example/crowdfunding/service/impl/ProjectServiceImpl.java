package com.example.crowdfunding.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.ResultCode;
import com.example.crowdfunding.dto.ProjectCreateDTO;
import com.example.crowdfunding.dto.ProjectUpdateDTO;
import com.example.crowdfunding.entity.Project;
import com.example.crowdfunding.entity.User;
import com.example.crowdfunding.exception.BusinessException;
import com.example.crowdfunding.mapper.ProjectMapper;
import com.example.crowdfunding.mapper.UserMapper;
import com.example.crowdfunding.service.ProjectService;
import com.example.crowdfunding.vo.ProjectDetailVO;
import com.example.crowdfunding.vo.ProjectVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 项目Service实现类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Slf4j
@Service
public class ProjectServiceImpl implements ProjectService {
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private com.example.crowdfunding.service.MessageService messageService;
    
    @Autowired
    private com.example.crowdfunding.service.OrderService orderService;
    
    @Override
    @Transactional
    public void createProject(Long userId, ProjectCreateDTO dto) {
        // 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 创建项目对象
        Project project = new Project();
        BeanUtil.copyProperties(dto, project);
        
        // 设置项目信息
        project.setCreatorId(userId);
        project.setStatus("pending"); // 初始状态为待审核
        project.setCurrentAmount(BigDecimal.ZERO);
        project.setCurrentSupporters(0);
        
        // 计算目标金额
        BigDecimal targetAmount = dto.getUnitPrice()
                .multiply(new BigDecimal(dto.getMinSupporters()));
        project.setTargetAmount(targetAmount);
        
        // 设置创建时间
        project.setCreateTime(LocalDateTime.now());
        project.setUpdateTime(LocalDateTime.now());
        
        // 插入数据库
        int result = projectMapper.insert(project);
        if (result <= 0) {
            throw new BusinessException("项目创建失败，请稍后重试");
        }
        
        log.info("用户[{}]创建了项目[{}]", userId, project.getId());
    }
    
    @Override
    @Transactional
    public void updateProject(Long userId, Long projectId, ProjectUpdateDTO dto) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 验证权限（管理员可以修改任何项目）
        User user = userMapper.selectById(userId);
        if (!project.getCreatorId().equals(userId) && !"admin".equals(user.getRole())) {
            throw new BusinessException(ResultCode.NOT_PROJECT_CREATOR);
        }
        
        // 更新项目信息
        BeanUtil.copyProperties(dto, project, "id", "creatorId", "status", "currentAmount", "currentSupporters");
        
        // 如果单价或最低成团人数有更新，重新计算目标金额
        if (dto.getUnitPrice() != null || dto.getMinSupporters() != null) {
            BigDecimal unitPrice = dto.getUnitPrice() != null ? dto.getUnitPrice() : project.getUnitPrice();
            Integer minSupporters = dto.getMinSupporters() != null ? dto.getMinSupporters() : project.getMinSupporters();
            project.setTargetAmount(unitPrice.multiply(new BigDecimal(minSupporters)));
        }
        
        project.setUpdateTime(LocalDateTime.now());
        
        int result = projectMapper.updateById(project);
        if (result <= 0) {
            throw new BusinessException("项目修改失败，请稍后重试");
        }
        
        log.info("用户[{}]修改了项目[{}]", userId, projectId);
    }
    
    @Override
    @Transactional
    public void deleteProject(Long userId, Long projectId) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 验证权限（管理员可以删除任何项目）
        User user = userMapper.selectById(userId);
        if (!project.getCreatorId().equals(userId) && !"admin".equals(user.getRole())) {
            throw new BusinessException(ResultCode.NOT_PROJECT_CREATOR);
        }
        
        int result = projectMapper.deleteById(projectId);
        if (result <= 0) {
            throw new BusinessException("项目删除失败，请稍后重试");
        }
        
        log.info("用户[{}]删除了项目[{}]", userId, projectId);
    }
    
    @Override
    @Transactional
    public void submitForAudit(Long userId, Long projectId) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 验证权限
        if (!project.getCreatorId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_PROJECT_CREATOR);
        }
        
        // 只有待审核状态可以提交审核
        if (!"pending".equals(project.getStatus())) {
            throw new BusinessException("项目已提交审核，请勿重复提交");
        }
        
        // 这里可以添加项目完整性检查
        if (project.getDesignImg() == null || project.getDesignImg().isEmpty()) {
            throw new BusinessException("请先上传设计图");
        }
        
        log.info("用户[{}]提交项目[{}]审核", userId, projectId);
    }
    
    @Override
    @Transactional
    public void auditProject(Long projectId, Boolean approved, String reason) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 只有待审核状态可以审核
        if (!"pending".equals(project.getStatus())) {
            throw new BusinessException("项目不是待审核状态");
        }
        
        String messageTitle;
        String messageContent;
        
        if (approved) {
            // 审核通过，更新为众筹中
            project.setStatus("crowdfunding");
            project.setStartTime(LocalDateTime.now());
            // 默认众筹30天（可以从项目中获取）
            project.setEndTime(LocalDateTime.now().plusDays(30));
            log.info("项目[{}]审核通过，开始众筹", projectId);
            
            // 创建审核通过通知
            messageTitle = "项目审核通过";
            messageContent = String.format("您的项目「%s」已通过审核，现已进入众筹阶段！", project.getTitle());
        } else {
            // 审核不通过，状态改为rejected
            project.setStatus("rejected");
            project.setAuditReason(reason);
            log.info("项目[{}]审核不通过，原因：{}", projectId, reason);
            
            // 创建审核驳回通知
            messageTitle = "项目审核未通过";
            messageContent = String.format("您的项目「%s」未通过审核。驳回原因：%s", 
                project.getTitle(), reason != null ? reason : "未填写");
        }
        
        project.setUpdateTime(LocalDateTime.now());
        
        int result = projectMapper.updateById(project);
        if (result <= 0) {
            throw new BusinessException("审核操作失败，请稍后重试");
        }
        
        // 发送消息通知给项目发起人
        try {
            messageService.sendMessage(
                project.getCreatorId(),
                "audit",
                messageTitle,
                messageContent,
                projectId
            );
        } catch (Exception e) {
            log.error("发送审核通知失败", e);
            // 不影响主流程
        }
    }
    
    @Override
    public ProjectDetailVO getProjectDetail(Long projectId, Long userId) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 查询发起人信息
        User creator = userMapper.selectById(project.getCreatorId());
        
        // 转换为VO
        ProjectDetailVO vo = new ProjectDetailVO();
        BeanUtil.copyProperties(project, vo);
        
        if (creator != null) {
            vo.setCreatorName(creator.getRealName());
            vo.setCreatorDepartment(creator.getDepartment());
            vo.setCreatorPhone(creator.getPhone());
        }
        
        // 计算众筹进度百分比
        if (project.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            int percentage = project.getCurrentAmount()
                    .multiply(new BigDecimal(100))
                    .divide(project.getTargetAmount(), 0, BigDecimal.ROUND_DOWN)
                    .intValue();
            vo.setProgressPercentage(percentage); // 允许超过100%
        } else {
            vo.setProgressPercentage(0);
        }
        
        // 计算剩余天数
        if (project.getEndTime() != null && "crowdfunding".equals(project.getStatus())) {
            long days = ChronoUnit.DAYS.between(LocalDateTime.now(), project.getEndTime());
            vo.setDaysLeft((int) Math.max(days, 0));
        }
        
        // TODO: 查询当前用户是否已支持（需要supporter表）
        vo.setHasSupported(false);
        vo.setSupportQuantity(0);
        
        return vo;
    }
    
    @Override
    public PageResult<ProjectVO> getProjectList(Integer page, Integer size, String status,
                                                 String department, String grade, String keyword,
                                                 Long currentUserId, String currentUserRole) {
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 调试日志
        log.info("查询项目列表 - 状态:{}, 当前用户ID:{}, 当前用户角色:{}", status, currentUserId, currentUserRole);
        
        // 权限控制：待审核项目只有发起者和管理员可见
        Long creatorIdFilter = null;
        boolean filterPendingInResult = false; // 是否需要在结果中过滤待审核项目
        
        if ("pending".equals(status)) {
            // 明确查询待审核项目
            if ("admin".equals(currentUserRole)) {
                // 管理员：可以看到所有待审核项目
                creatorIdFilter = null;
                log.info("管理员权限 - 查询所有待审核项目");
            } else if (currentUserId != null) {
                // 已登录普通用户：只能看到自己发起的待审核项目
                creatorIdFilter = currentUserId;
                log.info("普通用户权限 - 只查询用户[{}]发起的待审核项目", currentUserId);
            } else {
                // 未登录用户：不能看到任何待审核项目，返回空列表
                log.info("未登录用户 - 返回空列表");
                PageResult<ProjectVO> pageResult = new PageResult<>(0L, new ArrayList<>());
                pageResult.setPage(page);
                pageResult.setSize(size);
                pageResult.calculatePages();
                return pageResult;
            }
        } else {
            // 查询其他状态或全部状态时
            // 非管理员不应该看到其他人的待审核项目
            if (!"admin".equals(currentUserRole)) {
                filterPendingInResult = true;
                log.info("非管理员用户查询非待审核状态 - 需要过滤结果中其他人的待审核项目");
            }
        }
        
        // 查询项目列表
        log.info("执行查询 - creatorIdFilter: {}, 需要过滤结果: {}", creatorIdFilter, filterPendingInResult);
        List<Project> projectList = projectMapper.selectByPage(offset, size, status, department, grade, keyword, creatorIdFilter);
        
        // 如果需要过滤待审核项目
        if (filterPendingInResult) {
            final Long userId = currentUserId;
            projectList = projectList.stream()
                    .filter(project -> {
                        // 保留非待审核项目
                        if (!"pending".equals(project.getStatus())) {
                            return true;
                        }
                        // 待审核项目：只保留自己发起的
                        boolean isOwn = userId != null && userId.equals(project.getCreatorId());
                        if (!isOwn) {
                            log.debug("过滤掉其他用户的待审核项目 - ID:{}, 发起人:{}", project.getId(), project.getCreatorId());
                        }
                        return isOwn;
                    })
                    .collect(Collectors.toList());
            log.info("过滤后剩余项目数量: {}", projectList.size());
        }
        
        // 查询总数（注意：这里的总数可能不准确，因为过滤是在应用层做的）
        Long total = projectMapper.countProjects(status, department, grade, keyword, creatorIdFilter);
        
        // 如果需要过滤，重新计算总数
        if (filterPendingInResult) {
            total = (long) projectList.size();
        }
        
        log.info("查询结果 - 总数:{}, 当前页数量:{}", total, projectList.size());
        
        // 转换为VO
        List<ProjectVO> voList = projectList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构造分页结果
        PageResult<ProjectVO> pageResult = new PageResult<>(total, voList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    public PageResult<ProjectVO> getMyProjects(Long userId, Integer page, Integer size, String status) {
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 查询我的项目
        List<Project> projectList = projectMapper.selectByPage(offset, size, status, null, null, null, userId);
        
        // 查询总数
        Long total = projectMapper.countProjects(status, null, null, null, userId);
        
        // 转换为VO
        List<ProjectVO> voList = projectList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构造分页结果
        PageResult<ProjectVO> pageResult = new PageResult<>(total, voList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    public PageResult<ProjectVO> getPendingProjects(Integer page, Integer size) {
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 查询待审核项目
        List<Project> projectList = projectMapper.selectPendingProjects(offset, size);
        
        // 查询总数
        Long total = projectMapper.countPendingProjects();
        
        // 转换为VO
        List<ProjectVO> voList = projectList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构造分页结果
        PageResult<ProjectVO> pageResult = new PageResult<>(total, voList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    @Transactional
    public void updateProjectProgress(Long projectId) {
        // TODO: 查询supporter表统计当前已筹金额和支持人数
        // 这个方法在开发众筹支持模块后实现
        log.info("更新项目[{}]的众筹进度", projectId);
    }
    
    @Override
    @Transactional
    public void checkAndUpdateCrowdfundingStatus() {
        log.info("开始检查众筹项目状态...");
        
        // 查询所有众筹中的项目
        List<Project> crowdfundingProjects = projectMapper.selectCrowdfundingProjects();
        
        LocalDateTime now = LocalDateTime.now();
        
        for (Project project : crowdfundingProjects) {
            boolean needUpdate = false;
            String newStatus = null;
            
            // 检查是否到期
            if (project.getEndTime().isBefore(now)) {
                // 众筹期结束，判断是否成功
                if (project.getCurrentSupporters() >= project.getMinSupporters()) {
                    // 达到最低人数，众筹成功
                    newStatus = "success";
                    log.info("项目[{}]众筹成功！当前支持人数：{}，最低人数：{}", 
                            project.getId(), project.getCurrentSupporters(), project.getMinSupporters());
                } else {
                    // 未达到最低人数，众筹失败
                    newStatus = "failed";
                    log.info("项目[{}]众筹失败。当前支持人数：{}，最低人数：{}", 
                            project.getId(), project.getCurrentSupporters(), project.getMinSupporters());
                    
                    // 处理退款
                    try {
                        orderService.refundProjectOrders(project.getId(), "众筹失败，未达到最低成团人数");
                    } catch (Exception e) {
                        log.error("项目[{}]退款处理失败", project.getId(), e);
                    }
                }
                needUpdate = true;
            }
            // 也可以在众筹期内提前成团
            else if (project.getCurrentSupporters() >= project.getMinSupporters()) {
                // 提前达到最低人数，可以选择立即成功或继续众筹
                // 这里选择继续众筹直到结束
                log.info("项目[{}]已达到最低成团人数，继续众筹中", project.getId());
            }
            
            // 更新项目状态
            if (needUpdate) {
                project.setStatus(newStatus);
                project.setUpdateTime(now);
                projectMapper.updateById(project);
            }
        }
        
        log.info("众筹项目状态检查完成，共检查{}个项目", crowdfundingProjects.size());
    }
    
    @Override
    @Transactional
    public void markProjectSuccess(Long projectId, Long userId) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 验证权限（发起人或管理员）
        User user = userMapper.selectById(userId);
        if (!project.getCreatorId().equals(userId) && !"admin".equals(user.getRole())) {
            throw new BusinessException(ResultCode.NOT_PROJECT_CREATOR);
        }
        
        // 只有众筹中状态才能手动标记成功
        if (!"crowdfunding".equals(project.getStatus())) {
            throw new BusinessException("只有众筹中的项目才能标记为成功");
        }
        
        // 检查是否达到100%
        if (project.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            int percentage = project.getCurrentAmount()
                    .multiply(new BigDecimal(100))
                    .divide(project.getTargetAmount(), 0, BigDecimal.ROUND_DOWN)
                    .intValue();
            
            if (percentage < 100) {
                throw new BusinessException("众筹进度未达到100%，无法标记为成功");
            }
        }
        
        // 更新项目状态为成功
        project.setStatus("success");
        project.setUpdateTime(LocalDateTime.now());
        
        int result = projectMapper.updateById(project);
        if (result <= 0) {
            throw new BusinessException("操作失败，请稍后重试");
        }
        
        log.info("项目[{}]被用户[{}]手动标记为成功", projectId, userId);
        
        // 发送通知给项目发起人和所有支持者
        try {
            // 通知发起人
            messageService.sendMessage(
                project.getCreatorId(),
                "crowdfunding_result",
                "众筹提前成功",
                String.format("您的项目「%s」已提前达到目标，众筹成功！", project.getTitle()),
                projectId
            );
            
            // 通知所有支持者（需要查询supporter表）
            // TODO: 批量通知所有支持者
        } catch (Exception e) {
            log.error("发送成功通知失败", e);
            // 不影响主流程
        }
    }
    
    /**
     * 将Project实体转换为ProjectVO
     */
    private ProjectVO convertToVO(Project project) {
        ProjectVO vo = new ProjectVO();
        BeanUtil.copyProperties(project, vo);
        
        // 查询发起人姓名
        User creator = userMapper.selectById(project.getCreatorId());
        if (creator != null) {
            vo.setCreatorName(creator.getRealName());
        }
        
        // 计算众筹进度百分比
        if (project.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            int percentage = project.getCurrentAmount()
                    .multiply(new BigDecimal(100))
                    .divide(project.getTargetAmount(), 0, BigDecimal.ROUND_DOWN)
                    .intValue();
            vo.setProgressPercentage(percentage); // 允许超过100%
        } else {
            vo.setProgressPercentage(0);
        }
        
        // 计算剩余天数
        if (project.getEndTime() != null && "crowdfunding".equals(project.getStatus())) {
            long days = ChronoUnit.DAYS.between(LocalDateTime.now(), project.getEndTime());
            vo.setDaysLeft((int) Math.max(days, 0));
        }
        
        return vo;
    }
    
}

