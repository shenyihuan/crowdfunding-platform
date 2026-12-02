package com.example.crowdfunding.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 用户注册DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class UserRegisterDTO {
    
    /**
     * 用户名（学号/工号）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^.{6,20}$", message = "密码长度必须在6-20位之间")
    private String password;
    
    /**
     * 真实姓名
     */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    /**
     * 院系
     */
    @NotBlank(message = "院系不能为空")
    private String department;
    
    /**
     * 年级
     */
    @NotBlank(message = "年级不能为空")
    private String grade;
    
    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    /**
     * 收货地址
     */
    private String address;
    
}

