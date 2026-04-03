package com.example.student_manage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.student_manage.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
