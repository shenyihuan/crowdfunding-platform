package com.example.crowdfunding.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目实体类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class Project {
    
    /**
     * 项目ID
     */
    private Long id;
    
    /**
     * 项目名称
     */
    private String title;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 设计图URL
     */
    private String designImg;
    
    /**
     * 单价（元）
     */
    private BigDecimal unitPrice;
    
    /**
     * 目标金额（元）
     */
    private BigDecimal targetAmount;
    
    /**
     * 当前已筹金额（元）
     */
    private BigDecimal currentAmount;
    
    /**
     * 最低成团人数
     */
    private Integer minSupporters;
    
    /**
     * 当前支持人数
     */
    private Integer currentSupporters;
    
    /**
     * 状态：pending-待审核，crowdfunding-众筹中，success-成功，
     * failed-失败，producing-制作中，shipped-已发货
     */
    private String status;
    
    /**
     * 众筹开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 众筹结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 发起人ID
     */
    private Long creatorId;
    
    /**
     * 所属院系
     */
    private String department;
    
    /**
     * 适用年级
     */
    private String grade;
    
    /**
     * 审核意见
     */
    private String auditReason;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}

