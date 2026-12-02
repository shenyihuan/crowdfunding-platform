package com.example.crowdfunding.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支持记录VO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class SupportVO {
    
    /**
     * 支持记录ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户姓名
     */
    private String userName;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 项目名称
     */
    private String projectTitle;
    
    /**
     * 项目设计图
     */
    private String projectDesignImg;
    
    /**
     * 项目状态
     */
    private String projectStatus;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 支持数量
     */
    private Integer quantity;
    
    /**
     * 支付金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 支付状态
     */
    private String paymentStatus;
    
    /**
     * 支持时间
     */
    private LocalDateTime supportTime;
    
}

