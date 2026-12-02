package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.dto.ProjectCreateDTO;
import com.example.crowdfunding.dto.ProjectUpdateDTO;
import com.example.crowdfunding.service.ProjectService;
import com.example.crowdfunding.utils.JwtUtils;
import com.example.crowdfunding.vo.ProjectDetailVO;
import com.example.crowdfunding.vo.ProjectVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 项目Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@RestController
@RequestMapping("/project")
public class ProjectController {
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 创建项目
     */
    @PostMapping("/create")
    public Result<?> createProject(@Validated @RequestBody ProjectCreateDTO dto,
                                    HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        projectService.createProject(userId, dto);
        return Result.success("项目创建成功");
    }
    
    /**
     * 修改项目
     */
    @PutMapping("/update/{projectId}")
    public Result<?> updateProject(@PathVariable Long projectId,
                                    @Validated @RequestBody ProjectUpdateDTO dto,
                                    HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        projectService.updateProject(userId, projectId, dto);
        return Result.success("项目修改成功");
    }
    
    /**
     * 删除项目
     */
    @DeleteMapping("/delete/{projectId}")
    public Result<?> deleteProject(@PathVariable Long projectId,
                                    HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        projectService.deleteProject(userId, projectId);
        return Result.success("项目删除成功");
    }
    
    /**
     * 提交审核
     */
    @PostMapping("/submit/{projectId}")
    public Result<?> submitForAudit(@PathVariable Long projectId,
                                     HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        projectService.submitForAudit(userId, projectId);
        return Result.success("提交审核成功");
    }
    
    /**
     * 项目审核（管理员）
     */
    @PostMapping("/audit/{projectId}")
    public Result<?> auditProject(@PathVariable Long projectId,
                                   @RequestBody Map<String, Object> params) {
        Boolean approved = (Boolean) params.get("approved");
        String reason = (String) params.get("reason");
        
        projectService.auditProject(projectId, approved, reason);
        return Result.success("审核操作成功");
    }
    
    /**
     * 手动标记项目为成功（发起人/管理员）
     */
    @PostMapping("/mark-success/{projectId}")
    public Result<?> markProjectSuccess(@PathVariable Long projectId,
                                         HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        projectService.markProjectSuccess(projectId, userId);
        return Result.success("项目已标记为成功");
    }
    
    /**
     * 获取项目详情
     */
    @GetMapping("/detail/{projectId}")
    public Result<ProjectDetailVO> getProjectDetail(@PathVariable Long projectId,
                                                      HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        ProjectDetailVO vo = projectService.getProjectDetail(projectId, userId);
        return Result.success(vo);
    }
    
    /**
     * 分页查询项目列表
     * 权限控制：待审核项目只有发起者和管理员可见
     */
    @GetMapping("/list")
    public Result<PageResult<ProjectVO>> getProjectList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        
        // 获取当前登录用户信息（可能为null，表示未登录）
        Long userId = getUserIdFromRequest(request);
        String userRole = getUserRoleFromRequest(request);
        
        PageResult<ProjectVO> pageResult = projectService.getProjectList(
                page, size, status, department, grade, keyword, userId, userRole);
        return Result.success(pageResult);
    }
    
    /**
     * 查询我的项目列表
     */
    @GetMapping("/my")
    public Result<PageResult<ProjectVO>> getMyProjects(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        
        Long userId = getUserIdFromRequest(request);
        PageResult<ProjectVO> pageResult = projectService.getMyProjects(userId, page, size, status);
        return Result.success(pageResult);
    }
    
    /**
     * 查询待审核项目列表（管理员）
     */
    @GetMapping("/pending")
    public Result<PageResult<ProjectVO>> getPendingProjects(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        PageResult<ProjectVO> pageResult = projectService.getPendingProjects(page, size);
        return Result.success(pageResult);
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
    
    private String getUserRoleFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtils.getRoleFromToken(token);
    }
    
    /**
     * 手动触发检查众筹项目状态（管理员专用，用于测试）
     */
    @PostMapping("/check-status")
    public Result<?> checkCrowdfundingStatus(HttpServletRequest request) {
        // 只允许管理员执行
        String role = getUserRoleFromRequest(request);
        if (!"admin".equals(role)) {
            return Result.error("权限不足，仅管理员可执行");
        }
        
        projectService.checkAndUpdateCrowdfundingStatus();
        return Result.success("众筹项目状态检查完成，请查看后台日志");
    }
    
}

