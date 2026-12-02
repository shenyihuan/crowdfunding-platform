package com.example.crowdfunding.mapper;

import com.example.crowdfunding.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 消息Mapper接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Mapper
public interface MessageMapper {
    
    /**
     * 插入消息
     */
    int insert(Message message);
    
    /**
     * 根据ID查询消息
     */
    Message selectById(@Param("id") Long id);
    
    /**
     * 分页查询用户消息列表
     */
    List<Message> selectByUser(@Param("userId") Long userId,
                                @Param("offset") Integer offset,
                                @Param("limit") Integer limit,
                                @Param("type") String type,
                                @Param("isRead") Boolean isRead);
    
    /**
     * 统计用户消息总数
     */
    Long countByUser(@Param("userId") Long userId, 
                     @Param("type") String type, 
                     @Param("isRead") Boolean isRead);
    
    /**
     * 统计未读消息数量
     */
    Long countUnreadByUser(@Param("userId") Long userId);
    
    /**
     * 标记消息为已读
     */
    int markAsRead(@Param("id") Long id);
    
    /**
     * 批量标记为已读
     */
    int markAllAsRead(@Param("userId") Long userId);
    
    /**
     * 删除消息
     */
    int deleteById(@Param("id") Long id);
    
}

