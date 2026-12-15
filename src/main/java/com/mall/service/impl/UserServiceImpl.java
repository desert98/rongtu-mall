package com.mall.service.impl;

import com.mall.common.BusinessException;
import com.mall.entity.User;
import com.mall.mapper.UserMapper;
import com.mall.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户业务：登录校验与注册。见 docs/roles/user.md 与 docs/contract/02_api.md 第 3、4 条。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User authenticate(String name, String password) {
        if (name == null || password == null) {
            return null;
        }
        User user = userMapper.findByName(name.trim());
        if (user == null || !password.equals(user.getPassword())) {
            return null;
        }
        return user;
    }

    @Override
    public void register(String name, String password, String address) {
        if (isBlank(name) || isBlank(password) || isBlank(address)) {
            throw new BusinessException("用户名、密码和收货地址不能为空");
        }
        String loginName = name.trim();
        if (userMapper.findByName(loginName) != null) {
            throw new BusinessException("用户名已被注册");
        }
        User user = new User();
        user.setName(loginName);
        user.setPassword(password);
        user.setAddress(address);
        user.setIsAdmin(false);
        userMapper.insert(user);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
