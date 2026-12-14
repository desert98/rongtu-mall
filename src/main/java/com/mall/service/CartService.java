package com.mall.service;

import com.mall.vo.CartSummary;
import jakarta.servlet.http.HttpSession;

public interface CartService {

    /**
     * 加入购物车（同商品数量累加），返回加入后的购物车汇总。
     */
    CartSummary add(HttpSession session, Integer goodId, Integer quantity);

    /**
     * 当前购物车汇总：商品现价、行小计、总价、总件数。
     */
    CartSummary summary(HttpSession session);

    /**
     * 清空购物车。
     */
    void clear(HttpSession session);
}
