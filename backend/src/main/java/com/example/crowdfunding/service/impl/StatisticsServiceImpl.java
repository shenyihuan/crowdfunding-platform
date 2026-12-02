package com.example.crowdfunding.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.example.crowdfunding.entity.Project;
import com.example.crowdfunding.entity.User;
import com.example.crowdfunding.mapper.ProjectMapper;
import com.example.crowdfunding.mapper.SupporterMapper;
import com.example.crowdfunding.mapper.UserMapper;
import com.example.crowdfunding.service.StatisticsService;
import com.example.crowdfunding.vo.ProjectRankVO;
import com.example.crowdfunding.vo.StatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计Service实现类
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private SupporterMapper supporterMapper;
    
    @Override
    public StatisticsVO getPlatformStatistics() {
        StatisticsVO vo = new StatisticsVO();
        
        // 用户统计
        vo.setTotalUsers(userMapper.countTotalUsers());
        vo.setStudentCount(userMapper.countStudents());
        vo.setTodayUsers(userMapper.countTodayUsers());
        
        // 项目统计
        vo.setTotalProjects(projectMapper.countTotalProjects());
        vo.setPendingProjects(projectMapper.countProjectsByStatus("pending"));
        vo.setCrowdfundingProjects(projectMapper.countProjectsByStatus("crowdfunding"));
        vo.setSuccessProjects(projectMapper.countProjectsByStatus("success"));
        vo.setProducingProjects(projectMapper.countProjectsByStatus("producing"));
        vo.setShippedProjects(projectMapper.countProjectsByStatus("shipped"));
        vo.setCompletedProjects(projectMapper.countProjectsByStatus("completed"));
        vo.setFailedProjects(projectMapper.countProjectsByStatus("failed"));
        
        // 计算众筹成功率
        // 成功项目数 = 众筹成功 + 制作中 + 已发货 + 已完成
        Long totalSuccessful = vo.getSuccessProjects() + vo.getProducingProjects() 
                             + vo.getShippedProjects() + vo.getCompletedProjects();
        // 已结束项目数 = 成功项目数 + 失败项目数
        Long totalFinished = totalSuccessful + vo.getFailedProjects();
        
        if (totalFinished > 0) {
            double successRate = (totalSuccessful * 100.0) / totalFinished;
            vo.setSuccessRate(Math.round(successRate * 100.0) / 100.0); // 保留两位小数
        } else {
            vo.setSuccessRate(0.0);
        }
        
        // 支持统计
        vo.setTotalSupports(supporterMapper.countTotalSupports());
        vo.setTotalAmount(supporterMapper.sumTotalAmount());
        
        // 今日数据统计
        vo.setTodayProjects(projectMapper.countTodayProjects());
        vo.setTodaySupports(supporterMapper.countTodaySupports());
        
        log.info("平台统计数据：总用户={}, 总项目={}, 成功率={}%, 今日项目={}, 今日支持={}", 
                vo.getTotalUsers(), vo.getTotalProjects(), vo.getSuccessRate(), 
                vo.getTodayProjects(), vo.getTodaySupports());
        
        return vo;
    }
    
    @Override
    public List<ProjectRankVO> getHotProjects(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        
        // 查询热门项目
        List<Project> hotProjects = projectMapper.selectHotProjects(limit);
        
        // 转换为VO
        List<ProjectRankVO> voList = new ArrayList<>();
        int rank = 1;
        
        for (Project project : hotProjects) {
            ProjectRankVO vo = new ProjectRankVO();
            vo.setProjectId(project.getId());
            vo.setProjectTitle(project.getTitle());
            vo.setCurrentAmount(project.getCurrentAmount());
            vo.setCurrentSupporters(project.getCurrentSupporters());
            
            // 计算进度百分比（允许超过100%）
            if (project.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
                int percentage = project.getCurrentAmount()
                        .multiply(new BigDecimal(100))
                        .divide(project.getTargetAmount(), 0, BigDecimal.ROUND_DOWN)
                        .intValue();
                vo.setProgressPercentage(percentage); // 允许超过100%
            } else {
                vo.setProgressPercentage(0);
            }
            
            // 查询发起人姓名
            User creator = userMapper.selectById(project.getCreatorId());
            if (creator != null) {
                vo.setCreatorName(creator.getRealName());
            }
            
            vo.setRank(rank++);
            voList.add(vo);
        }
        
        return voList;
    }
    
    @Override
    public Map<String, Object> getMyStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计支持的项目数（去重）
        Long supportCount = supporterMapper.countDistinctProjectsByUser(userId);
        stats.put("supportCount", supportCount != null ? supportCount : 0L);
        
        // 统计累计支持金额
        BigDecimal totalAmount = supporterMapper.sumAmountByUser(userId);
        stats.put("totalAmount", totalAmount != null ? totalAmount : BigDecimal.ZERO);
        
        // 统计发起的项目数
        Long projectCount = projectMapper.countByCreator(userId);
        stats.put("projectCount", projectCount != null ? projectCount : 0L);
        
        log.info("用户[{}]统计数据：支持项目={}, 累计金额={}, 发起项目={}", 
                userId, supportCount, totalAmount, projectCount);
        
        return stats;
    }
    
}

