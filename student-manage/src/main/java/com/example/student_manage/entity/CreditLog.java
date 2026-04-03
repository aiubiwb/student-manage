package com.example.student_manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("credit_log")
public class CreditLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer changeScore;

    private Integer balance;

    private String reason;

    private Long relatedId;

    private LocalDateTime createTime;
}
