package com.example.crowdfunding.mapper;

import com.example.crowdfunding.entity.Supporter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 支持者Mapper接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Mapper
public interface SupporterMapper {
    
    /**
     * 插入支持记录
     */
    int insert(Supporter supporter);
    
    /**
     * 根据ID查询支持记录
     */
    Supporter selectById(@Param("id") Long id);
    
    /**
     * 查询用户是否已支持某项目
     */
    Supporter selectByUserAndProject(@Param("userId") Long userId, 
                                      @Param("projectId") Long projectId);
    
    /**
     * 分页查询我的支持列表（返回Map，包含项目信息）
     */
    List<Map<String, Object>> selectMySupports(@Param("userId") Long userId,
                                               @Param("offset") Integer offset,
                                               @Param("limit") Integer limit,
                                               @Param("projectStatus") String projectStatus);
    
    /**
     * 统计我的支持数量
     */
    Long countMySupports(@Param("userId") Long userId,
                         @Param("projectStatus") String projectStatus);
    
    /**
     * 查询项目的支持者列表
     */
    List<Supporter> selectByProject(@Param("projectId") Long projectId,
                                     @Param("offset") Integer offset,
                                     @Param("limit") Integer limit);
    
    /**
     * 统计项目的支持者数量
     */
    Long countByProject(@Param("projectId") Long projectId);
    
    /**
     * 统计项目的已筹金额
     */
    BigDecimal sumAmountByProject(@Param("projectId") Long projectId);
    
    /**
     * 更新支付状态
     */
    int updatePaymentStatus(@Param("id") Long id, @Param("paymentStatus") String paymentStatus);
    
    /**
     * 根据项目ID查询所有支持记录（用于退款）
     */
    List<Supporter> selectAllByProject(@Param("projectId") Long projectId);
    
    /**
     * 统计总支持人次
     */
    Long countTotalSupports();
    
    /**
     * 统计平台总交易额
     */
    BigDecimal sumTotalAmount();
    
    /**
     * 统计用户支持的不同项目数
     */
    Long countDistinctProjectsByUser(@Param("userId") Long userId);
    
    /**
     * 统计用户累计支持金额
     */
    BigDecimal sumAmountByUser(@Param("userId") Long userId);
    
    /**
     * 查询项目的所有支持者用户ID（去重）
     */
    List<Long> selectDistinctUserIdsByProject(@Param("projectId") Long projectId);
    
    /**
     * 根据订单ID删除对应的支持记录
     */
    int deleteByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 统计今日支持人次
     */
    Long countTodaySupports();
    
}

