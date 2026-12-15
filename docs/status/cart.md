# 状态 · 购物车 + 首页（feat/cart）

环境：JDK 21 ✓ / Maven 3.10.2 ✓ / MySQL 8.0 ✗（本机未安装，集成验收前补装） / Python 3.12 ✓ / Maven Central 200 ✓

- owner：chen-codes629
- 状态：PARTIAL（取值 TODO / PARTIAL / BLOCKED / DONE；DONE 需独立+集成验收全过）
- 最近验证：2026-12-14

## 已完成

- `CartServiceImpl`：`add`（商品不存在 / 数量小于 1 抛 `BusinessException`，同商品累加）、`summary`（批量查 `GoodService.listByIds` 取现价，按购物车插入顺序返回，算 `lineTotal`、`totalPrice`、`cartCount`）、`clear`。
- `CartController`：`/cart/add` 返回 `{cartCount}`（`name` 接收但忽略）、`/cart/list` 返回 `CartSummary`。
- `index.html` + `index.js`：商品宫格（图片、名称、单价、加入购物车），加载 `/good/list`，加购调 `/cart/add`（`quantity=1`）后调 `refreshHeader()`。
- `cart.html` + `cart.js`：购物车表格、订单总价、收货地址、提交订单（`/order/add` 成功跳 `/order.html`）。

## 阻塞 / 依赖

- 集成验收等待 user（登录、`/user/getAddress`、`/user/query`）与 good（`GoodService`、`/good/list`）合入 main；`提交订单` 成功跳转等 order。
- 本机未安装 MySQL 8.0：跑 `cart-flow` 前按 `docs/environment.md` 安装，并执行 `db/create_database.sql`、`db/schema.sql`、`db/seed.sql`。

## 验证记录

- 2026-12-14 | `mvnw.cmd -q -DskipTests package` | 构建通过
- 2026-12-14 | `py -3 scripts/check.py cart-independent` | PASS=2 FAIL=0（未登录 `/cart/add`、`/cart/list` → 401）
- 2026-12-14 | `py -3 scripts/check.py pages` | PASS=8 FAIL=0
- 2026-12-14 | 仓库外临时测试程序跑 `CartServiceImpl` | PASS=17 FAIL=0（校验失败不改动购物车、同商品累加、取现价、插入顺序、clear）
- 2026-12-14 | 本地 mock 接口 + 浏览器自测两个页面 | 1440 / 768 / 390 无页面级横向溢出；加购后角标 3→4；提交订单跳 `/order.html`
