package com.example.crowdfunding.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@Data
public class Order {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 项目名称（冗余字段）
     */
    private String projectTitle;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 订单状态：unpaid-待支付、paid-已支付、refunding-退款中、refunded-已退款
     */
    private String status;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;
    
    /**
     * 退款原因
     */
    private String refundReason;
    
    /**
     * 退款时间
     */
    private LocalDateTime refundTime;
    
    /**
     * 收货人姓名
     */
    private String userName;
    
    /**
     * 收货人手机
     */
    private String userPhone;
    
    /**
     * 收货地址
     */
    private String userAddress;
    
    /**
     * 物流单号
     */
    private String logisticsNo;
    
    /**
     * 物流状态：pending-待发货、shipped-已发货、delivered-已送达
     */
    private String logisticsStatus;
    
    /**
     * 物流公司
     */
    private String logisticsCompany;
    
    /**
     * 发货时间
     */
    private LocalDateTime shipTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}

