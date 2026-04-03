package com.example.student_manage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.student_manage.entity.Seat;
import com.example.student_manage.mapper.SeatMapper;
import com.example.student_manage.service.SeatService;
import org.springframework.stereotype.Service;

@Service
public class SeatServiceImpl extends ServiceImpl<SeatMapper, Seat> implements SeatService {
}
