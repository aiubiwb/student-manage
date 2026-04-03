package com.example.student_manage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.TimeSlot;
import com.example.student_manage.service.TimeSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/timeslot")
public class TimeSlotController {

    @Autowired
    private TimeSlotService timeSlotService;

    @GetMapping("/list")
    public List<TimeSlot> list() {
        return timeSlotService.list();
    }

    @GetMapping("/active")
    public List<TimeSlot> getActiveSlots() {
        QueryWrapper<TimeSlot> wrapper = new QueryWrapper<>();
        wrapper.eq("is_active", 1);
        return timeSlotService.list(wrapper);
    }

    @PostMapping
    public Map<String, Object> save(@RequestBody TimeSlot timeSlot) {
        Map<String, Object> result = new HashMap<>();
        if (timeSlot.getId() == null) {
            timeSlot.setCreateTime(LocalDateTime.now());
        }
        boolean success = timeSlotService.saveOrUpdate(timeSlot);
        result.put("success", success);
        result.put("message", success ? "保存成功" : "保存失败");
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = timeSlotService.removeById(id);
        result.put("success", success);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }
}
