package com.mall.controller;

import com.mall.common.Result;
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
 * 骨架占位：由 desert98 实现，方法名与路径冻结。见 docs/roles/order.md。
 */
@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/order/add")
    public Result<Map<String, Object>> add(HttpSession session) {
        return Result.of(501, "TODO(desert98): OrderController.add", null);
    }

    @GetMapping({"/order/list", "/admin/order/list"})
    public Result<List<OrderVO>> list(@RequestParam(value = "userId", required = false) Integer userId,
                                      HttpSession session) {
        return Result.of(501, "TODO(desert98): OrderController.list", null);
    }

    @PostMapping("/admin/order/deliver")
    public Result<Void> deliver(@RequestParam("orderId") Integer orderId) {
        return Result.of(501, "TODO(desert98): OrderController.deliver", null);
    }
}
