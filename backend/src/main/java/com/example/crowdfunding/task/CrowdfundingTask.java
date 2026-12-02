package com.example.crowdfunding.task;

import com.example.crowdfunding.service.ProjectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 众筹定时任务
 *
 * @author crowdfunding contributors
 * @date 2025-10-11
 */
@Slf4j
@Component
public class CrowdfundingTask {
    
    @Autowired
    private ProjectService projectService;
    
    /**
     * 每小时检查一次众筹项目状态
     * cron表达式：0 0 * * * ? 表示每小时的第0分第0秒执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void checkCrowdfundingStatus() {
        log.info("=== 定时任务：检查众筹项目状态 ===");
        try {
            projectService.checkAndUpdateCrowdfundingStatus();
        } catch (Exception e) {
            log.error("检查众筹项目状态时发生错误", e);
        }
    }
    
    /**
     * 测试用：每5分钟检查一次（仅用于开发测试）
     * 生产环境请注释或删除此方法
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkCrowdfundingStatusTest() {
        log.info("=== 测试定时任务：检查众筹项目状态 ===");
        try {
            projectService.checkAndUpdateCrowdfundingStatus();
        } catch (Exception e) {
            log.error("检查众筹项目状态时发生错误", e);
        }
    }
    
}

