# 契约 · 会话与登录

## Session 键（`com.mall.common.SessionKeys`，冻结）

| 常量 | 值 | 类型 | 含义 |
|---|---|---|---|
| `LOGIN_USER` | `"LOGIN_USER"` | `com.mall.entity.User` | 当前登录用户 |
| `CART` | `"CART"` | `LinkedHashMap<Integer, Integer>` | 商品 id → 购买数量 |

- 购物车**不落库**（任务书只有 4 张表），只存 Session；服务重启后丢失，属预期。
- `SessionUtil.getUser(session)` 取当前用户（可能为 null）。
- `SessionUtil.getCart(session)` 取购物车，没有则创建一个放进 Session。
- 更改购物车数量时直接改这个 Map（同一个对象引用）；清空用 `cart.clear()`。
- `User` 放 Session 时允许带 `password` 字段，但任何 API 响应都不得返回 `password`。

## 登录态生命周期

- 登录成功：`session.setAttribute("LOGIN_USER", user)`；清空旧购物车（防止前一个用户的残留）。
- 用户退出（`/user/logout`）与管理员退出（`/admin/user/logout`）：`session.invalidate()`。任务书要求“删除退出用户的数据（加购商品等）”，会话失效即完成。
- 未登录时 `/cart/add` 必须返回 `401`，前端跳 `/login.html`；不自动登录、不自动加购。

## 权限判定

- “已登录” = Session 中存在 `LOGIN_USER`。
- “管理员” = 已登录且 `user.isAdmin == true`。
- 管理员账号来自 `db/seed.sql`：`admin` / `123456`。
- 普通用户注册产生 `isAdmin=false`；任何接口都不允许把用户设为管理员（任务书无此功能）。

## 拦截器（`com.mall.common.LoginInterceptor`，冻结）

拦截路径（需要登录）：

```
/cart/**
/order/**
/user/logout
/user/getAddress
/admin/**
```

排除静态页面：`/admin/*.html`（页面自身用 `/user/query` 判断后跳转，不在服务端拦）。

规则：

1. 无登录用户 → 返回 `{"code":401,"msg":"未登录","data":null}`，HTTP 200，中断请求。
2. 路径以 `/admin/` 开头且用户非管理员 → 返回 `{"code":403,"msg":"无权限","data":null}`，HTTP 200，中断请求。
3. 其余放行。

公开接口（不拦截）：`/user/query`、`/user/login`、`/user/register`、`/good/list` 以及全部静态资源。

## 页面侧守卫（`static/js/header.js`，冻结）

- `/cart.html`、`/order.html`：加载时调 `/user/query`；`login=false` → `location.replace('/login.html')`。
- `/admin/order.html`、`/admin/good.html`、`/admin/good_add.html`：`login=false` → `/login.html`；`isAdmin=false` → `/index.html`。
- `/index.html` 不强制登录；未登录显示“登录 / 注册”。
- 页面 JS 不重复写登录判断；调用接口遇到 `401` 时由 `api.js` 跳转。

## 管理员登录跳转

`/user/login` 成功返回 `isAdmin`，由登录页 JS 决定 `/admin/order.html` 或 `/index.html`；后端不做 302。

## 相关接口

见 `02_api.md`：`/user/query`、`/user/login`、`/user/register`、`/user/logout`、`/admin/user/logout`、`/user/getAddress`。
