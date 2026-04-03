package com.example.student_manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student_manage.entity.TimeSlot;
import com.example.student_manage.mapper.TimeSlotMapper;
import com.example.student_manage.service.TimeSlotService;
import org.springframework.stereotype.Service;

@Service
public class TimeSlotServiceImpl extends ServiceImpl<TimeSlotMapper, TimeSlot> implements TimeSlotService {
}
