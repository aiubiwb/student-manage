package com.example.student_manage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.*;
import com.example.student_manage.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private SeatService seatService;

    @Autowired
    private UserService userService;

    @Autowired
    private ViolationService violationService;

    @Autowired
    private CreditLogService creditLogService;

    @Autowired
    private NotificationService notificationService;

    private final ReentrantLock lock = new ReentrantLock();

    @GetMapping("/list")
    public List<Map<String, Object>> list() {
        List<Reservation> reservations = reservationService.list();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Reservation r : reservations) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", r.getId());
            item.put("userId", r.getUserId());
            item.put("seatId", r.getSeatId());
            item.put("reservationDate", r.getReservationDate());
            item.put("startTime", r.getStartTime());
            item.put("endTime", r.getEndTime());
            item.put("status", r.getStatus());
            item.put("checkinTime", r.getCheckinTime());
            item.put("checkoutTime", r.getCheckoutTime());
            item.put("cancelTime", r.getCancelTime());
            item.put("createTime", r.getCreateTime());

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

            result.add(item);
        }

        return result;
    }

    @GetMapping("/{id}")
    public Reservation getById(@PathVariable Long id) {
        return reservationService.getById(id);
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Reservation reservation) {
        Map<String, Object> result = new HashMap<>();

        lock.lock();
        try {
            User user = userService.getById(reservation.getUserId());
            if (user == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }

            if (user.getCreditScore() < 60) {
                result.put("success", false);
                result.put("message", "信用分不足60分，暂无法预约");
                return result;
            }

            QueryWrapper<Seat> seatWrapper = new QueryWrapper<>();
            seatWrapper.eq("id", reservation.getSeatId());
            Seat seat = seatService.getOne(seatWrapper);

            if (seat == null) {
                result.put("success", false);
                result.put("message", "座位不存在");
                return result;
            }

            if (seat.getStatus() != 0) {
                result.put("success", false);
                result.put("message", "座位不可用");
                return result;
            }

            QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
            wrapper.eq("seat_id", reservation.getSeatId());
            wrapper.eq("reservation_date", reservation.getReservationDate());
            wrapper.in("status", 0, 1);
            wrapper.and(w -> w
                    .lt("start_time", reservation.getEndTime())
                    .gt("end_time", reservation.getStartTime())
            );

            List<Reservation> conflictReservations = reservationService.list(wrapper);
            if (!conflictReservations.isEmpty()) {
                result.put("success", false);
                result.put("message", "该时间段座位已被预约");
                return result;
            }

            reservation.setStatus(0);
            reservation.setCreateTime(LocalDateTime.now());

            boolean success = reservationService.save(reservation);

            if (success) {
                seat.setStatus(1);
                seatService.updateById(seat);

                Notification notification = new Notification();
                notification.setUserId(reservation.getUserId());
                notification.setTitle("预约成功");
                notification.setContent("您已成功预约座位 " + seat.getSeatNo() + "，预约日期：" + reservation.getReservationDate() + "，时间段：" + reservation.getStartTime() + " - " + reservation.getEndTime());
                notification.setType(1);
                notification.setIsRead(0);
                notification.setCreateTime(LocalDateTime.now());
                notificationService.save(notification);
            }

            result.put("success", success);
            result.put("message", success ? "预约成功" : "预约失败");
        } finally {
            lock.unlock();
        }

        return result;
    }

    @PutMapping("/checkin/{id}")
    public Map<String, Object> checkin(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            result.put("success", false);
            result.put("message", "预约记录不存在");
            return result;
        }

        if (reservation.getStatus() != 0) {
            result.put("success", false);
            result.put("message", "当前状态不允许签到");
            return result;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationStart = LocalDateTime.of(reservation.getReservationDate(), reservation.getStartTime());

        if (now.isAfter(reservationStart.plusMinutes(15))) {
            result.put("success", false);
            result.put("message", "已超过预约时间15分钟，签到失效");
            return result;
        }

        reservation.setStatus(1);
        reservation.setCheckinTime(now);
        boolean success = reservationService.updateById(reservation);

        if (success) {
            Seat seat = seatService.getById(reservation.getSeatId());
            Notification notification = new Notification();
            notification.setUserId(reservation.getUserId());
            notification.setTitle("签到成功");
            notification.setContent("您已成功签到座位 " + (seat != null ? seat.getSeatNo() : "") + "，开始计时学习");
            notification.setType(2);
            notification.setIsRead(0);
            notification.setCreateTime(LocalDateTime.now());
            notificationService.save(notification);
        }

        result.put("success", success);
        result.put("message", success ? "签到成功" : "签到失败");
        return result;
    }

    @PutMapping("/checkout/{id}")
    public Map<String, Object> checkout(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            result.put("success", false);
            result.put("message", "预约记录不存在");
            return result;
        }

        if (reservation.getStatus() != 1) {
            result.put("success", false);
            result.put("message", "当前状态不允许签退");
            return result;
        }

        QueryWrapper<Seat> seatWrapper = new QueryWrapper<>();
        seatWrapper.eq("id", reservation.getSeatId());
        Seat seat = seatService.getOne(seatWrapper);

        reservation.setStatus(2);
        reservation.setCheckoutTime(LocalDateTime.now());
        boolean success = reservationService.updateById(reservation);

        if (success && seat != null) {
            seat.setStatus(0);
            seatService.updateById(seat);
        }

        result.put("success", success);
        result.put("message", success ? "签退成功" : "签退成功");
        return result;
    }

    @PutMapping("/cancel/{id}")
    public Map<String, Object> cancel(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            result.put("success", false);
            result.put("message", "预约记录不存在");
            return result;
        }

        if (reservation.getStatus() != 0) {
            result.put("success", false);
            result.put("message", "当前状态不允许取消");
            return result;
        }

        LocalDateTime now = LocalDateTime.now();

        reservation.setStatus(3);
        reservation.setCancelTime(now);
        boolean success = reservationService.updateById(reservation);

        if (success) {
            QueryWrapper<Seat> seatWrapper = new QueryWrapper<>();
            seatWrapper.eq("id", reservation.getSeatId());
            Seat seat = seatService.getOne(seatWrapper);
            if (seat != null) {
                seat.setStatus(0);
                seatService.updateById(seat);
            }

            User user = userService.getById(reservation.getUserId());
            if (user != null) {
                int newCredit = Math.max(0, user.getCreditScore() - 10);
                user.setCreditScore(newCredit);
                userService.updateById(user);

                Violation violation = new Violation();
                violation.setUserId(reservation.getUserId());
                violation.setReservationId(reservation.getId());
                violation.setViolationType(2);
                violation.setDeductionScore(10);
                violation.setDescription("用户取消预约");
                violation.setHandleStatus(0);
                violation.setCreateTime(now);
                violationService.save(violation);

                CreditLog creditLog = new CreditLog();
                creditLog.setUserId(reservation.getUserId());
                creditLog.setChangeScore(-10);
                creditLog.setBalance(newCredit);
                creditLog.setReason("取消预约扣分");
                creditLog.setRelatedId(reservation.getId());
                creditLog.setCreateTime(now);
                creditLogService.save(creditLog);

                seat = seatService.getById(reservation.getSeatId());
                Notification notification = new Notification();
                notification.setUserId(reservation.getUserId());
                notification.setTitle("预约已取消");
                notification.setContent("您已取消座位 " + (seat != null ? seat.getSeatNo() : "") + " 的预约，因取消时间距预约开始不足2小时，扣除10信用分");
                notification.setType(4);
                notification.setIsRead(0);
                notification.setCreateTime(now);
                notificationService.save(notification);

                result.put("creditDeducted", 10);
                result.put("newCredit", newCredit);
            }
        }

        result.put("success", success);
        result.put("message", success ? "取消成功，扣10信用分" : "取消失败");
        return result;
    }

    @PutMapping("/admin/cancel/{id}")
    public Map<String, Object> adminCancel(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            result.put("success", false);
            result.put("message", "预约记录不存在");
            return result;
        }

        if (reservation.getStatus() != 0 && reservation.getStatus() != 1) {
            result.put("success", false);
            result.put("message", "当前状态不允许取消");
            return result;
        }

        LocalDateTime now = LocalDateTime.now();

        reservation.setStatus(3);
        reservation.setCancelTime(now);
        boolean success = reservationService.updateById(reservation);

        if (success) {
            QueryWrapper<Seat> seatWrapper = new QueryWrapper<>();
            seatWrapper.eq("id", reservation.getSeatId());
            Seat seat = seatService.getOne(seatWrapper);
            if (seat != null) {
                seat.setStatus(0);
                seatService.updateById(seat);
            }
        }

        result.put("success", success);
        result.put("message", success ? "管理员取消成功" : "取消失败");
        return result;
    }

    @PostMapping("/check-violations")
    public Map<String, Object> checkViolations() {
        Map<String, Object> result = new HashMap<>();

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalTime cutoffTime = now.toLocalTime().minusMinutes(15);

        QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
        wrapper.eq("reservation_date", today);
        wrapper.eq("status", 0);
        wrapper.lt("start_time", cutoffTime);
        List<Reservation> noShowReservations = reservationService.list(wrapper);

        int count = 0;
        for (Reservation reservation : noShowReservations) {
            reservation.setStatus(4);
            reservationService.updateById(reservation);

            User user = userService.getById(reservation.getUserId());
            if (user != null) {
                int newScore = Math.max(0, user.getCreditScore() - 10);
                user.setCreditScore(newScore);
                userService.updateById(user);

                Violation violation = new Violation();
                violation.setUserId(reservation.getUserId());
                violation.setReservationId(reservation.getId());
                violation.setViolationType(1);
                violation.setDeductionScore(10);
                violation.setDescription("未签到违约");
                violation.setHandleStatus(0);
                violation.setCreateTime(now);
                violationService.save(violation);

                CreditLog creditLog = new CreditLog();
                creditLog.setUserId(reservation.getUserId());
                creditLog.setChangeScore(-10);
                creditLog.setBalance(newScore);
                creditLog.setReason("未签到违约");
                creditLog.setRelatedId(reservation.getId());
                creditLog.setCreateTime(now);
                creditLogService.save(creditLog);

                Seat seat = seatService.getById(reservation.getSeatId());
                Notification notification = new Notification();
                notification.setUserId(reservation.getUserId());
                notification.setTitle("违约记录");
                notification.setContent("您预约的座位 " + (seat != null ? seat.getSeatNo() : "") + " 未在规定时间内签到，已被记为违约，扣除10信用分");
                notification.setType(3);
                notification.setIsRead(0);
                notification.setCreateTime(now);
                notificationService.save(notification);
            }
            count++;
        }

        result.put("success", true);
        result.put("count", count);
        result.put("message", "检测到" + count + "条违约记录");
        return result;
    }

    @PostMapping
    public boolean save(@RequestBody Reservation reservation) {
        return reservationService.save(reservation);
    }

    @PutMapping
    public boolean update(@RequestBody Reservation reservation) {
        return reservationService.updateById(reservation);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return reservationService.removeById(id);
    }
}
