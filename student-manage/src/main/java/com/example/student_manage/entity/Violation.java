package com.example.student_manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("violation")
public class Violation {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long reservationId;

    private Integer violationType;

    private Integer deductionScore;

    private String description;

    private Integer handleStatus;

    private LocalDateTime createTime;
}
