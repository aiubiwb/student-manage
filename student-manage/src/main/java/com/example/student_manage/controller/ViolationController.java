package com.example.student_manage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.Reservation;
import com.example.student_manage.entity.Seat;
import com.example.student_manage.entity.User;
import com.example.student_manage.entity.Violation;
import com.example.student_manage.entity.CreditLog;
import com.example.student_manage.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/violation")
public class ViolationController {

    @Autowired
    private ViolationService violationService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private CreditLogService creditLogService;

    @GetMapping("/list")
    public List<Map<String, Object>> list() {
        List<Violation> violations = violationService.list();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Violation v : violations) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", v.getId());
            item.put("userId", v.getUserId());
            item.put("reservationId", v.getReservationId());
            item.put("violationType", v.getViolationType());
            item.put("deductionScore", v.getDeductionScore());
            item.put("description", v.getDescription());
            item.put("handleStatus", v.getHandleStatus());
            item.put("createTime", v.getCreateTime());

            User user = userService.getById(v.getUserId());
            if (user != null) {
                item.put("userName", user.getRealName() + "-" + user.getPhone());
            } else {
                item.put("userName", "未知用户");
            }

            if (v.getReservationId() != null) {
                Reservation reservation = reservationService.getById(v.getReservationId());
                if (reservation != null) {
                    Seat seat = seatService.getById(reservation.getSeatId());
                    if (seat != null) {
                        item.put("seatNo", seat.getSeatNo());
                    } else {
                        item.put("seatNo", "未知座位");
                    }
                } else {
                    item.put("seatNo", "未知座位");
                }
            } else {
                item.put("seatNo", "未知座位");
            }

            result.add(item);
        }

        return result;
    }

    @GetMapping("/user/{userId}")
    public List<Violation> getByUserId(@PathVariable Long userId) {
        QueryWrapper<Violation> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");
        return violationService.list(wrapper);
    }

    @PutMapping("/handle/{id}")
    public Map<String, Object> handle(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        Violation violation = violationService.getById(id);
        if (violation == null) {
            result.put("success", false);
            result.put("message", "违规记录不存在");
            return result;
        }

        violation.setHandleStatus(1);
        boolean success = violationService.updateById(violation);

        result.put("success", success);
        result.put("message", success ? "处理成功" : "处理失败");
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> createViolation(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();

        Long userId = Long.valueOf(params.get("userId").toString());
        Long reservationId = Long.valueOf(params.get("reservationId").toString());
        Integer violationType = Integer.valueOf(params.get("violationType").toString());
        Integer deductionScore = Integer.valueOf(params.get("deductionScore").toString());
        String description = params.get("description").toString();

        User user = userService.getById(userId);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        int newCreditScore = Math.max(0, user.getCreditScore() - deductionScore);
        user.setCreditScore(newCreditScore);
        userService.updateById(user);

        Violation violation = new Violation();
        violation.setUserId(userId);
        violation.setReservationId(reservationId);
        violation.setViolationType(violationType);
        violation.setDeductionScore(deductionScore);
        violation.setDescription(description);
        violation.setHandleStatus(0);
        violation.setCreateTime(LocalDateTime.now());
        violationService.save(violation);

        CreditLog creditLog = new CreditLog();
        creditLog.setUserId(userId);
        creditLog.setChangeScore(-deductionScore);
        creditLog.setBalance(newCreditScore);
        creditLog.setReason(description);
        creditLog.setRelatedId(reservationId);
        creditLog.setCreateTime(LocalDateTime.now());
        creditLogService.save(creditLog);

        result.put("success", true);
        result.put("message", "违规记录已创建，信用分已扣除");
        return result;
    }
}
