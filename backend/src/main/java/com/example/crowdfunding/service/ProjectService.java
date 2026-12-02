package com.example.crowdfunding.service;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.dto.ProjectCreateDTO;
import com.example.crowdfunding.dto.ProjectUpdateDTO;
import com.example.crowdfunding.vo.ProjectDetailVO;
import com.example.crowdfunding.vo.ProjectVO;

/**
 * 项目Service接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
public interface ProjectService {
    
    /**
     * 创建项目
     */
    void createProject(Long userId, ProjectCreateDTO dto);
    
    /**
     * 修改项目（仅待审核状态可修改）
     */
    void updateProject(Long userId, Long projectId, ProjectUpdateDTO dto);
    
    /**
     * 删除项目（仅待审核状态可删除）
     */
    void deleteProject(Long userId, Long projectId);
    
    /**
     * 提交审核
     */
    void submitForAudit(Long userId, Long projectId);
    
    /**
     * 项目审核（管理员）
     */
    void auditProject(Long projectId, Boolean approved, String reason);
    
    /**
     * 获取项目详情
     */
    ProjectDetailVO getProjectDetail(Long projectId, Long userId);
    
    /**
     * 分页查询项目列表
     * 权限控制：待审核项目只有发起者和管理员可见
     */
    PageResult<ProjectVO> getProjectList(Integer page, Integer size, String status,
                                          String department, String grade, String keyword,
                                          Long currentUserId, String currentUserRole);
    
    /**
     * 查询我的项目列表
     */
    PageResult<ProjectVO> getMyProjects(Long userId, Integer page, Integer size, String status);
    
    /**
     * 查询待审核项目列表（管理员）
     */
    PageResult<ProjectVO> getPendingProjects(Integer page, Integer size);
    
    /**
     * 更新项目进度（众筹金额和人数）
     */
    void updateProjectProgress(Long projectId);
    
    /**
     * 检查并更新众筹状态（定时任务）
     */
    void checkAndUpdateCrowdfundingStatus();
    
    /**
     * 手动标记项目为成功（发起人/管理员）
     */
    void markProjectSuccess(Long projectId, Long userId);
    
}

