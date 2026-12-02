package com.example.crowdfunding.mapper;

import com.example.crowdfunding.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@Mapper
public interface OrderMapper {
    
    /**
     * 插入订单
     */
    int insert(Order order);
    
    /**
     * 根据ID查询订单
     */
    Order selectById(@Param("id") Long id);
    
    /**
     * 根据订单号查询
     */
    Order selectByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 分页查询我的订单
     */
    List<Order> selectMyOrders(@Param("userId") Long userId,
                                @Param("offset") Integer offset,
                                @Param("limit") Integer limit,
                                @Param("status") String status);
    
    /**
     * 统计我的订单数量
     */
    Long countMyOrders(@Param("userId") Long userId, @Param("status") String status);
    
    /**
     * 查询项目的所有订单
     */
    List<Order> selectByProject(@Param("projectId") Long projectId,
                                 @Param("offset") Integer offset,
                                 @Param("limit") Integer limit);
    
    /**
     * 统计项目的订单数量
     */
    Long countByProject(@Param("projectId") Long projectId);
    
    /**
     * 根据项目ID查询所有已支付订单（用于退款）
     */
    List<Order> selectPaidOrdersByProject(@Param("projectId") Long projectId);
    
    /**
     * 更新订单状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 更新为退款中
     */
    int updateToRefunding(@Param("id") Long id, @Param("refundReason") String refundReason);
    
    /**
     * 更新为已退款
     */
    int updateToRefunded(@Param("id") Long id);
    
    /**
     * 根据ID更新订单
     */
    int updateById(Order order);
    
    /**
     * 更新订单物流信息
     */
    int updateLogistics(@Param("id") Long id, 
                       @Param("logisticsNo") String logisticsNo, 
                       @Param("logisticsCompany") String logisticsCompany);
    
}

