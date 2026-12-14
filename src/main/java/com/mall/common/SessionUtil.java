package com.mall.common;

import com.mall.entity.User;
import jakarta.servlet.http.HttpSession;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 读 Session 中的登录用户与购物车。冻结。
 */
public final class SessionUtil {

    private SessionUtil() {
    }

    public static User getUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute(SessionKeys.LOGIN_USER);
    }

    /**
     * 返回当前会话的购物车；没有就新建一个并放进 Session。
     * 直接修改返回的 Map 即可（同一个对象引用）。
     */
    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> getCart(HttpSession session) {
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute(SessionKeys.CART);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(SessionKeys.CART, cart);
        }
        return cart;
    }
}
