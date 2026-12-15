package com.mall.service.impl;

import com.mall.common.BusinessException;
import com.mall.entity.Good;
import com.mall.mapper.GoodMapper;
import com.mall.service.GoodService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 商品业务实现：查询与上架，见 docs/roles/good.md 与 docs/contract/02_api.md。
 */
@Service
public class GoodServiceImpl implements GoodService {

    private final GoodMapper goodMapper;

    public GoodServiceImpl(GoodMapper goodMapper) {
        this.goodMapper = goodMapper;
    }

    @Override
    public List<Good> listAll() {
        return goodMapper.findAll();
    }

    @Override
    public Good get(Integer id) {
        if (id == null) {
            return null;
        }
        return goodMapper.findById(id);
    }

    @Override
    public List<Good> listByIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return goodMapper.findByIds(ids);
    }

    @Override
    public Good add(String name, Double price, String pictureUrl) {
        if (name == null || name.trim().isEmpty()
                || pictureUrl == null || pictureUrl.trim().isEmpty()) {
            throw new BusinessException("参数不完整");
        }
        if (price == null || price <= 0) {
            throw new BusinessException("单价必须大于 0");
        }

        Good good = new Good();
        good.setName(name.trim());
        good.setPrice(price);
        good.setPictureUrl(pictureUrl.trim());
        good.setReleaseTime(LocalDateTime.now());
        goodMapper.insert(good);
        return good;
    }
}
