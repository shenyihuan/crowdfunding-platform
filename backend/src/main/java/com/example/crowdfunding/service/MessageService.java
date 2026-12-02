package com.example.crowdfunding.service;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.vo.MessageVO;

/**
 * 消息Service接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
public interface MessageService {
    
    /**
     * 发送消息
     */
    void sendMessage(Long userId, String type, String title, String content, Long projectId);
    
    /**
     * 查询我的消息列表
     */
    PageResult<MessageVO> getMyMessages(Long userId, Integer page, Integer size, String type, Boolean isRead);
    
    /**
     * 获取未读消息数量
     */
    Long getUnreadCount(Long userId);
    
    /**
     * 标记消息为已读
     */
    void markAsRead(Long userId, Long messageId);
    
    /**
     * 全部标记为已读
     */
    void markAllAsRead(Long userId);
    
    /**
     * 删除消息
     */
    void deleteMessage(Long userId, Long messageId);
    
}

