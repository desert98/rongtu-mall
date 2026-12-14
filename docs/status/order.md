# 状态 · 订单 + 后台订单（feat/order）

- owner：desert98
- 状态：PARTIAL
- 最近验证：2026-12-14
- 数据库要求：MySQL 8.0（固定；不使用 MariaDB）

环境：JDK 25 ✓ / Maven 3.10.2 ✓ / MySQL 8.0.46 ✓（本机 Docker 容器，`127.0.0.1:3307`，用 `DB_URL` 覆盖；3306 为系统 MariaDB 11.8） / Python 3.14.10 ✓ / Maven Central 200 ✓

## 已完成

- `OrderServiceImpl`：购物车空校验、`BigDecimal` 汇总金额、订单与明细同一事务写入、用户地址快照、成功后清空购物车；用户订单与后台订单组装 `items`，后台订单附加 `userName`；发货含订单不存在校验与幂等。
- `OrderMapper.xml`：`insert`（回填主键）、`insertItem`、`findByUserId`、`findAll`、`findById`、`updateStatus`、`findItems`；后台排序 `status ASC, order_time DESC`，明细含现价、商品名、图片与 `line_total`。
- `OrderController`：`/order/add`、`/order/list` 与 `/admin/order/list` 共用方法、`/admin/order/deliver`；管理员由 Session 判定，忽略查询参数 `userId`。
- `order.html` / `order.js`：订单卡片、状态徽标、金额/时间格式化、空状态。
- `admin/order.html` / `admin-order.js`：后台订单表格、商品明细、状态与发货按钮，成功后原地更新状态和操作列。

## 阻塞 / 依赖

- 业务集成验收等待 user、good、cart 合并到 main。当前 main 上 `/user/query`、`/good/list` 仍返回 501，没有真实登录与加购流程，`order-flow` 暂不可跑。
- 依赖合并后需重新 `git merge origin/main`，在 main 上补跑 `scripts/check.py order-flow` 与最终 `scripts/check.py full`；在此之前保持 PARTIAL。
- 数据库已固定为 MySQL 8.0。本机 3306 是系统 MariaDB 11.8，MySQL 8.0.46 用 Docker 容器跑在 `127.0.0.1:3307`，验收通过 `DB_URL` 覆盖指向该实例；构建、`order-independent`、`pages` 已在 MySQL 8.0 上重跑。此前的服务层/接口夹具结果来自临时 MariaDB 11.8，仍需在依赖合入后用 `order-flow` 在 MySQL 8.0 上覆盖，或另行重跑夹具。

## 验证记录

- 2026-12-14 | `MAVEN_USER_HOME=../.m2 ./mvnw -q -DskipTests package` | PASS（exit 0）
- 2026-12-14 | `python3 scripts/check.py order-independent` | PASS=3 FAIL=0
- 2026-12-14 | `python3 scripts/check.py pages` | PASS=8 FAIL=0
- 2026-12-14 | `node --check` 页面脚本 | PASS
- 2026-12-14 | 临时服务层夹具（真实 `OrderServiceImpl`，模拟 CartService/UserMapper） | PASS：金额、清车、订单组装、userName、发货/幂等、空购物车
- 2026-12-14 | 临时 MariaDB 11.8 + 临时 Spring Boot 夹具（真实 OrderMapper/XML 与 HTTP 入口，模拟 Session/CartService/UserMapper） | PASS（历史验证，需在 MySQL 8.0 上重跑）：下单、清车、列表金额/商品/地址、管理员 403、后台 userName、发货/重复发货/订单不存在、排序与状态落库
- 2026-12-14 | 切换 MySQL Connector/J 后 `./mvnw -q -DskipTests package` | PASS（`mysql-connector-j-9.7.0.jar` 已打入产物；未连接 MySQL 实例）
- 2026-12-14 | headless Chrome 渲染 `/order.html`、`/admin/order.html` | 1440 与 390 宽度渲染正常；真实 `/user/query` 横栏与真实 user/cart/good 依赖未验证
- 2026-12-14 | Docker `mysql:8.0`（MySQL 8.0.46，`127.0.0.1:3307`）导入 `db/schema.sql`、`db/seed.sql` | PASS（12 个商品、admin 用户存在）
- 2026-12-14 | MySQL 8.0.46 上构建 + 启动（`DB_URL` 指向 `127.0.0.1:3307`） | PASS（exit 0，`Started MallApplication`）
- 2026-12-14 | MySQL 8.0.46 上 `python3 scripts/check.py order-independent` | PASS=3 FAIL=0
- 2026-12-14 | MySQL 8.0.46 上 `python3 scripts/check.py pages` | PASS=8 FAIL=0
