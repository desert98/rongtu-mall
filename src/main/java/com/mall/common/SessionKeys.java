package com.mall.common;

/**
 * Session 键，冻结。见 docs/contract/03_session_auth.md。
 */
public final class SessionKeys {

    /** com.mall.entity.User 当前登录用户 */
    public static final String LOGIN_USER = "LOGIN_USER";

    /** LinkedHashMap<Integer, Integer> 商品 id -> 购买数量 */
    public static final String CART = "CART";

    private SessionKeys() {
    }
}
