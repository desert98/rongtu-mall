package com.mall.service.impl;

import com.mall.entity.User;
import com.mall.mapper.UserMapper;
import com.mall.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 骨架占位：由 singen78 实现，见 docs/roles/user.md。
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User authenticate(String name, String password) {
        throw new UnsupportedOperationException("TODO(singen78): UserServiceImpl.authenticate");
    }

    @Override
    public void register(String name, String password, String address) {
        throw new UnsupportedOperationException("TODO(singen78): UserServiceImpl.register");
    }
}
