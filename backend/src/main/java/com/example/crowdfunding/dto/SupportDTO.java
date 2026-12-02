package com.example.crowdfunding.dto;

import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 支持项目DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class SupportDTO {
    
    /**
     * 项目ID
     */
    @NotNull(message = "项目ID不能为空")
    private Long projectId;
    
    /**
     * 支持数量
     */
    @NotNull(message = "支持数量不能为空")
    @Min(value = 1, message = "支持数量至少为1")
    private Integer quantity;
    
}

