package com.example.crowdfunding.mapper;

import com.example.crowdfunding.entity.Progress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 进度Mapper接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@Mapper
public interface ProgressMapper {
    
    /**
     * 插入进度记录
     */
    int insert(Progress progress);
    
    /**
     * 根据ID查询
     */
    Progress selectById(@Param("id") Long id);
    
    /**
     * 根据项目ID查询所有进度
     */
    List<Progress> selectByProjectId(@Param("projectId") Long projectId);
    
    /**
     * 根据项目ID和阶段查询
     */
    Progress selectByProjectIdAndStage(@Param("projectId") Long projectId, @Param("stage") String stage);
    
    /**
     * 更新进度记录
     */
    int updateById(Progress progress);
    
    /**
     * 删除进度记录
     */
    int deleteById(@Param("id") Long id);
    
}
