package com.example.student_manage.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.Admin;
import com.example.student_manage.mapper.AdminMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private AdminMapper adminMapper;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        QueryWrapper<Admin> wrapper = new QueryWrapper<>();
        wrapper.eq("username", "admin");
        Admin existingAdmin = adminMapper.selectOne(wrapper);

        if (existingAdmin == null) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRealName("系统管理员");
            admin.setStatus(0);
            adminMapper.insert(admin);
            System.out.println("默认管理员账号已创建: admin / admin123");
        }
    }
}
