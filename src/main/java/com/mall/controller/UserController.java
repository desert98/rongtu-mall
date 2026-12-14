package com.mall.controller;

import com.mall.common.Result;
import com.mall.common.SessionKeys;
import com.mall.common.SessionUtil;
import com.mall.entity.User;
import com.mall.service.CartService;
import com.mall.service.UserService;
import com.mall.vo.CartSummary;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用户模块接口。URL、方法名与参数冻结，见 docs/contract/02_api.md 第 1、3、4、5、6、9 条。
 * 登录态与 401/403 由 LoginInterceptor 统一处理，这里不重复判断。
 */
@RestController
public class UserController {

    private final UserService userService;
    private final CartService cartService;

    public UserController(UserService userService, CartService cartService) {
        this.userService = userService;
        this.cartService = cartService;
    }

    @GetMapping("/user/query")
    public Result<Map<String, Object>> query(HttpSession session) {
        User user = SessionUtil.getUser(session);
        Map<String, Object> data = new LinkedHashMap<>();
        if (user == null) {
            data.put("login", false);
            data.put("name", null);
            data.put("isAdmin", false);
            data.put("cartCount", 0);
            data.put("cart", Collections.emptyList());
            return Result.ok(data);
        }
        CartSummary summary = cartService.summary(session);
        data.put("login", true);
        data.put("name", user.getName());
        data.put("isAdmin", Boolean.TRUE.equals(user.getIsAdmin()));
        data.put("cartCount", summary.getCartCount());
        data.put("cart", summary.getItems());
        return Result.ok(data);
    }

    @PostMapping("/user/login")
    public Result<Map<String, Object>> login(@RequestParam("name") String name,
                                             @RequestParam("password") String password,
                                             HttpSession session) {
        User user = userService.authenticate(name, password);
        if (user == null) {
            return Result.fail("用户名或密码错误");
        }
        session.setAttribute(SessionKeys.LOGIN_USER, user);
        SessionUtil.getCart(session).clear();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", user.getName());
        data.put("isAdmin", Boolean.TRUE.equals(user.getIsAdmin()));
        return Result.ok(data);
    }

    @PostMapping("/user/register")
    public Result<Void> register(@RequestParam("name") String name,
                                 @RequestParam("password") String password,
                                 @RequestParam("address") String address) {
        userService.register(name, password, address);
        return Result.ok();
    }

    @PostMapping({"/user/logout", "/admin/user/logout"})
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.ok();
    }

    @GetMapping("/user/getAddress")
    public Result<String> getAddress(HttpSession session) {
        User user = SessionUtil.getUser(session);
        return Result.ok(user.getAddress());
    }
}
