package com.example.crowdfunding.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支持者实体类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class Supporter {
    
    /**
     * 支持记录ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 支持数量
     */
    private Integer quantity;
    
    /**
     * 支付金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 支付状态：unpaid-待支付，paid-已支付，refunding-退款中，refunded-已退款
     */
    private String paymentStatus;
    
    /**
     * 支持时间
     */
    private LocalDateTime supportTime;
    
}

