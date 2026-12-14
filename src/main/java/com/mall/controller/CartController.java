package com.mall.controller;

import com.mall.common.Result;
import com.mall.service.CartService;
import com.mall.vo.CartSummary;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 购物车接口，方法名与路径冻结。见 docs/roles/cart.md。
 */
@RestController
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/cart/add")
    public Result<Map<String, Object>> add(@RequestParam("goodId") Integer goodId,
                                           @RequestParam("name") String name,
                                           @RequestParam("quantity") Integer quantity,
                                           HttpSession session) {
        // name 按任务书接收，商品名称以 goods 表为准，这里不使用。
        CartSummary summary = cartService.add(session, goodId, quantity);
        return Result.ok(Map.<String, Object>of("cartCount", summary.getCartCount()));
    }

    @GetMapping("/cart/list")
    public Result<CartSummary> list(HttpSession session) {
        return Result.ok(cartService.summary(session));
    }
}
