package com.mall.mapper;

import com.mall.entity.Good;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface GoodMapper {

    List<Good> findAll();

    Good findById(@Param("id") Integer id);

    List<Good> findByIds(@Param("ids") Collection<Integer> ids);

    int insert(Good good);
}
