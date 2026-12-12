package com.campus.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.market.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT count(*) FROM users WHERE role = 'student'")
    long countStudents();

    @Select("SELECT count(*) FROM users WHERE role = 'student' AND status = 0")
    long countBanned();
}
