package com.example.crowdfunding.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息VO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class MessageVO {
    
    /**
     * 消息ID
     */
    private Long id;
    
    /**
     * 消息类型
     */
    private String type;
    
    /**
     * 类型名称
     */
    private String typeName;
    
    /**
     * 消息标题
     */
    private String title;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 关联项目ID
     */
    private Long projectId;
    
    /**
     * 关联项目名称
     */
    private String projectTitle;
    
    /**
     * 是否已读
     */
    private Integer isRead;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
}

