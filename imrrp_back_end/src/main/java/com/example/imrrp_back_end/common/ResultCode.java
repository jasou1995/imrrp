package com.example.imrrp_back_end.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应结果码枚举
 * 
 * @author YMJ
 */
@Getter
@AllArgsConstructor
public enum ResultCode {
    
    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),
    
    /**
     * 失败
     */
    FAIL(500, "操作失败"),
    
    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),
    
    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权，请先登录"),
    
    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),
    
    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),
    
    /**
     * 用户名已存在
     */
    USERNAME_EXISTS(1001, "用户名已存在"),
    
    /**
     * 手机号已存在
     */
    CONTACT_EXISTS(1002, "手机号已被注册"),
    
    /**
     * 用户名或密码错误
     */
    LOGIN_ERROR(1003, "用户名或密码错误"),
    
    /**
     * 账户已被禁用
     */
    USER_DISABLED(1004, "账户已被禁用"),
    
    /**
     * Token 无效或已过期
     */
    TOKEN_INVALID(1005, "Token 无效或已过期"),
    
    /**
     * 密码错误
     */
    PASSWORD_ERROR(1006, "密码错误");
    
    private final Integer code;
    private final String message;
}





