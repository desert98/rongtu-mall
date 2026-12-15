package com.mall.service.impl;

import com.mall.common.BusinessException;
import com.mall.common.SessionUtil;
import com.mall.entity.Order;
import com.mall.entity.OrderGood;
import com.mall.entity.User;
import com.mall.mapper.OrderMapper;
import com.mall.mapper.UserMapper;
import com.mall.service.CartService;
import com.mall.service.OrderService;
import com.mall.vo.CartItem;
import com.mall.vo.CartSummary;
import com.mall.vo.OrderItemVO;
import com.mall.vo.OrderVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单业务实现：下单、用户订单列表、后台订单列表与发货。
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
    @Transactional
    public Integer add(HttpSession session) {
        User user = SessionUtil.getUser(session);
        CartSummary summary = cartService.summary(session);
        if (summary == null || summary.getItems() == null || summary.getItems().isEmpty()) {
            throw new BusinessException("购物车为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : summary.getItems()) {
            totalAmount = totalAmount.add(
                    BigDecimal.valueOf(item.getPrice())
                            .multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        Order order = new Order();
        order.setUserId(user.getId());
        order.setOrderTime(LocalDateTime.now());
        order.setTotalAmount(totalAmount.doubleValue());
        order.setStatus(false);
        order.setAddress(user.getAddress());
        orderMapper.insert(order);

        for (CartItem item : summary.getItems()) {
            OrderGood orderGood = new OrderGood();
            orderGood.setOrderId(order.getId());
            orderGood.setGoodId(item.getGoodId());
            orderGood.setPurchaseQuantity(item.getQuantity());
            orderMapper.insertItem(orderGood);
        }

        cartService.clear(session);
        return order.getId();
    }

    @Override
    public List<OrderVO> listByUser(HttpSession session) {
        User user = SessionUtil.getUser(session);
        return toVOs(orderMapper.findByUserId(user.getId()), false);
    }

    @Override
    public List<OrderVO> listAll() {
        return toVOs(orderMapper.findAll(), true);
    }

    @Override
    @Transactional
    public void deliver(Integer orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (Boolean.TRUE.equals(order.getStatus())) {
            return;
        }
        orderMapper.updateStatus(orderId, true);
    }

    private List<OrderVO> toVOs(List<Order> orders, boolean withUserName) {
        List<OrderVO> result = new ArrayList<>();
        for (Order order : orders) {
            OrderVO vo = new OrderVO();
            vo.setId(order.getId());
            vo.setUserId(order.getUserId());
            vo.setOrderTime(order.getOrderTime());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setStatus(order.getStatus());
            vo.setAddress(order.getAddress());
            if (withUserName) {
                User user = userMapper.findById(order.getUserId());
                if (user != null) {
                    vo.setUserName(user.getName());
                }
            }
            List<OrderItemVO> items = orderMapper.findItems(order.getId());
            vo.setItems(items);
            result.add(vo);
        }
        return result;
    }
}
