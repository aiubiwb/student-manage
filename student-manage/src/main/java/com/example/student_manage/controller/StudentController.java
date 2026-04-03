package com.example.student_manage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.User;
import com.example.student_manage.service.UserService;
import com.example.student_manage.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private UserService userService;

    private static final Map<String, String> verifyCodes = new HashMap<>();
    private static final long CODE_EXPIRE_TIME = 5 * 60 * 1000;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();

        String studentNo = params.get("studentNo");
        String realName = params.get("realName");
        String phone = params.get("phone");
        String password = params.get("password");
        String nickname = params.get("nickname");

        if (studentNo == null || studentNo.isEmpty() ||
            realName == null || realName.isEmpty() ||
            phone == null || phone.isEmpty() ||
            password == null || password.isEmpty()) {
            result.put("success", false);
            result.put("message", "请填写完整信息");
            return result;
        }

        studentNo = studentNo.trim();
        phone = phone.trim();

        if (!studentNo.matches("^\\d{7}$")) {
            result.put("success", false);
            result.put("message", "学号必须为7位数字");
            return result;
        }

        if (!phone.matches("^1\\d{10}$")) {
            result.put("success", false);
            result.put("message", "手机号必须为11位数字，以1开头");
            return result;
        }

        if (studentNo.contains(" ") || phone.contains(" ")) {
            result.put("success", false);
            result.put("message", "学号和手机号不能包含空格");
            return result;
        }

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", studentNo);
        User existByStudentNo = userService.getOne(wrapper);

        if (existByStudentNo != null) {
            result.put("success", false);
            result.put("message", "该学号已被注册");
            return result;
        }

        wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone);
        User existByPhone = userService.getOne(wrapper);

        if (existByPhone != null) {
            result.put("success", false);
            result.put("message", "该手机号已被注册");
            return result;
        }

        User user = new User();
        user.setStudentNo(studentNo);
        user.setRealName(realName);
        user.setNickname(nickname != null && !nickname.isEmpty() ? nickname : realName);
        user.setPhone(phone);
        user.setPassword(password);
        user.setCreditScore(100);
        user.setStatus(0);
        user.setRole("student");

        boolean success = userService.save(user);

        if (success) {
            result.put("success", true);
            result.put("message", "注册成功");
            result.put("userId", user.getId());
        } else {
            result.put("success", false);
            result.put("message", "注册失败");
        }

        return result;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();

        String studentNoOrPhone = params.get("studentNoOrPhone");
        String password = params.get("password");

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", studentNoOrPhone);
        wrapper.or(w -> w.eq("phone", studentNoOrPhone));
        User user = userService.getOne(wrapper);

        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在，请先注册");
            return result;
        }

        if (!password.equals(user.getPassword())) {
            result.put("success", false);
            result.put("message", "密码错误");
            return result;
        }

        if (user.getStatus() == 1) {
            result.put("success", false);
            result.put("message", "账号已被禁用");
            return result;
        }

        String token = JwtUtils.generateToken(user.getId(), user.getNickname(), "student");

        result.put("success", true);
        result.put("message", "登录成功");
        result.put("token", token);
        result.put("user", user);

        return result;
    }

    @PostMapping("/send-code")
    public Map<String, Object> sendCode(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        String phone = params.get("phone");

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone);
        User user = userService.getOne(wrapper);

        if (user == null) {
            result.put("success", false);
            result.put("message", "该手机号未注册");
            return result;
        }

        String code = String.format("%06d", new Random().nextInt(1000000));
        verifyCodes.put(phone, code);

        System.out.println("验证码: " + code);

        result.put("success", true);
        result.put("message", "验证码已发送（模拟）");
        result.put("code", code);
        return result;
    }

    @PostMapping("/reset-password")
    public Map<String, Object> resetPassword(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        String phone = params.get("phone");
        String code = params.get("code");
        String newPassword = params.get("newPassword");

        String savedCode = verifyCodes.get(phone);
        if (savedCode == null || !savedCode.equals(code)) {
            result.put("success", false);
            result.put("message", "验证码错误或已过期");
            return result;
        }

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("phone", phone);
        User user = userService.getOne(wrapper);

        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        user.setPassword(newPassword);
        boolean success = userService.updateById(user);

        verifyCodes.remove(phone);

        result.put("success", success);
        result.put("message", success ? "密码重置成功" : "密码重置失败");
        return result;
    }

    @GetMapping("/info/{id}")
    public Map<String, Object> getInfoById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        User user = userService.getById(id);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }
        result.put("success", true);
        result.put("user", user);
        return result;
    }

    @GetMapping("/info")
    public Map<String, Object> getInfo(@RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> result = new HashMap<>();

        if (token == null || token.isEmpty() || !JwtUtils.validateToken(token)) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }

        Long userId = JwtUtils.getUserId(token);
        User user = userService.getById(userId);

        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        result.put("success", true);
        result.put("user", user);

        return result;
    }
}
