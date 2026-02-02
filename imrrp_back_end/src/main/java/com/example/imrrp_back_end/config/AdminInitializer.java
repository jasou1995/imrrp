package com.example.imrrp_back_end.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.imrrp_back_end.entity.Admin;
import com.example.imrrp_back_end.mapper.AdminMapper;
import com.example.imrrp_back_end.util.PasswordUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 管理员初始化器
 * 应用启动时自动创建默认管理员账号
 * 
 * @author YMJ
 */
@Component
@Slf4j
public class AdminInitializer {
    

    
    @Autowired
    private AdminMapper adminMapper;
    
    /**
     * 初始化默认管理员账号
     */
    @PostConstruct
    public void initDefaultAdmin() {
        // 检查是否已存在管理员
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, "admin");
        Admin existingAdmin = adminMapper.selectOne(wrapper);
        
        if (existingAdmin == null) {
            // 创建默认管理员
            Admin admin = new Admin();
            admin.setUsername("admin");
            // 密码：123456
            admin.setPassword(PasswordUtil.encode("123456"));
            admin.setNickname("系统管理员");
            // 正常状态
            admin.setStatus(1);
            
            adminMapper.insert(admin);
            log.info("【管理员初始化】默认管理员账号已创建：用户名=admin, 密码=123456");
        }
    }
}

