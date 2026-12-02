package com.example.crowdfunding.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 项目创建DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class ProjectCreateDTO {
    
    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称不能超过100字")
    private String title;
    
    /**
     * 项目描述
     */
    @NotBlank(message = "项目描述不能为空")
    @Size(max = 500, message = "项目描述不能超过500字")
    private String description;
    
    /**
     * 设计图URL
     */
    @NotBlank(message = "设计图不能为空")
    private String designImg;
    
    /**
     * 单价（元）
     */
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "10.0", message = "单价不能低于10元")
    @DecimalMax(value = "1000.0", message = "单价不能超过1000元")
    private BigDecimal unitPrice;
    
    /**
     * 最低成团人数
     */
    @NotNull(message = "最低成团人数不能为空")
    @Min(value = 10, message = "最低成团人数不能少于10人")
    @Max(value = 500, message = "最低成团人数不能超过500人")
    private Integer minSupporters;
    
    /**
     * 众筹周期（天）
     */
    @NotNull(message = "众筹周期不能为空")
    @Min(value = 15, message = "众筹周期不能少于15天")
    @Max(value = 30, message = "众筹周期不能超过30天")
    private Integer crowdfundingDays;
    
    /**
     * 所属院系（可选）
     */
    private String department;
    
    /**
     * 适用年级（可选）
     */
    private String grade;
    
}

