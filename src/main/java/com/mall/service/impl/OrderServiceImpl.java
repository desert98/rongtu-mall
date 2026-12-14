package com.mall.service.impl;

import com.mall.mapper.OrderMapper;
import com.mall.mapper.UserMapper;
import com.mall.service.CartService;
import com.mall.service.OrderService;
import com.mall.vo.OrderVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 骨架占位：由 desert98 实现，见 docs/roles/order.md。
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final UserMapper userMapper;

    public OrderServiceImpl(OrderMapper orderMapper, CartService cartService, UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.cartService = cartService;
        this.userMapper = userMapper;
    }

    @Override
    public Integer add(HttpSession session) {
        throw new UnsupportedOperationException("TODO(desert98): OrderServiceImpl.add");
    }

    @Override
    public List<OrderVO> listByUser(HttpSession session) {
        throw new UnsupportedOperationException("TODO(desert98): OrderServiceImpl.listByUser");
    }

    @Override
    public List<OrderVO> listAll() {
        throw new UnsupportedOperationException("TODO(desert98): OrderServiceImpl.listAll");
    }

    @Override
    public void deliver(Integer orderId) {
        throw new UnsupportedOperationException("TODO(desert98): OrderServiceImpl.deliver");
    }
}
