package com.example.student_manage.controller;

import com.example.student_manage.entity.Seat;
import com.example.student_manage.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seat")
public class SeatController {

    @Autowired
    private SeatService seatService;

    @GetMapping("/list")
    public List<Seat> list() {
        return seatService.list();
    }

    @GetMapping("/{id}")
    public Seat getById(@PathVariable Long id) {
        return seatService.getById(id);
    }

    @PostMapping
    public boolean save(@RequestBody Seat seat) {
        return seatService.save(seat);
    }

    @PutMapping
    public boolean update(@RequestBody Seat seat) {
        return seatService.updateById(seat);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return seatService.removeById(id);
    }
}
