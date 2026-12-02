package com.example.crowdfunding.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 项目排行VO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class ProjectRankVO {
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 项目名称
     */
    private String projectTitle;
    
    /**
     * 发起人姓名
     */
    private String creatorName;
    
    /**
     * 已筹金额
     */
    private BigDecimal currentAmount;
    
    /**
     * 支持人数
     */
    private Integer currentSupporters;
    
    /**
     * 众筹进度百分比
     */
    private Integer progressPercentage;
    
    /**
     * 排名
     */
    private Integer rank;
    
}

