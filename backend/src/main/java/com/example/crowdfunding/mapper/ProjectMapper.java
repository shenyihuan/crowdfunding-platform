package com.example.crowdfunding.mapper;

import com.example.crowdfunding.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目Mapper接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Mapper
public interface ProjectMapper {
    
    /**
     * 插入项目
     */
    int insert(Project project);
    
    /**
     * 根据ID查询项目
     */
    Project selectById(@Param("id") Long id);
    
    /**
     * 更新项目
     */
    int updateById(Project project);
    
    /**
     * 删除项目
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 分页查询项目列表
     */
    List<Project> selectByPage(@Param("offset") Integer offset,
                                @Param("limit") Integer limit,
                                @Param("status") String status,
                                @Param("department") String department,
                                @Param("grade") String grade,
                                @Param("keyword") String keyword,
                                @Param("creatorId") Long creatorId);
    
    /**
     * 统计项目总数
     */
    Long countProjects(@Param("status") String status,
                       @Param("department") String department,
                       @Param("grade") String grade,
                       @Param("keyword") String keyword,
                       @Param("creatorId") Long creatorId);
    
    /**
     * 查询待审核项目列表
     */
    List<Project> selectPendingProjects(@Param("offset") Integer offset,
                                         @Param("limit") Integer limit);
    
    /**
     * 统计待审核项目数量
     */
    Long countPendingProjects();
    
    /**
     * 查询众筹中的项目列表（用于定时任务检查）
     */
    List<Project> selectCrowdfundingProjects();
    
    /**
     * 批量更新项目状态
     */
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") String status);
    
    /**
     * 统计总项目数
     */
    Long countTotalProjects();
    
    /**
     * 统计各状态项目数
     */
    Long countProjectsByStatus(@Param("status") String status);
    
    /**
     * 统计今日新增项目数
     */
    Long countTodayProjects();
    
    /**
     * 查询热门项目排行（按支持人数）
     */
    List<Project> selectHotProjects(@Param("limit") Integer limit);
    
    /**
     * 统计用户发起的项目数
     */
    Long countByCreator(@Param("creatorId") Long creatorId);
    
}

