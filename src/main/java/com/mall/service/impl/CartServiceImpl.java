package com.mall.service.impl;

import com.mall.service.CartService;
import com.mall.service.GoodService;
import com.mall.vo.CartSummary;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/**
 * 骨架占位：由 chen-codes629 实现，见 docs/roles/cart.md。
 */
@Service
public class CartServiceImpl implements CartService {

    private final GoodService goodService;

    public CartServiceImpl(GoodService goodService) {
        this.goodService = goodService;
    }

    @Override
    public CartSummary add(HttpSession session, Integer goodId, Integer quantity) {
        throw new UnsupportedOperationException("TODO(chen-codes629): CartServiceImpl.add");
    }

    @Override
    public CartSummary summary(HttpSession session) {
        throw new UnsupportedOperationException("TODO(chen-codes629): CartServiceImpl.summary");
    }

    @Override
    public void clear(HttpSession session) {
        throw new UnsupportedOperationException("TODO(chen-codes629): CartServiceImpl.clear");
    }
}
