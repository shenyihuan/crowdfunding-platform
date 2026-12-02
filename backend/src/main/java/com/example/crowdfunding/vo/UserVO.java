package com.example.crowdfunding.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户信息VO（返回给前端）
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Data
public class UserVO {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 角色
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
     * 状态
     */
    private String status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
}

