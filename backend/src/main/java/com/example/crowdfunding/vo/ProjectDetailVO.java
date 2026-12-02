package com.example.crowdfunding.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 项目详情VO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class ProjectDetailVO {
    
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
     * 状态
     */
    private String status;
    
    /**
     * 众筹进度百分比
     */
    private Integer progressPercentage;
    
    /**
     * 剩余天数
     */
    private Integer daysLeft;
    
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
     * 发起人姓名
     */
    private String creatorName;
    
    /**
     * 发起人院系
     */
    private String creatorDepartment;
    
    /**
     * 发起人手机号
     */
    private String creatorPhone;
    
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
     * 是否已支持
     */
    private Boolean hasSupported;
    
    /**
     * 支持数量
     */
    private Integer supportQuantity;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}

