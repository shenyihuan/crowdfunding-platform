package com.example.crowdfunding.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 用户登录DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class UserLoginDTO {
    
    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
}

