package com.example.crowdfunding.service;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.dto.UserLoginDTO;
import com.example.crowdfunding.dto.UserRegisterDTO;
import com.example.crowdfunding.dto.UserUpdateDTO;
import com.example.crowdfunding.vo.UserVO;

import java.util.Map;

/**
 * 用户Service接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
public interface UserService {
    
    /**
     * 用户注册
     */
    void register(UserRegisterDTO dto);
    
    /**
     * 用户登录
     */
    Map<String, Object> login(UserLoginDTO dto);
    
    /**
     * 获取用户信息
     */
    UserVO getUserInfo(Long userId);
    
    /**
     * 修改用户信息
     */
    void updateUserInfo(Long userId, UserUpdateDTO dto);
    
    /**
     * 修改密码
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);
    
    /**
     * 更新个人资料
     */
    void updateProfile(Long userId, Map<String, String> params);
    
    /**
     * 管理员重置用户密码
     */
    void resetPassword(Long userId, String newPassword);
    
    /**
     * 分页查询用户列表（管理员）
     */
    PageResult<UserVO> getUserList(Integer page, Integer size, String role, 
                                    String department, String keyword);
    
    /**
     * 启用/禁用用户（管理员）
     */
    void updateUserStatus(Long userId, String status);
    
}

