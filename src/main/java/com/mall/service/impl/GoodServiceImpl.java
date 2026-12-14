package com.mall.service.impl;

import com.mall.entity.Good;
import com.mall.mapper.GoodMapper;
import com.mall.service.GoodService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 骨架占位：由 zhengyv 实现，见 docs/roles/good.md。
 */
@Service
public class GoodServiceImpl implements GoodService {

    private final GoodMapper goodMapper;

    public GoodServiceImpl(GoodMapper goodMapper) {
        this.goodMapper = goodMapper;
    }

    @Override
    public List<Good> listAll() {
        throw new UnsupportedOperationException("TODO(zhengyv): GoodServiceImpl.listAll");
    }

    @Override
    public Good get(Integer id) {
        throw new UnsupportedOperationException("TODO(zhengyv): GoodServiceImpl.get");
    }

    @Override
    public List<Good> listByIds(Collection<Integer> ids) {
        throw new UnsupportedOperationException("TODO(zhengyv): GoodServiceImpl.listByIds");
    }

    @Override
    public Good add(String name, Double price, String pictureUrl) {
        throw new UnsupportedOperationException("TODO(zhengyv): GoodServiceImpl.add");
    }
}
