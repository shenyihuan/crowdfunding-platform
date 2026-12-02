package com.example.crowdfunding.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息实体类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class Message {
    
    /**
     * 消息ID
     */
    private Long id;
    
    /**
     * 接收用户ID
     */
    private Long userId;
    
    /**
     * 消息类型：project_audit-项目审核，crowdfunding_result-众筹结果，
     * progress_update-进度更新，shipping-发货通知
     */
    private String type;
    
    /**
     * 消息标题
     */
    private String title;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 关联项目ID（可选）
     */
    private Long projectId;
    
    /**
     * 是否已读：0-未读，1-已读
     */
    private Integer isRead;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
}

