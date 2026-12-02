package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.dto.UserLoginDTO;
import com.example.crowdfunding.dto.UserRegisterDTO;
import com.example.crowdfunding.dto.UserUpdateDTO;
import com.example.crowdfunding.service.UserService;
import com.example.crowdfunding.utils.JwtUtils;
import com.example.crowdfunding.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@Validated @RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功");
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody UserLoginDTO dto) {
        Map<String, Object> data = userService.login(dto);
        return Result.success("登录成功", data);
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<UserVO> getUserInfo(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        UserVO userVO = userService.getUserInfo(userId);
        return Result.success(userVO);
    }
    
    /**
     * 修改个人信息
     */
    @PutMapping("/update")
    public Result<?> updateUserInfo(@Validated @RequestBody UserUpdateDTO dto,
                                     HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        userService.updateUserInfo(userId, dto);
        return Result.success("修改成功");
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params,
                                     HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        
        userService.updatePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }
    
    /**
     * 更新个人资料
     */
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody Map<String, String> params,
                                    HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        
        userService.updateProfile(userId, params);
        return Result.success("资料更新成功");
    }
    
    /**
     * 管理员重置用户密码
     */
    @PutMapping("/reset-password/{userId}")
    public Result<?> resetUserPassword(@PathVariable Long userId,
                                        @RequestBody Map<String, String> params) {
        String newPassword = params.get("newPassword");
        
        userService.resetPassword(userId, newPassword);
        return Result.success("密码重置成功");
    }
    
    /**
     * 分页查询用户列表（管理员）
     */
    @GetMapping("/list")
    public Result<PageResult<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String keyword) {
        
        PageResult<UserVO> pageResult = userService.getUserList(page, size, role, department, keyword);
        return Result.success(pageResult);
    }
    
    /**
     * 启用/禁用用户（管理员）
     */
    @PutMapping("/status")
    public Result<?> updateUserStatus(@RequestBody Map<String, Object> params) {
        Long userId = Long.parseLong(params.get("userId").toString());
        String status = params.get("status").toString();
        
        userService.updateUserStatus(userId, status);
        return Result.success("操作成功");
    }
    
    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtils.getUserIdFromToken(token);
    }
    
}

