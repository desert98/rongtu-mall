# 契约 · 接口

## 通用约定

- 所有接口返回 JSON；HTTP 状态码一律 200，业务结果看 `code`。
- 统一结构：`{ "code": 0, "msg": "ok", "data": ... }`。
- `code`：`0` 成功；`1` 业务失败（`msg` 可直接显示）；`401` 未登录；`403` 非管理员；`500` 服务器错误；`501` 仅骨架占位（最终不允许出现）。
- 请求方式：`GET` 用 query string；`POST` 统一 `application/x-www-form-urlencoded`（不要发 JSON body）。参数缺失或类型错误 → `code=1`。
- 字段名 camelCase；时间为 ISO-8601 字符串，如 `2026-12-17T10:00:00`；金额为 JSON 数字。
- 登录态用 Session（Cookie `JSESSIONID`），前端 `fetch` 必须带 `credentials: 'same-origin'`（`api.js` 已处理）。
- 所有 controller 方法签名、URL、类名已冻结。下文“参数”是**实际必填/可选的请求参数名**。

## 对象形状

示例数据取自 `db/seed.sql` 的宠物用品；本商城只卖宠物用品，示例不要换成百货商品。

**Good**

```json
{"id":1,"name":"无谷全价猫粮 2.5kg","price":129.0,"pictureUrl":"/images/g01.jpg","releaseTime":"2026-12-01T09:00:00"}
```

**CartItem**

```json
{"goodId":1,"name":"无谷全价猫粮 2.5kg","price":129.0,"pictureUrl":"/images/g01.jpg","quantity":2,"lineTotal":258.0}
```

**CartSummary**：`{"items":[CartItem...],"totalPrice":258.0,"cartCount":2}`。
`cartCount` = 所有商品 `quantity` 之和（件数，不是种类数）；`totalPrice` = 所有 `lineTotal` 之和。

**OrderItemVO**：`goodId, name, price, pictureUrl, quantity, lineTotal`，`price` 取 goods 当前单价。

**OrderVO**

```json
{"id":5,"userId":2,"userName":"alice","orderTime":"2026-12-17T10:00:00","totalAmount":258.0,
 "status":false,"address":"河南省郑州市","items":[OrderItemVO...]}
```

`status`：false=未发货，true=已发货。`userName` 下单用户登录名（后台页面用）。

## 接口清单

| # | 方法 | URL | 登录 | 管理员 | Controller 方法 | 参数 | data |
|---|---|---|---|---|---|---|---|
| 1 | GET | `/user/query` | 否 | 否 | `UserController.query` | — | 见下 |
| 2 | GET | `/good/list` | 否 | 否 | `GoodController.list` | — | `Good[]` |
| 3 | POST | `/user/login` | 否 | 否 | `UserController.login` | `name`, `password` | `{name, isAdmin}` |
| 4 | POST | `/user/register` | 否 | 否 | `UserController.register` | `name`, `password`, `address` | `null` |
| 5 | POST | `/user/logout` | 是 | 否 | `UserController.logout` | — | `null` |
| 6 | POST | `/admin/user/logout` | 是 | 是 | `UserController.logout` | — | `null` |
| 7 | POST | `/cart/add` | 是 | 否 | `CartController.add` | `goodId`, `name`, `quantity` | `{cartCount}` |
| 8 | GET | `/cart/list` | 是 | 否 | `CartController.list` | — | `CartSummary` |
| 9 | GET | `/user/getAddress` | 是 | 否 | `UserController.getAddress` | — | 地址字符串 |
| 10 | POST | `/order/add` | 是 | 否 | `OrderController.add` | — | `{orderId}` |
| 11 | GET | `/order/list` | 是 | 否 | `OrderController.list` | `userId`（可选，服务端忽略） | `OrderVO[]` |
| 12 | GET | `/admin/order/list` | 是 | 是 | `OrderController.list` | `userId`（可选，服务端忽略） | `OrderVO[]` |
| 13 | POST | `/admin/order/deliver` | 是 | 是 | `OrderController.deliver` | `orderId` | `null` |
| 14 | POST | `/admin/good/add` | 是 | 是 | `GoodController.add` | `name`, `price`, `pictureUrl` | `{id}` |
| 15 | GET | `/admin/good/list` | 是 | 是 | `GoodController.list` | — | `Good[]` |

说明：

- 第 2 与第 15 条映射到同一个 `GoodController.list`，返回全部商品，按 `releaseTime` 降序。
- 第 11 与第 12 条映射到同一个 `OrderController.list`：当前用户是管理员时返回全部订单（第 12 条场景），否则只返回自己的订单（第 11 条场景）。请求里的 `userId` 一律忽略，**以 Session 为准**。
- 第 5 与第 6 条映射到同一个 `UserController.logout`。
- “登录”指必须已登录；不满足返回 `code=401`。“管理员”指必须已登录且 `isAdmin=true`；已登录但非管理员返回 `code=403`。由 `LoginInterceptor` 统一处理，service/controller 内不重复判断。

## 各接口行为

**1. GET /user/query**

- 未登录：`data = {"login":false,"name":null,"isAdmin":false,"cartCount":0,"cart":[]}`。
- 已登录：`data = {"login":true,"name":"alice","isAdmin":false,"cartCount":3,"cart":[CartItem...]}`，`cart` 为该用户购物车当前商品（现价）。
- 供公共横栏调用；返回的 `cart` 结构同 CartItem。**永远不返回 password。**

**2. GET /good/list**：全部商品，按 `releaseTime` 降序。

**3. POST /user/login**：按 `name` 查用户并比对 `password`（明文）。成功写 Session（`LOGIN_USER`），`data = {"name":..., "isAdmin":...}`；失败 `code=1`，`msg="用户名或密码错误"`，不写 Session。

**4. POST /user/register**：`name` 已存在 → `code=1`，`msg="用户名已被注册"`；成功插入普通用户（`isAdmin=false`），不自动登录。三个参数任一为空 → `code=1`。`address` 存原样。

**5. / 6. POST .../logout**：`session.invalidate()`（购物车随之清空）。成功后前端回 `/index.html`。

**7. POST /cart/add**：要求登录。`goodId` 必须存在（否则 `code=1`，`msg="商品不存在"`）；`quantity` 为 ≥1 的整数（否则 `code=1`，`msg="购买数量必须大于 0"`）。同一商品重复加入时数量累加。`name` 参数按任务书要求接收，但服务端以 `goods` 表为准，忽略传来的名称。`data = {"cartCount": 累加后的总件数}`。

**8. GET /cart/list**：返回 `CartSummary`。商品信息（名称、单价、图片）实时从 `goods` 读取；`cartCount = Σquantity`。

**9. GET /user/getAddress**：返回 Session 用户的 `address` 字符串。

**10. POST /order/add**：购物车为空 → `code=1`，`msg="购物车为空"`。在一个事务里：插入 `orders`（`order_time=now`、`total_amount=Σ(price×quantity)`、`status=false`、`address=当前用户地址`），并对每个购物车项插入 `orders_goods`。成功后清空购物车，`data = {"orderId": 新订单 id}`。金额用 `BigDecimal` 计算，写入时转 `double`。

**11. GET /order/list**：返回当前登录用户的订单，按下单时间降序；每个订单带 `items`。商品名、单价从 `goods` 表现查。

**12. GET /admin/order/list**：返回所有用户的订单：未发货（`status=false`）在前、已发货在后，同组内按下单时间降序；必须带 `userName`。

**13. POST /admin/order/deliver**：把 `orders.status` 置为 true。订单不存在 → `code=1`，`msg="订单不存在"`；已发货再调用也返回成功（幂等）。`data=null`。

**14. POST /admin/good/add**：三个参数任一为空 → `code=1`，`msg="参数不完整"`；`price` ≤ 0 → `code=1`，`msg="单价必须大于 0"`。`release_time=now`，`is_admin` 无关。`data={"id": 新商品 id}`。

**15. GET /admin/good/list**：全部商品，按上架时间降序（同第 2 条）。

## 前端跳转约定

| 事件 | 跳转 |
|---|---|
| 登录成功 | `isAdmin=true` → `/admin/order.html`；否则 `/index.html` |
| 登录/注册失败 | 留在当前页，显示 `msg` |
| 注册成功 | `/login.html` |
| 退出成功（用户 / 管理员） | `/index.html` |
| `/cart/add` 返回 401 | `/login.html`（`api.js` 自动） |
| 下单成功 | `/order.html` |
| 后台发货成功 | 页面上按钮变为“已发货”文字 |
| 上架商品成功 | `/admin/good.html` |
| `/cart.html`、`/order.html` 未登录 | `/login.html`（`header.js` 守卫） |
| `/admin/*.html` 未登录 / 非管理员 | `/login.html` / `/index.html`（`header.js` 守卫） |

## 分层约束

- controller 只做参数接收、调用 service、包装 `Result`、决定 HTTP 响应；不写业务规则。
- service 写业务与事务（`@Transactional` 加在下单等需要事务的方法上）；不写 SQL。
- mapper 只写 SQL；跨表查询（订单带商品、商品按 id 批量查）写在 mapper XML 里。

## 错误码约定补充

- 业务失败统一用 `Result.fail(msg)`（`code=1`）或抛 `BusinessException`，由 `GlobalExceptionHandler` 转成 `Result`。
- 未捕获异常由 `GlobalExceptionHandler` 返回 `code=500`、`msg="服务器内部错误"`，日志留堆栈。
