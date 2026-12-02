package com.example.crowdfunding.dto;

import lombok.Data;
import javax.validation.constraints.Pattern;

/**
 * 用户信息修改DTO
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class UserUpdateDTO {
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 院系
     */
    private String department;
    
    /**
     * 年级
     */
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

