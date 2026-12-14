package com.mall.service;

import com.mall.entity.Good;

import java.util.Collection;
import java.util.List;

public interface GoodService {

    /**
     * 全部商品，按上架时间降序。
     */
    List<Good> listAll();

    /**
     * 按 id 取商品；不存在返回 null。
     */
    Good get(Integer id);

    /**
     * 按 id 批量取商品；空集合返回空列表。
     */
    List<Good> listByIds(Collection<Integer> ids);

    /**
     * 上架新商品：参数不合法抛 BusinessException；releaseTime = now。
     */
    Good add(String name, Double price, String pictureUrl);
}
