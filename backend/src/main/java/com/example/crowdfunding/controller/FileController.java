package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-14
 */
@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {
    
    @Autowired
    private JwtUtils jwtUtils;
    
    // 上传目录配置（使用项目根目录的绝对路径）
    private static final String UPLOAD_BASE_PATH = System.getProperty("user.dir") + File.separator + "uploads" + File.separator;
    
    /**
     * 通用文件上传接口（用于项目图片等）
     */
    @PostMapping("/upload")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file,
                                     HttpServletRequest request) {
        try {
            // 验证用户登录
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return Result.error(401, "未登录");
            }
            
            // 验证文件
            if (file.isEmpty()) {
                return Result.error("请选择文件");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }
            
            // 验证文件大小（限制5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("图片大小不能超过5MB");
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            // 按日期分目录（使用File.separator确保跨平台兼容）
            String dateFolder = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy" + File.separator + "MM" + File.separator + "dd"));
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 创建上传目录（绝对路径）
            Path uploadDir = Paths.get(UPLOAD_BASE_PATH + dateFolder);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 保存文件
            Path filePath = uploadDir.resolve(fileName);
            file.transferTo(filePath.toFile());
            
            // 返回访问URL（使用/分隔符，浏览器标准）
            String fileUrl = "/uploads/" + dateFolder.replace(File.separator, "/") + "/" + fileName;
            
            log.info("用户[{}]上传文件成功：{}", userId, fileUrl);
            
            // 注意：Result.success的参数顺序是 (message, data)
            return Result.success("上传成功", fileUrl);
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传用户头像
     */
    @PostMapping("/upload-avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file,
                                       HttpServletRequest request) {
        try {
            // 验证用户登录
            Long userId = getUserIdFromRequest(request);
            if (userId == null) {
                return Result.error(401, "未登录");
            }
            
            // 验证文件
            if (file.isEmpty()) {
                return Result.error("请选择文件");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }
            
            // 验证文件大小（限制2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过2MB");
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            // 按日期分目录（使用File.separator确保跨平台兼容）
            String dateFolder = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy" + File.separator + "MM" + File.separator + "dd"));
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 创建上传目录（绝对路径）
            Path uploadDir = Paths.get(UPLOAD_BASE_PATH + "avatars" + File.separator + dateFolder);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 保存文件
            Path filePath = uploadDir.resolve(fileName);
            file.transferTo(filePath.toFile());
            
            // 返回访问URL（使用/分隔符，浏览器标准）
            String fileUrl = "/uploads/avatars/" + dateFolder.replace(File.separator, "/") + "/" + fileName;
            
            log.info("用户[{}]上传头像成功：{}", userId, fileUrl);
            
            // 注意：Result.success的参数顺序是 (message, data)
            return Result.success("上传成功", fileUrl);
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtils.getUserIdFromToken(token);
            }
        } catch (Exception e) {
            log.error("获取用户ID失败", e);
        }
        return null;
    }
    
}
