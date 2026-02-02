package com.example.imrrp_back_end;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 生成管理员密码的工具类
 * 用于生成默认管理员账号的 BCrypt 密码哈希
 */
public class GenerateAdminPassword {
    
    private static final Logger log = LoggerFactory.getLogger(GenerateAdminPassword.class);
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "123456";
        String encoded = encoder.encode(password);
        log.info("【密码生成】密码: {}", password);
        log.info("【密码生成】BCrypt 哈希: {}", encoded);
        log.info("【密码生成】验证密码是否正确: {}", encoder.matches(password, encoded));
    }
}

