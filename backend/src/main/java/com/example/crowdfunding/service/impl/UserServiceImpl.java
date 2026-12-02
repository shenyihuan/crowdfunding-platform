package com.example.crowdfunding.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.ResultCode;
import com.example.crowdfunding.dto.UserLoginDTO;
import com.example.crowdfunding.dto.UserRegisterDTO;
import com.example.crowdfunding.dto.UserUpdateDTO;
import com.example.crowdfunding.entity.User;
import com.example.crowdfunding.exception.BusinessException;
import com.example.crowdfunding.mapper.UserMapper;
import com.example.crowdfunding.service.UserService;
import com.example.crowdfunding.utils.JwtUtils;
import com.example.crowdfunding.utils.MD5Utils;
import com.example.crowdfunding.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户Service实现类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Override
    @Transactional
    public void register(UserRegisterDTO dto) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(dto.getUsername());
        if (existUser != null) {
            throw new BusinessException(ResultCode.USER_EXISTS);
        }
        
        // 创建用户对象
        User user = new User();
        BeanUtil.copyProperties(dto, user);
        
        // 密码MD5加密
        user.setPassword(MD5Utils.encrypt(dto.getPassword()));
        
        // 设置默认值
        user.setRole("student"); // 默认为学生角色
        user.setStatus("active");
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        // 插入数据库
        int result = userMapper.insert(user);
        if (result <= 0) {
            throw new BusinessException("注册失败，请稍后重试");
        }
    }
    
    @Override
    public Map<String, Object> login(UserLoginDTO dto) {
        // 查询用户
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 验证密码
        if (!MD5Utils.verify(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        
        // 检查账号状态
        if ("disabled".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }
        
        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", convertToVO(user));
        
        return result;
    }
    
    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return convertToVO(user);
    }
    
    @Override
    @Transactional
    public void updateUserInfo(Long userId, UserUpdateDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 更新信息
        BeanUtil.copyProperties(dto, user, "id", "username", "password", "role");
        user.setUpdateTime(LocalDateTime.now());
        
        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException("更新失败，请稍后重试");
        }
    }
    
    @Override
    @Transactional
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 验证原密码
        if (!MD5Utils.verify(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 更新密码
        user.setPassword(MD5Utils.encrypt(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        
        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException("密码修改失败，请稍后重试");
        }
    }
    
    @Override
    @Transactional
    public void updateProfile(Long userId, Map<String, String> params) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 更新个人资料
        if (params.containsKey("realName")) {
            user.setRealName(params.get("realName"));
        }
        if (params.containsKey("department")) {
            user.setDepartment(params.get("department"));
        }
        if (params.containsKey("grade")) {
            user.setGrade(params.get("grade"));
        }
        if (params.containsKey("phone")) {
            user.setPhone(params.get("phone"));
        }
        
        user.setUpdateTime(LocalDateTime.now());
        
        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException("资料更新失败，请稍后重试");
        }
    }
    
    @Override
    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 管理员重置密码，不需要验证原密码
        user.setPassword(MD5Utils.encrypt(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        
        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException("密码重置失败，请稍后重试");
        }
        
        log.info("管理员重置用户[{}]密码", userId);
    }
    
    @Override
    public PageResult<UserVO> getUserList(Integer page, Integer size, String role, 
                                           String department, String keyword) {
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 查询用户列表
        List<User> userList = userMapper.selectByPage(offset, size, role, department, keyword);
        
        // 查询总数
        Long total = userMapper.countUsers(role, department, keyword);
        
        // 转换为VO
        List<UserVO> voList = userList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构造分页结果
        PageResult<UserVO> pageResult = new PageResult<>(total, voList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    @Transactional
    public void updateUserStatus(Long userId, String status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        
        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException("操作失败，请稍后重试");
        }
    }
    
    /**
     * 将User实体转换为UserVO
     */
    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo, "password"); // 不返回密码
        return vo;
    }
    
}

