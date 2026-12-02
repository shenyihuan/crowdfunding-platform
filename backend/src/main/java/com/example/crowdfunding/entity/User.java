package com.example.crowdfunding.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class User {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名（学号/工号）
     */
    private String username;
    
    /**
     * 密码（MD5加密）
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 角色：student-学生，department-院系代表，admin-管理员
     */
    private String role;
    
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
    private String phone;
    
    /**
     * 收货地址
     */
    private String address;
    
    /**
     * 用户头像URL
     */
    private String avatar;
    
    /**
     * 状态：active-正常，disabled-禁用
     */
    private String status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
}

