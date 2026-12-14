# 契约 · 数据库

真源：`db/schema.sql`（建表）、`db/seed.sql`（演示数据）。两者由 main 维护者独占，需要改走 CR。创建库与本地账号的初始化脚本是 `db/create_database.sql`（不属于 4 张表的定义，但也由维护者独占）。

## 约定

- 数据库固定 **MySQL 8.0**（驱动 `com.mysql.cj.jdbc.Driver`，默认连接串 `jdbc:mysql://127.0.0.1:3306/mall`）；不要换成 MariaDB。
- 库名 `mall`，字符集 utf8mb4。
- 只有 4 张表；不加表、不加列、不改列名、不改类型、不改主键/外键；不手工加索引。
- 类型按任务书：整型→`INT`，字符串→`VARCHAR`，浮点型→`DOUBLE`，日期时间→`DATETIME`，布尔→`BOOLEAN`，自增主键→`AUTO_INCREMENT`。
- 字符串长度是实现选择：`users.name` 64、`users.password` 64、`users.address` 255、`goods.name` 128、`goods.picture_url` 255、`orders.address` 255。
- `users.name` 数据库层不加唯一约束（任务书未要求，也不许加索引）；登录名唯一性由注册时 service 查重保证。
- 密码明文存入 `users.password`；课设范围，不引入加密。
- 金额用 `DOUBLE` 存；Java 计算用 `BigDecimal`，落库前转 `double`。
- 时间用 `LocalDateTime`，落库 `DATETIME`。
- 布尔用 `Boolean`（库里的 `BOOLEAN`）。

## 表结构

### users（用户表）

| 列 | SQL | 约束 | 含义 |
|---|---|---|---|
| `id` | INT | PK, AUTO_INCREMENT | 用户 id |
| `name` | VARCHAR(64) | NOT NULL | 登录名 |
| `password` | VARCHAR(64) | NOT NULL | 密码（明文） |
| `address` | VARCHAR(255) | NOT NULL | 收货地址 |
| `Is_admin` | BOOLEAN | NOT NULL | 是否管理员 |

注意：列名就是带大写 I 的 `Is_admin`，SQL 里写成 `` `Is_admin` ``；Java 属性是 `isAdmin`。

### goods（商品表）

| 列 | SQL | 约束 | 含义 |
|---|---|---|---|
| `id` | INT | PK, AUTO_INCREMENT | 商品 id |
| `name` | VARCHAR(128) | NOT NULL | 商品名称 |
| `price` | DOUBLE | NOT NULL | 单价 |
| `picture_url` | VARCHAR(255) | NOT NULL | 商品图片 URL |
| `release_time` | DATETIME | NOT NULL | 上架时间 |

### orders（订单表）

| 列 | SQL | 约束 | 含义 |
|---|---|---|---|
| `id` | INT | PK, AUTO_INCREMENT | 订单 id |
| `user_id` | INT | NOT NULL, FK→`users.id` | 下单用户 id |
| `order_time` | DATETIME | NOT NULL | 下单时间 |
| `total_amount` | DOUBLE | NOT NULL | 订单总金额（冗余，下单时算好） |
| `status` | BOOLEAN | NOT NULL | false 未发货，true 已发货 |
| `address` | VARCHAR(255) | NOT NULL | 收货地址（冗余，下单时快照） |

### orders_goods（订单商品表）

| 列 | SQL | 约束 | 含义 |
|---|---|---|---|
| `order_id` | INT | 联合主键, FK→`orders.id` | 订单 id |
| `good_id` | INT | 联合主键, FK→`goods.id` | 商品 id |
| `purchase_quantity` | INT | NOT NULL | 购买数量 |

注意：列名是 `good_id`（不是 `goods_id`），与 `goods` 表名不一致也必须照抄。

## 实体与视图对象（已冻结，位于 `src/main/java/com/mall/`）

| 类 | 字段 |
|---|---|
| `entity.User` | `id, name, password, address, isAdmin` |
| `entity.Good` | `id, name, price, pictureUrl, releaseTime` |
| `entity.Order` | `id, userId, orderTime, totalAmount, status, address` |
| `entity.OrderGood` | `orderId, goodId, purchaseQuantity` |
| `vo.CartItem` | `goodId, name, price, pictureUrl, quantity, lineTotal` |
| `vo.CartSummary` | `items, totalPrice, cartCount` |
| `vo.OrderItemVO` | `goodId, name, price, pictureUrl, quantity, lineTotal` |
| `vo.OrderVO` | `id, userId, userName, orderTime, totalAmount, status, address, items` |

## 演示数据（`db/seed.sql`）

- 管理员：`admin` / `123456`，地址非空，`Is_admin = TRUE`。
- 12 个宠物用品，id 1–12（无谷全价猫粮、全价幼犬粮、豆腐猫砂、膨润土猫砂、宠物航空箱、四季宠物窝、静音宠物饮水机、瓦楞纸猫抓板、耐咬磨牙玩具、宠物针梳、反光牵引绳套装、冻干鸡胸肉零食），图片路径 `/images/g01.jpg` … `/images/g12.jpg`，`release_time` 按 id 递增。
- 图片文件由 `feat/good` 负责放入 `src/main/resources/static/images/`，文件名必须与 seed 的 URL 一致（当前是占位图）；图片内容必须是宠物用品，不要用电子产品、文具或家居百货图。
- 普通用户不预置，由注册流程产生。
