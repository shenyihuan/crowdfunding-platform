package com.example.crowdfunding.service;

import com.example.crowdfunding.dto.ProgressCreateDTO;
import com.example.crowdfunding.entity.Progress;

import java.util.List;

/**
 * 进度Service接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
public interface ProgressService {
    
    /**
     * 创建进度记录（发起人/管理员）
     */
    void createProgress(Long userId, ProgressCreateDTO dto);
    
    /**
     * 更新进度记录
     */
    void updateProgress(Long userId, Long progressId, ProgressCreateDTO dto);
    
    /**
     * 删除进度记录
     */
    void deleteProgress(Long userId, Long progressId);
    
    /**
     * 查询项目的所有进度
     */
    List<Progress> getProjectProgress(Long projectId);
    
    /**
     * 根据ID查询进度详情
     */
    Progress getProgressDetail(Long progressId);
    
}
