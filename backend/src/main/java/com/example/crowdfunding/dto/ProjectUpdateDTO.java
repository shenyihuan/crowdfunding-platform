package com.example.crowdfunding.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 项目修改DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class ProjectUpdateDTO {
    
    /**
     * 项目名称
     */
    @Size(max = 100, message = "项目名称不能超过100字")
    private String title;
    
    /**
     * 项目描述
     */
    @Size(max = 500, message = "项目描述不能超过500字")
    private String description;
    
    /**
     * 设计图URL
     */
    private String designImg;
    
    /**
     * 单价（元）
     */
    @DecimalMin(value = "10.0", message = "单价不能低于10元")
    @DecimalMax(value = "1000.0", message = "单价不能超过1000元")
    private BigDecimal unitPrice;
    
    /**
     * 最低成团人数
     */
    @Min(value = 10, message = "最低成团人数不能少于10人")
    @Max(value = 500, message = "最低成团人数不能超过500人")
    private Integer minSupporters;
    
}

