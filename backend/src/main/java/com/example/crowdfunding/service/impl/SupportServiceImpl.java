package com.example.crowdfunding.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.ResultCode;
import com.example.crowdfunding.dto.SupportDTO;
import com.example.crowdfunding.entity.Project;
import com.example.crowdfunding.entity.Supporter;
import com.example.crowdfunding.entity.User;
import com.example.crowdfunding.exception.BusinessException;
import com.example.crowdfunding.mapper.ProjectMapper;
import com.example.crowdfunding.mapper.SupporterMapper;
import com.example.crowdfunding.mapper.UserMapper;
import com.example.crowdfunding.service.SupportService;
import com.example.crowdfunding.vo.SupportVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 支持Service实现类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Slf4j
@Service
public class SupportServiceImpl implements SupportService {
    
    @Autowired
    private SupporterMapper supporterMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private com.example.crowdfunding.service.OrderService orderService;
    
    @Autowired
    private com.example.crowdfunding.service.MessageService messageService;
    
    @Override
    @Transactional
    public void supportProject(Long userId, SupportDTO dto) {
        // 查询项目
        Project project = projectMapper.selectById(dto.getProjectId());
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 检查项目状态
        if (!"crowdfunding".equals(project.getStatus())) {
            throw new BusinessException(ResultCode.PROJECT_NOT_IN_CROWDFUNDING);
        }
        
        // 允许同一用户多次支持同一项目（已移除唯一约束检查）
        
        // 检查众筹是否已结束
        if (project.getEndTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("众筹已结束");
        }
        
        // 创建支持记录
        Supporter supporter = new Supporter();
        supporter.setUserId(userId);
        supporter.setProjectId(dto.getProjectId());
        supporter.setQuantity(dto.getQuantity());
        
        // 计算支付金额
        BigDecimal amount = project.getUnitPrice()
                .multiply(new BigDecimal(dto.getQuantity()));
        supporter.setAmount(amount);
        
        // 初始状态为待支付
        supporter.setPaymentStatus("unpaid");
        supporter.setSupportTime(LocalDateTime.now());
        
        // 插入数据库
        int result = supporterMapper.insert(supporter);
        if (result <= 0) {
            throw new BusinessException("支持失败，请稍后重试");
        }
        
        // 立即模拟支付（简化流程）
        supporter.setPaymentStatus("paid");
        supporterMapper.updatePaymentStatus(supporter.getId(), "paid");
        
        // 更新项目进度（已筹金额和支持人数）
        updateProjectProgress(dto.getProjectId());
        
        // 自动创建订单
        try {
            orderService.createOrder(userId, dto.getProjectId(), dto.getQuantity());
        } catch (Exception e) {
            log.error("创建订单失败", e);
            // 不影响支持流程，继续执行
        }
        
        // 发送通知给项目发起人
        try {
            User user = userMapper.selectById(userId);
            messageService.sendMessage(
                project.getCreatorId(),
                "support",
                "新增支持通知",
                String.format("用户「%s」支持了您的项目「%s」%d件", 
                    user.getRealName(), project.getTitle(), dto.getQuantity()),
                dto.getProjectId()
            );
        } catch (Exception e) {
            log.error("发送支持通知失败", e);
        }
        
        log.info("用户[{}]支持了项目[{}]，数量：{}，金额：{}", 
                userId, dto.getProjectId(), dto.getQuantity(), amount);
    }
    
    @Override
    @Transactional
    public void simulatePayment(Long userId, Long supportId) {
        // 查询支持记录
        Supporter supporter = supporterMapper.selectById(supportId);
        if (supporter == null) {
            throw new BusinessException("支持记录不存在");
        }
        
        // 验证权限
        if (!supporter.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        
        // 检查支付状态
        if ("paid".equals(supporter.getPaymentStatus())) {
            throw new BusinessException("已支付，请勿重复支付");
        }
        
        // 更新支付状态
        int result = supporterMapper.updatePaymentStatus(supportId, "paid");
        if (result <= 0) {
            throw new BusinessException("支付失败，请稍后重试");
        }
        
        // 更新项目进度
        updateProjectProgress(supporter.getProjectId());
        
        log.info("用户[{}]完成支付，支持记录ID：{}，金额：{}", 
                userId, supportId, supporter.getAmount());
    }
    
    @Override
    public PageResult<SupportVO> getMySupports(Long userId, Integer page, Integer size, String projectStatus) {
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 查询支持列表（返回Map类型，包含项目信息）
        List<Map<String, Object>> supportMapList = supporterMapper.selectMySupports(userId, offset, size, projectStatus);
        
        // 查询总数
        Long total = supporterMapper.countMySupports(userId, projectStatus);
        
        // 转换为VO
        List<SupportVO> voList = supportMapList.stream()
                .map(this::convertMapToVO)
                .collect(Collectors.toList());
        
        // 构造分页结果
        PageResult<SupportVO> pageResult = new PageResult<>(total, voList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    /**
     * 将Map转换为VO（从selectMySupports查询结果）
     */
    private SupportVO convertMapToVO(Map<String, Object> map) {
        SupportVO vo = new SupportVO();
        vo.setId(((Number) map.get("id")).longValue());
        vo.setUserId(((Number) map.get("userId")).longValue());
        vo.setProjectId(((Number) map.get("projectId")).longValue());
        vo.setQuantity((Integer) map.get("quantity"));
        vo.setAmount((BigDecimal) map.get("amount"));
        vo.setPaymentStatus((String) map.get("paymentStatus"));
        vo.setSupportTime((LocalDateTime) map.get("supportTime"));
        vo.setProjectTitle((String) map.get("projectTitle"));
        vo.setProjectDesignImg((String) map.get("designImg"));
        vo.setUnitPrice((BigDecimal) map.get("unitPrice"));
        vo.setProjectStatus((String) map.get("projectStatus"));
        return vo;
    }
    
    @Override
    public PageResult<SupportVO> getProjectSupporters(Long projectId, Integer page, Integer size) {
        // 检查项目是否存在
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 查询支持者列表
        List<Supporter> supporterList = supporterMapper.selectByProject(projectId, offset, size);
        
        // 查询总数
        Long total = supporterMapper.countByProject(projectId);
        
        // 转换为VO
        List<SupportVO> voList = supporterList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构造分页结果
        PageResult<SupportVO> pageResult = new PageResult<>(total, voList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    public SupportVO getSupportDetail(Long supportId) {
        Supporter supporter = supporterMapper.selectById(supportId);
        if (supporter == null) {
            throw new BusinessException("支持记录不存在");
        }
        return convertToVO(supporter);
    }
    
    @Override
    @Transactional
    public void processRefund(Long projectId) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 只有失败的项目才能退款
        if (!"failed".equals(project.getStatus())) {
            throw new BusinessException("项目未失败，无需退款");
        }
        
        // 查询所有已支付的支持记录
        List<Supporter> supporters = supporterMapper.selectAllByProject(projectId);
        
        int refundCount = 0;
        for (Supporter supporter : supporters) {
            if ("paid".equals(supporter.getPaymentStatus())) {
                // 更新为退款中
                supporterMapper.updatePaymentStatus(supporter.getId(), "refunding");
                refundCount++;
                
                // 模拟退款处理（实际项目中这里会调用支付接口）
                // 立即更新为已退款
                supporterMapper.updatePaymentStatus(supporter.getId(), "refunded");
            }
        }
        
        log.info("项目[{}]退款处理完成，共退款{}笔", projectId, refundCount);
    }
    
    /**
     * 更新项目进度（已筹金额和支持人数）
     */
    private void updateProjectProgress(Long projectId) {
        // 统计已筹金额
        BigDecimal currentAmount = supporterMapper.sumAmountByProject(projectId);
        
        // 统计支持人数
        Long currentSupporters = supporterMapper.countByProject(projectId);
        
        // 更新项目
        Project project = new Project();
        project.setId(projectId);
        project.setCurrentAmount(currentAmount);
        project.setCurrentSupporters(currentSupporters.intValue());
        project.setUpdateTime(LocalDateTime.now());
        
        int result = projectMapper.updateById(project);
        if (result > 0) {
            log.info("更新项目[{}]进度：已筹金额={}，支持人数={}", 
                    projectId, currentAmount, currentSupporters);
        }
    }
    
    /**
     * 将Supporter实体转换为SupportVO
     */
    private SupportVO convertToVO(Supporter supporter) {
        SupportVO vo = new SupportVO();
        BeanUtil.copyProperties(supporter, vo);
        
        // 查询用户信息
        User user = userMapper.selectById(supporter.getUserId());
        if (user != null) {
            vo.setUserName(user.getRealName());
        }
        
        // 查询项目信息
        Project project = projectMapper.selectById(supporter.getProjectId());
        if (project != null) {
            vo.setProjectTitle(project.getTitle());
            vo.setProjectDesignImg(project.getDesignImg());
            vo.setProjectStatus(project.getStatus());
            vo.setUnitPrice(project.getUnitPrice());
        }
        
        return vo;
    }
    
}

