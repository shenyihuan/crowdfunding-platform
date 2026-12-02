package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.service.MessageService;
import com.example.crowdfunding.utils.JwtUtils;
import com.example.crowdfunding.vo.MessageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 消息Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@RestController
@RequestMapping("/message")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 查询我的消息列表
     */
    @GetMapping("/my")
    public Result<PageResult<MessageVO>> getMyMessages(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean isRead,
            HttpServletRequest request) {
        
        Long userId = getUserIdFromRequest(request);
        PageResult<MessageVO> pageResult = messageService.getMyMessages(userId, page, size, type, isRead);
        return Result.success(pageResult);
    }
    
    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        Long count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }
    
    /**
     * 标记消息为已读
     */
    @PutMapping("/read/{messageId}")
    public Result<?> markAsRead(@PathVariable Long messageId,
                                 HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        messageService.markAsRead(userId, messageId);
        return Result.success("标记成功");
    }
    
    /**
     * 全部标记为已读
     */
    @PutMapping("/read-all")
    public Result<?> markAllAsRead(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        messageService.markAllAsRead(userId);
        return Result.success("全部已读");
    }
    
    /**
     * 删除消息
     */
    @DeleteMapping("/delete/{messageId}")
    public Result<?> deleteMessage(@PathVariable Long messageId,
                                    HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        messageService.deleteMessage(userId, messageId);
        return Result.success("删除成功");
    }
    
    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtils.getUserIdFromToken(token);
    }
    
}

