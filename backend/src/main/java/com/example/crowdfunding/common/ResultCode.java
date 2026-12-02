package com.example.crowdfunding.common;

import lombok.Getter;

/**
 * 响应码枚举
 *
 * @author crowdfunding contributors
 * @date 2025-10-10
 */
@Getter
public enum ResultCode {
    
    /* 成功状态码 */
    SUCCESS(200, "操作成功"),
    
    /* 客户端错误 */
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证（未登录）"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    
    /* 业务错误码 - 用户模块 (10xxx) */
    USER_EXISTS(10001, "用户名已存在"),
    USER_NOT_FOUND(10002, "用户不存在"),
    PASSWORD_ERROR(10003, "密码错误"),
    ACCOUNT_DISABLED(10004, "账号已被禁用"),
    TOKEN_INVALID(10005, "Token无效或已过期"),
    
    /* 业务错误码 - 项目模块 (20xxx) */
    PROJECT_NOT_FOUND(20001, "项目不存在"),
    PROJECT_STATUS_ERROR(20002, "项目状态不正确"),
    ALREADY_SUPPORTED(20003, "已支持过该项目"),
    SUPPORT_LIMIT_EXCEEDED(20004, "支持数量超出限制"),
    PROJECT_NOT_IN_CROWDFUNDING(20005, "项目不在众筹中"),
    NOT_PROJECT_CREATOR(20006, "您不是项目发起人"),
    
    /* 业务错误码 - 文件模块 (30xxx) */
    FILE_UPLOAD_FAILED(30001, "文件上传失败"),
    FILE_TYPE_NOT_ALLOWED(30002, "文件类型不支持"),
    FILE_SIZE_EXCEEDED(30003, "文件大小超出限制"),
    
    /* 服务器错误 */
    ERROR(500, "服务器内部错误"),
    DATABASE_ERROR(500, "数据库操作失败");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 消息
     */
    private final String message;
    
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    
}

