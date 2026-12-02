package com.example.crowdfunding.service;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.dto.SupportDTO;
import com.example.crowdfunding.vo.SupportVO;

/**
 * 支持Service接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
public interface SupportService {
    
    /**
     * 支持项目
     */
    void supportProject(Long userId, SupportDTO dto);
    
    /**
     * 模拟支付
     */
    void simulatePayment(Long userId, Long supportId);
    
    /**
     * 查询我的支持列表
     */
    PageResult<SupportVO> getMySupports(Long userId, Integer page, Integer size, String projectStatus);
    
    /**
     * 查询项目的支持者列表
     */
    PageResult<SupportVO> getProjectSupporters(Long projectId, Integer page, Integer size);
    
    /**
     * 获取支持详情
     */
    SupportVO getSupportDetail(Long supportId);
    
    /**
     * 处理众筹失败退款
     */
    void processRefund(Long projectId);
    
}

