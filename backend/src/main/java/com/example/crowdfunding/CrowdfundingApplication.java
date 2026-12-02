package com.example.crowdfunding;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 毕业季文创众筹平台主启动类
 * 
 * @author crowdfunding contributors
 * @date 2025-10-10
 */
@SpringBootApplication
@MapperScan("com.example.crowdfunding.mapper")
@EnableScheduling // 启用定时任务
public class CrowdfundingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrowdfundingApplication.class, args);
        System.out.println("========================================");
        System.out.println("毕业季文创众筹平台启动成功！");
        System.out.println("访问地址: http://localhost:8080/api");
        System.out.println("========================================");
    }

}

