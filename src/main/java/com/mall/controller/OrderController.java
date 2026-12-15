package com.mall.controller;

import com.mall.common.Result;
import com.mall.common.SessionUtil;
import com.mall.entity.User;
import com.mall.service.OrderService;
import com.mall.vo.OrderVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 订单接口，URL 与方法名按 docs/contract/02_api.md 冻结。
 */
@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/order/add")
    public Result<Map<String, Object>> add(HttpSession session) {
        Integer orderId = orderService.add(session);
        return Result.ok(Map.of("orderId", orderId));
    }

    @GetMapping({"/order/list", "/admin/order/list"})
    public Result<List<OrderVO>> list(@RequestParam(value = "userId", required = false) Integer userId,
                                      HttpSession session) {
        User user = SessionUtil.getUser(session);
        List<OrderVO> orders = user != null && Boolean.TRUE.equals(user.getIsAdmin())
                ? orderService.listAll()
                : orderService.listByUser(session);
        return Result.ok(orders);
    }

    @PostMapping("/admin/order/deliver")
    public Result<Void> deliver(@RequestParam("orderId") Integer orderId) {
        orderService.deliver(orderId);
        return Result.ok();
    }
}
