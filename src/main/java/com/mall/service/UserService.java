package com.mall.service;

import com.mall.entity.User;

public interface UserService {

    /**
     * 按登录名与明文密码校验；失败返回 null。
     */
    User authenticate(String name, String password);

    /**
     * 注册普通用户；参数不合法或登录名已存在时抛 BusinessException。
     */
    void register(String name, String password, String address);
}
