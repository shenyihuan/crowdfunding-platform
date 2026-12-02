package com.example.crowdfunding.mapper;

import com.example.crowdfunding.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据用户名查询用户
     */
    User selectByUsername(@Param("username") String username);
    
    /**
     * 根据用户ID查询用户
     */
    User selectById(@Param("id") Long id);
    
    /**
     * 插入用户
     */
    int insert(User user);
    
    /**
     * 更新用户信息
     */
    int updateById(User user);
    
    /**
     * 分页查询用户列表
     */
    List<User> selectByPage(@Param("offset") Integer offset, 
                            @Param("limit") Integer limit,
                            @Param("role") String role,
                            @Param("department") String department,
                            @Param("keyword") String keyword);
    
    /**
     * 查询用户总数
     */
    Long countUsers(@Param("role") String role,
                    @Param("department") String department,
                    @Param("keyword") String keyword);
    
    /**
     * 统计总用户数
     */
    Long countTotalUsers();
    
    /**
     * 统计学生用户数
     */
    Long countStudents();
    
    /**
     * 统计今日新增用户数
     */
    Long countTodayUsers();
    
}

