package com.example.student_manage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.student_manage.entity.Admin;

public interface AdminService extends IService<Admin> {
    Admin login(String username, String password);
}
