package com.example.crowdfunding.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 项目进度实体类
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@Data
public class Progress {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 进度阶段：design_confirm-设计稿确认、producing-生产中、shipping-发货
     */
    private String stage;
    
    /**
     * 进度描述
     */
    private String description;
    
    /**
     * 图片URL，多张图片用逗号分隔
     */
    private String imageUrls;
    
    /**
     * 物流单号（发货阶段）
     */
    private String logisticsNo;
    
    /**
     * 预计完成/到达时间
     */
    private LocalDateTime estimatedTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}
