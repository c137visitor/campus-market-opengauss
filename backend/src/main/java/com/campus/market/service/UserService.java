package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.market.common.BizException;
import com.campus.market.dto.UserUpdateDTO;
import com.campus.market.entity.User;
import com.campus.market.mapper.UserMapper;
import com.campus.market.util.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User me() {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    public void update(UserUpdateDTO dto) {
        if (StringUtils.hasText(dto.getPhone())) {
            Long cnt = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, dto.getPhone())
                    .ne(User::getId, UserContext.getUserId()));
            if (cnt > 0) {
                throw new BizException("手机号已被其他账号使用");
            }
        }
        User user = new User();
        user.setId(UserContext.getUserId());
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        userMapper.updateById(user);
    }
}
