package com.example.crowdfunding.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 进度更新DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class ProgressDTO {
    
    /**
     * 项目ID
     */
    @NotNull(message = "项目ID不能为空")
    private Long projectId;
    
    /**
     * 进度阶段
     */
    @NotBlank(message = "进度阶段不能为空")
    private String stage;
    
    /**
     * 进度描述
     */
    @NotBlank(message = "进度描述不能为空")
    private String description;
    
    /**
     * 物流单号（发货阶段必填）
     */
    private String logisticsNo;
    
}

