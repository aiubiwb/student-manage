package com.example.student_manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student_manage.entity.Violation;
import com.example.student_manage.mapper.ViolationMapper;
import com.example.student_manage.service.ViolationService;
import org.springframework.stereotype.Service;

@Service
public class ViolationServiceImpl extends ServiceImpl<ViolationMapper, Violation> implements ViolationService {
}
