package com.example.crowdfunding.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.entity.Message;
import com.example.crowdfunding.entity.Project;
import com.example.crowdfunding.exception.BusinessException;
import com.example.crowdfunding.mapper.MessageMapper;
import com.example.crowdfunding.mapper.ProjectMapper;
import com.example.crowdfunding.service.MessageService;
import com.example.crowdfunding.vo.MessageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消息Service实现类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Slf4j
@Service
public class MessageServiceImpl implements MessageService {
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    // 消息类型名称映射
    private static final Map<String, String> TYPE_NAME_MAP = new HashMap<>();
    
    static {
        TYPE_NAME_MAP.put("project_audit", "项目审核");
        TYPE_NAME_MAP.put("crowdfunding_result", "众筹结果");
        TYPE_NAME_MAP.put("progress_update", "进度更新");
        TYPE_NAME_MAP.put("shipping", "发货通知");
    }
    
    @Override
    @Transactional
    public void sendMessage(Long userId, String type, String title, String content, Long projectId) {
        Message message = new Message();
        message.setUserId(userId);
        message.setType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setProjectId(projectId);
        message.setIsRead(0);  // 未读
        message.setCreateTime(LocalDateTime.now());
        
        int result = messageMapper.insert(message);
        if (result > 0) {
            log.info("发送消息给用户[{}]：类型={}, 标题={}", userId, type, title);
        }
    }
    
    @Override
    public PageResult<MessageVO> getMyMessages(Long userId, Integer page, Integer size, String type, Boolean isRead) {
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 查询消息列表
        List<Message> messageList = messageMapper.selectByUser(userId, offset, size, type, isRead);
        
        // 查询总数
        Long total = messageMapper.countByUser(userId, type, isRead);
        
        // 转换为VO
        List<MessageVO> voList = messageList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构造分页结果
        PageResult<MessageVO> pageResult = new PageResult<>(total, voList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    public Long getUnreadCount(Long userId) {
        return messageMapper.countUnreadByUser(userId);
    }
    
    @Override
    @Transactional
    public void markAsRead(Long userId, Long messageId) {
        // 查询消息
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }
        
        // 验证权限
        if (!message.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        
        // 标记为已读
        int result = messageMapper.markAsRead(messageId);
        if (result > 0) {
            log.info("用户[{}]标记消息[{}]为已读", userId, messageId);
        }
    }
    
    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        int result = messageMapper.markAllAsRead(userId);
        log.info("用户[{}]标记{}条消息为已读", userId, result);
    }
    
    @Override
    @Transactional
    public void deleteMessage(Long userId, Long messageId) {
        // 查询消息
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException("消息不存在");
        }
        
        // 验证权限
        if (!message.getUserId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        
        // 删除消息
        int result = messageMapper.deleteById(messageId);
        if (result > 0) {
            log.info("用户[{}]删除消息[{}]", userId, messageId);
        }
    }
    
    /**
     * 将Message实体转换为MessageVO
     */
    private MessageVO convertToVO(Message message) {
        MessageVO vo = new MessageVO();
        BeanUtil.copyProperties(message, vo);
        
        // 设置类型名称
        vo.setTypeName(TYPE_NAME_MAP.getOrDefault(message.getType(), message.getType()));
        
        // 查询关联项目名称
        if (message.getProjectId() != null) {
            Project project = projectMapper.selectById(message.getProjectId());
            if (project != null) {
                vo.setProjectTitle(project.getTitle());
            }
        }
        
        return vo;
    }
    
}

