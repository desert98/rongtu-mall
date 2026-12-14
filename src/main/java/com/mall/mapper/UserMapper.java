package com.mall.mapper;

import com.mall.entity.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {

    User findById(@Param("id") Integer id);

    User findByName(@Param("name") String name);

    int insert(User user);
}
