package com.example.crowdfunding.service;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.entity.Order;

/**
 * 订单Service接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
public interface OrderService {
    
    /**
     * 创建订单（支持时自动调用）
     */
    Order createOrder(Long userId, Long projectId, Integer quantity);
    
    /**
     * 分页查询我的订单
     */
    PageResult<Order> getMyOrders(Long userId, Integer page, Integer size, String status);
    
    /**
     * 分页查询项目订单
     */
    PageResult<Order> getProjectOrders(Long projectId, Integer page, Integer size);
    
    /**
     * 查询订单详情
     */
    Order getOrderDetail(Long orderId);
    
    /**
     * 处理项目退款（项目失败时自动调用）
     */
    void refundProjectOrders(Long projectId, String refundReason);
    
    /**
     * 更新订单物流信息
     */
    void updateOrderLogistics(Long orderId, String logisticsNo, String logisticsCompany);
    
    /**
     * 申请退款
     */
    void applyRefund(Long orderId, Long userId);
    
    /**
     * 确认收货
     */
    void confirmReceipt(Long orderId, Long userId);
    
}

