package com.example.student_manage.controller;

import com.example.student_manage.entity.Admin;
import com.example.student_manage.service.AdminService;
import com.example.student_manage.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();

        String username = params.get("username");
        String password = params.get("password");

        Admin admin = adminService.login(username, password);

        if (admin == null) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return result;
        }

        String token = JwtUtils.generateToken(admin.getId(), admin.getUsername(), "admin");

        result.put("success", true);
        result.put("message", "登录成功");
        result.put("token", token);
        result.put("admin", admin);

        return result;
    }

    @GetMapping("/info")
    public Map<String, Object> getInfo(@RequestHeader("Authorization") String token) {
        Map<String, Object> result = new HashMap<>();

        if (!JwtUtils.validateToken(token)) {
            result.put("success", false);
            result.put("message", "token已失效");
            return result;
        }

        result.put("success", true);
        result.put("username", JwtUtils.getUsername(token));
        result.put("role", JwtUtils.getRole(token));

        return result;
    }
}
