package com.example.student_manage.task;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.student_manage.entity.Reservation;
import com.example.student_manage.entity.User;
import com.example.student_manage.service.ReservationService;
import com.example.student_manage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CreditRecoveryTask {

    @Autowired
    private UserService userService;

    @Autowired
    private ReservationService reservationService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void recoverCreditPoints() {
        LocalDate yesterday = LocalDate.now().minusDays(1);

        QueryWrapper<Reservation> violationWrapper = new QueryWrapper<>();
        violationWrapper.eq("reservation_date", yesterday);
        violationWrapper.in("status", 3, 4);
        List<Reservation> violations = reservationService.list(violationWrapper);

        Set<Long> usersWithViolation = violations.stream()
                .map(Reservation::getUserId)
                .distinct()
                .collect(Collectors.toSet());

        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.lt("credit_score", 100);
        List<User> usersToRecover = userService.list(userWrapper);

        int recoveredCount = 0;
        for (User user : usersToRecover) {
            if (!usersWithViolation.contains(user.getId())) {
                int newCredit = Math.min(100, user.getCreditScore() + 10);
                user.setCreditScore(newCredit);
                userService.updateById(user);
                recoveredCount++;
                System.out.println("用户 " + user.getRealName() + " 信用分恢复至 " + newCredit);
            }
        }

        System.out.println("信用分恢复完成，共恢复 " + recoveredCount + " 人");
    }
}
