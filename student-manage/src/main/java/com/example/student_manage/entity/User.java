package com.example.student_manage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String nickname;

    private String realName;

    private String studentNo;

    private String phone;

    private String password;

    private String avatar;

    private Integer creditScore;

    private Integer status;

    private String role;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
