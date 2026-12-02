package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.dto.SupportDTO;
import com.example.crowdfunding.service.SupportService;
import com.example.crowdfunding.utils.JwtUtils;
import com.example.crowdfunding.vo.SupportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 支持Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@RestController
@RequestMapping("/support")
public class SupportController {
    
    @Autowired
    private SupportService supportService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 支持项目
     */
    @PostMapping("/create")
    public Result<?> supportProject(@Validated @RequestBody SupportDTO dto,
                                     HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        supportService.supportProject(userId, dto);
        return Result.success("支持成功，请完成支付");
    }
    
    /**
     * 模拟支付
     */
    @PostMapping("/pay/{supportId}")
    public Result<?> simulatePayment(@PathVariable Long supportId,
                                      HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        supportService.simulatePayment(userId, supportId);
        return Result.success("支付成功");
    }
    
    /**
     * 查询我的支持列表
     */
    @GetMapping("/my")
    public Result<PageResult<SupportVO>> getMySupports(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String projectStatus,
            HttpServletRequest request) {
        
        Long userId = getUserIdFromRequest(request);
        PageResult<SupportVO> pageResult = supportService.getMySupports(userId, page, size, projectStatus);
        return Result.success(pageResult);
    }
    
    /**
     * 查询项目的支持者列表
     */
    @GetMapping("/project/{projectId}")
    public Result<PageResult<SupportVO>> getProjectSupporters(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        PageResult<SupportVO> pageResult = supportService.getProjectSupporters(projectId, page, size);
        return Result.success(pageResult);
    }
    
    /**
     * 获取支持详情
     */
    @GetMapping("/detail/{supportId}")
    public Result<SupportVO> getSupportDetail(@PathVariable Long supportId) {
        SupportVO vo = supportService.getSupportDetail(supportId);
        return Result.success(vo);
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

