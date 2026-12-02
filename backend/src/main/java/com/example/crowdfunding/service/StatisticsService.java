package com.example.crowdfunding.service;

import com.example.crowdfunding.vo.ProjectRankVO;
import com.example.crowdfunding.vo.StatisticsVO;

import java.util.List;
import java.util.Map;

/**
 * 统计Service接口
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
public interface StatisticsService {
    
    /**
     * 获取平台统计数据
     */
    StatisticsVO getPlatformStatistics();
    
    /**
     * 获取热门项目排行
     */
    List<ProjectRankVO> getHotProjects(Integer limit);
    
    /**
     * 获取个人统计数据
     */
    Map<String, Object> getMyStatistics(Long userId);
    
}

