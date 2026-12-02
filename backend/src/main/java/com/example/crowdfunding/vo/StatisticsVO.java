package com.example.crowdfunding.vo;

import lombok.Data;

/**
 * 统计数据VO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class StatisticsVO {
    
    /**
     * 总用户数
     */
    private Long totalUsers;
    
    /**
     * 学生用户数
     */
    private Long studentCount;
    
    /**
     * 总项目数
     */
    private Long totalProjects;
    
    /**
     * 众筹中项目数
     */
    private Long crowdfundingProjects;
    
    /**
     * 成功项目数
     */
    private Long successProjects;
    
    /**
     * 失败项目数
     */
    private Long failedProjects;
    
    /**
     * 待审核项目数
     */
    private Long pendingProjects;
    
    /**
     * 制作中项目数
     */
    private Long producingProjects;
    
    /**
     * 已发货项目数
     */
    private Long shippedProjects;
    
    /**
     * 已完成项目数
     */
    private Long completedProjects;
    
    /**
     * 众筹成功率（百分比）
     */
    private Double successRate;
    
    /**
     * 总支持人次
     */
    private Long totalSupports;
    
    /**
     * 平台总交易额（元）
     */
    private java.math.BigDecimal totalAmount;
    
    /**
     * 今日新增项目数
     */
    private Long todayProjects;
    
    /**
     * 今日新增用户数
     */
    private Long todayUsers;
    
    /**
     * 今日支持人次
     */
    private Long todaySupports;
    
}

