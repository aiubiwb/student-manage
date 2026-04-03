package com.example.student_manage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student_manage.entity.Admin;
import com.example.student_manage.mapper.AdminMapper;
import com.example.student_manage.service.AdminService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Admin login(String username, String password) {
        QueryWrapper<Admin> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        Admin admin = this.getOne(wrapper);

        if (admin == null) {
            return null;
        }

        if (admin.getStatus() != 0) {
            return null;
        }

        if (passwordEncoder.matches(password, admin.getPassword()) || password.equals(admin.getPassword())) {
            admin.setPassword(null);
            return admin;
        }

        return null;
    }
}
