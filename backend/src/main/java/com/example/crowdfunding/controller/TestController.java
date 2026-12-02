package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-10
 */
@RestController
@RequestMapping("/test")
public class TestController {
    
    /**
     * 测试接口
     */
    @GetMapping("/hello")
    public Result<Map<String, Object>> hello() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "毕业季文创众筹平台API运行正常！");
        data.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        data.put("version", "1.0.0");
        
        return Result.success("测试成功", data);
    }
    
}

