package com.example.crowdfunding.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 进度创建DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@Data
public class ProgressCreateDTO {
    
    /**
     * 项目ID
     */
    @NotNull(message = "项目ID不能为空")
    private Long projectId;
    
    /**
     * 进度阶段：design_confirm-设计稿确认、producing-生产中、shipping-发货
     */
    @NotBlank(message = "进度阶段不能为空")
    private String stage;
    
    /**
     * 进度描述
     */
    @NotBlank(message = "进度描述不能为空")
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime estimatedTime;
    
}

