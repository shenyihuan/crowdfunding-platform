package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.service.StatisticsService;
import com.example.crowdfunding.utils.JwtUtils;
import com.example.crowdfunding.vo.ProjectRankVO;
import com.example.crowdfunding.vo.StatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 获取平台统计数据（管理员）
     */
    @GetMapping("/platform")
    public Result<StatisticsVO> getPlatformStatistics() {
        StatisticsVO vo = statisticsService.getPlatformStatistics();
        return Result.success(vo);
    }
    
    /**
     * 获取热门项目排行
     */
    @GetMapping("/hot-projects")
    public Result<List<ProjectRankVO>> getHotProjects(
            @RequestParam(defaultValue = "10") Integer limit) {
        
        List<ProjectRankVO> list = statisticsService.getHotProjects(limit);
        return Result.success(list);
    }
    
    /**
     * 获取个人统计数据
     */
    @GetMapping("/my")
    public Result<Map<String, Object>> getMyStatistics(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        Map<String, Object> stats = statisticsService.getMyStatistics(userId);
        return Result.success(stats);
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

