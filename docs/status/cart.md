# 状态 · 购物车 + 首页（feat/cart）

环境（main 集成）：JDK 25.0.5.1 ✓ / Maven 3.10.2 ✓ / MySQL 8.0.46 ✓ / Python 3.14.10 ✓ / Maven Central 200 ✓

- owner：chen-codes629
- 状态：DONE（独立验收 + main 集成验收全过）
- 最近验证：2026-12-14 `scripts/check.py full`（MySQL 8.0.46）PASS=59 FAIL=0

## 已完成

- `CartServiceImpl`：`add`（商品不存在 / 数量小于 1 抛 `BusinessException`，同商品累加）、`summary`（批量查 `GoodService.listByIds` 取现价，按购物车插入顺序返回，算 `lineTotal`、`totalPrice`、`cartCount`）、`clear`。
- `CartController`：`/cart/add` 返回 `{cartCount}`（`name` 接收但忽略）、`/cart/list` 返回 `CartSummary`。
- `index.html` + `index.js`：商品宫格（图片、名称、单价、加入购物车），加载 `/good/list`，加购调 `/cart/add`（`quantity=1`）后调 `refreshHeader()`。
- `cart.html` + `cart.js`：购物车表格、订单总价、收货地址、提交订单（`/order/add` 成功跳 `/order.html`）。

## 阻塞 / 依赖

- 无（user/good/order 均已合入 main，`cart-flow` 与全量集成验收通过）。

## 验证记录

- 2026-12-14 | `mvnw.cmd -q -DskipTests package` | 构建通过
- 2026-12-14 | `py -3 scripts/check.py cart-independent` | PASS=2 FAIL=0（未登录 `/cart/add`、`/cart/list` → 401）
- 2026-12-14 | `py -3 scripts/check.py pages` | PASS=8 FAIL=0
- 2026-12-14 | 仓库外临时测试程序跑 `CartServiceImpl` | PASS=17 FAIL=0（校验失败不改动购物车、同商品累加、取现价、插入顺序、clear）
- 2026-12-14 | 本地 mock 接口 + 浏览器自测两个页面 | 1440 / 768 / 390 无页面级横向溢出；加购后角标 3→4；提交订单跳 `/order.html`
- 2026-12-14 | **main 集成（MySQL 8.0.46）** `scripts/check.py full` | **PASS=59 FAIL=0**（含 cart-independent、cart-flow；全项目） |
