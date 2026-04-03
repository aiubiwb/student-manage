package com.example.student_manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student_manage.entity.CreditLog;
import com.example.student_manage.mapper.CreditLogMapper;
import com.example.student_manage.service.CreditLogService;
import org.springframework.stereotype.Service;

@Service
public class CreditLogServiceImpl extends ServiceImpl<CreditLogMapper, CreditLog> implements CreditLogService {
}
