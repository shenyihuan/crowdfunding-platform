package com.example.crowdfunding.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 进度VO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class ProgressVO {
    
    /**
     * 进度ID
     */
    private Long id;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 项目名称
     */
    private String projectTitle;
    
    /**
     * 进度阶段
     */
    private String stage;
    
    /**
     * 阶段名称
     */
    private String stageName;
    
    /**
     * 进度描述
     */
    private String description;
    
    /**
     * 物流单号
     */
    private String logisticsNo;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}

