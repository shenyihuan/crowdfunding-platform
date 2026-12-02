package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.dto.ProgressCreateDTO;
import com.example.crowdfunding.entity.Progress;
import com.example.crowdfunding.service.ProgressService;
import com.example.crowdfunding.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 进度Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@RestController
@RequestMapping("/progress")
public class ProgressController {
    
    @Autowired
    private ProgressService progressService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 创建进度记录（发起人/管理员）
     */
    @PostMapping("/create")
    public Result<?> createProgress(@Validated @RequestBody ProgressCreateDTO dto,
                                     HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        progressService.createProgress(userId, dto);
        return Result.success("进度记录创建成功");
    }
    
    /**
     * 更新进度记录
     */
    @PutMapping("/update/{progressId}")
    public Result<?> updateProgress(@PathVariable Long progressId,
                                     @Validated @RequestBody ProgressCreateDTO dto,
                                     HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        progressService.updateProgress(userId, progressId, dto);
        return Result.success("进度记录更新成功");
    }
    
    /**
     * 删除进度记录
     */
    @DeleteMapping("/delete/{progressId}")
    public Result<?> deleteProgress(@PathVariable Long progressId,
                                     HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        progressService.deleteProgress(userId, progressId);
        return Result.success("进度记录删除成功");
    }
    
    /**
     * 查询项目的所有进度
     */
    @GetMapping("/project/{projectId}")
    public Result<List<Progress>> getProjectProgress(@PathVariable Long projectId) {
        List<Progress> progressList = progressService.getProjectProgress(projectId);
        return Result.success(progressList);
    }
    
    /**
     * 查询进度详情
     */
    @GetMapping("/detail/{progressId}")
    public Result<Progress> getProgressDetail(@PathVariable Long progressId) {
        Progress progress = progressService.getProgressDetail(progressId);
        return Result.success(progress);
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
