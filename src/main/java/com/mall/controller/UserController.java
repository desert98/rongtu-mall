package com.mall.controller;

import com.mall.common.Result;
import com.mall.service.CartService;
import com.mall.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 骨架占位：由 singen78 实现，方法名与路径冻结。见 docs/roles/user.md。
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
        return Result.of(501, "TODO(singen78): UserController.query", null);
    }

    @PostMapping("/user/login")
    public Result<Map<String, Object>> login(@RequestParam("name") String name,
                                             @RequestParam("password") String password,
                                             HttpSession session) {
        return Result.of(501, "TODO(singen78): UserController.login", null);
    }

    @PostMapping("/user/register")
    public Result<Void> register(@RequestParam("name") String name,
                                 @RequestParam("password") String password,
                                 @RequestParam("address") String address) {
        return Result.of(501, "TODO(singen78): UserController.register", null);
    }

    @PostMapping({"/user/logout", "/admin/user/logout"})
    public Result<Void> logout(HttpSession session) {
        return Result.of(501, "TODO(singen78): UserController.logout", null);
    }

    @GetMapping("/user/getAddress")
    public Result<String> getAddress(HttpSession session) {
        return Result.of(501, "TODO(singen78): UserController.getAddress", null);
    }
}
