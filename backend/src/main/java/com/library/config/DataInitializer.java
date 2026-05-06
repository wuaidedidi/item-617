package com.library.config;

import com.library.entity.User;
import com.library.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 确保admin账户密码正确
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        // 检查并修复admin用户密码
        User admin = userMapper.findByUsername("admin");
        if (admin != null) {
            // 验证密码是否正确
            if (!passwordEncoder.matches("123456", admin.getPassword())) {
                admin.setPassword(passwordEncoder.encode("123456"));
                userMapper.updateById(admin);
                logger.info("Admin用户密码已重置");
            }
        }
        
        // 检查并修复user1用户密码
        User user1 = userMapper.findByUsername("user1");
        if (user1 != null) {
            if (!passwordEncoder.matches("123456", user1.getPassword())) {
                user1.setPassword(passwordEncoder.encode("123456"));
                userMapper.updateById(user1);
                logger.info("User1用户密码已重置");
            }
        }
        
        logger.info("数据初始化检查完成");
    }
}
