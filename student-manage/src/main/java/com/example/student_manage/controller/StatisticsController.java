package com.example.student_manage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.Reservation;
import com.example.student_manage.entity.User;
import com.example.student_manage.entity.Seat;
import com.example.student_manage.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    @Autowired
    private SeatService seatService;

    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();

        List<Seat> allSeats = seatService.list();
        int totalSeats = allSeats.size();

        QueryWrapper<Reservation> todayWrapper = new QueryWrapper<>();
        todayWrapper.eq("reservation_date", LocalDate.now());
        todayWrapper.in("status", 0, 1, 2);
        long todayReservations = reservationService.count(todayWrapper);

        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("role", "student");
        long totalStudents = userService.count(userWrapper);

        QueryWrapper<Reservation> violationWrapper = new QueryWrapper<>();
        violationWrapper.eq("status", 4);
        long totalViolations = reservationService.count(violationWrapper);

        double occupancyRate = totalSeats > 0 ? (todayReservations * 100.0 / totalSeats) : 0;

        result.put("totalSeats", totalSeats);
        result.put("todayReservations", todayReservations);
        result.put("totalStudents", totalStudents);
        result.put("totalViolations", totalViolations);
        result.put("occupancyRate", Math.round(occupancyRate * 100.0) / 100.0);

        return result;
    }

    @GetMapping("/hourly")
    public Map<String, Object> getHourlyStats() {
        Map<String, Object> result = new HashMap<>();

        QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
        wrapper.eq("reservation_date", LocalDate.now());
        wrapper.in("status", 0, 1, 2);
        List<Reservation> reservations = reservationService.list(wrapper);

        int[] hourlyCount = new int[14];
        for (Reservation r : reservations) {
            int hour = r.getStartTime().getHour();
            if (hour >= 7 && hour <= 20) {
                hourlyCount[hour - 7]++;
            }
        }

        List<Map<String, Object>> data = new ArrayList<>();
        for (int i = 7; i <= 20; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("hour", i + ":00");
            item.put("count", hourlyCount[i - 7]);
            data.add(item);
        }

        result.put("data", data);
        return result;
    }

    @GetMapping("/credit-distribution")
    public Map<String, Object> getCreditDistribution() {
        Map<String, Object> result = new HashMap<>();

        List<User> students = userService.list(new QueryWrapper<User>().eq("role", "student"));

        int excellent = 0;
        int good = 0;
        int fair = 0;
        int poor = 0;

        for (User user : students) {
            int score = user.getCreditScore();
            if (score >= 90) excellent++;
            else if (score >= 70) good++;
            else if (score >= 50) fair++;
            else poor++;
        }

        Map<String, Object> distribution = new HashMap<>();
        distribution.put("excellent", excellent);
        distribution.put("good", good);
        distribution.put("fair", fair);
        distribution.put("poor", poor);

        result.put("distribution", distribution);
        result.put("total", students.size());

        return result;
    }

    @GetMapping("/recent-reservations")
    public Map<String, Object> getRecentReservations() {
        Map<String, Object> result = new HashMap<>();

        QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        wrapper.last("LIMIT 10");
        List<Reservation> reservations = reservationService.list(wrapper);

        List<Map<String, Object>> data = new ArrayList<>();
        for (Reservation r : reservations) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());

            User user = userService.getById(r.getUserId());
            if (user != null) {
                item.put("userName", user.getRealName() + "-" + user.getPhone());
            } else {
                item.put("userName", "未知用户");
            }

            Seat seat = seatService.getById(r.getSeatId());
            if (seat != null) {
                item.put("seatNo", seat.getSeatNo());
            } else {
                item.put("seatNo", "未知座位");
            }

            item.put("date", r.getReservationDate());
            item.put("time", r.getStartTime() + " - " + r.getEndTime());
            item.put("status", r.getStatus());
            data.add(item);
        }

        result.put("data", data);
        return result;
    }
}
