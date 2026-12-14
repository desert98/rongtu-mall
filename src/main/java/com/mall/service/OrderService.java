package com.mall.service;

import com.mall.vo.OrderVO;
import jakarta.servlet.http.HttpSession;

import java.util.List;

public interface OrderService {

    /**
     * 用当前会话用户的购物车提交一个订单；成功后清空购物车。返回订单 id。
     */
    Integer add(HttpSession session);

    /**
     * 当前会话用户的订单，按下单时间降序。
     */
    List<OrderVO> listByUser(HttpSession session);

    /**
     * 全部用户的订单：未发货在前、同组按下单时间降序，带 userName。
     */
    List<OrderVO> listAll();

    /**
     * 发货；订单不存在抛 BusinessException；已发货时幂等成功。
     */
    void deliver(Integer orderId);
}
