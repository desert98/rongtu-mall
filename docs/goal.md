# 目标与验收

## 最终目标

交付一个可运行、可演示的“绒途商城”（宠物用品商城）课程设计，满足任务书全部硬约束。**不按日程推进，按“验收项全过”算完成。**

## 硬约束（任务书，不可改）

- 表固定 4 张：`users`、`goods`、`orders`、`orders_goods`，字段与类型见 `docs/contract/01_database.md`。
- 功能固定 9 个（下方清单），URL、Controller 类名与方法名固定；**多做不加分，少做扣分**。
- Spring Boot + MyBatis；controller 层固定，service / mapper 可自定义。
- 数据库固定 MySQL 8.0（MySQL Connector/J），不使用 MariaDB；库名、账号、端口见 `docs/environment.md`。
- 前后端分离，原生 HTML + CSS + JS，AJAX/Fetch；不用 JSP、Thymeleaf、前端框架。
- 每个请求的处理链：页面 → controller → service → mapper → 数据库 → JSON → 页面刷新。

## 功能与归属

| # | 功能 | 接口 | 负责人 | 入口页面 |
|---|---|---|---|---|
| 1 | 用户注册 | `POST /user/register` | user | `register.html` |
| 2 | 浏览商品 | `GET /good/list` | good | `index.html`、`admin/good.html` |
| 3 | 加入购物车 | `POST /cart/add` | cart | `index.html` |
| 4 | 浏览购物车 | `GET /cart/list` + `GET /user/getAddress` | cart / user | `cart.html` |
| 5 | 下单 | `POST /order/add` | order | `cart.html` |
| 6 | 浏览我的订单 | `GET /order/list` | order | `order.html` |
| 7 | 管理员上架新商品 | `POST /admin/good/add` | good | `admin/good_add.html` |
| 8 | 管理员浏览所有订单 | `GET /admin/order/list` | order | `admin/order.html` |
| 9 | 管理员发货 | `POST /admin/order/deliver` | order | `admin/order.html` |

支撑接口（页面必需，同样冻结）：`GET /user/query`、`POST /user/login`、`POST /user/logout`、`POST /admin/user/logout`、`GET /admin/good/list`。全部定义见 `docs/contract/02_api.md`。

## 全局完成定义

1. 按 `docs/environment.md` 构建成功（JDK 17–25；Linux/macOS `./mvnw`，Windows `mvnw.cmd`）。
2. 在空库上执行 `db/schema.sql`、`db/seed.sql` 成功。
3. 启动后运行 `scripts/check.py full`，全部 PASS。
4. 8 个页面在浏览器中按任务书布局可用，9 个功能端到端走通；页面视觉符合 `docs/contract/05_visual.md`（公共类与变量、标题、按钮、表单、表格、订单卡片、空状态）。
5. 4 张表、15 个接口、8 个页面与契约一致；没有多做功能。
6. `docs/status/` 四个文件都标 `DONE`。

> 中间状态：按 `docs/protocol.md` 第 3 节分阶段合并时，`main` 上允许暂时存在 501 占位和未闭合的集成验收；最终完成时不允许。

## 端到端验收流程

1. 未登录打开 `/index.html`：横栏显示“登录 / 注册”，商品宫格显示图片、名称、单价、加入购物车按钮。
2. 点“注册”→ 填用户名、密码、收货地址 → 注册成功后到 `/login.html`；重复用户名注册失败并提示。
3. 用新用户登录 → 跳 `/index.html`；错误密码提示失败。
4. 点某商品“加入购物车”→ 横栏购物车角标数字增加；未登录点该按钮应跳登录页。
5. 点购物车图标 → 表格含名称、图片、单价、购买数量、商品总价和订单总价；下方显示收货地址；底部有提交订单按钮。
6. 点“提交订单”→ 跳 `/order.html`，新订单显示订单编号、商品名、单价、数量、总额、下单时间、地址、状态“未发货”；购物车清空。
7. 退出登录 → 回到 `/index.html` 且变为未登录状态；再登录购物车为空。
8. 用 `admin` / `123456` 登录 → 跳 `/admin/order.html`；能看到所有用户订单，未发货在前、同组按下单时间降序；点发货后状态变“已发货”。
9. 在后台进入“上架商品列表” → 商品按上架时间降序；点上架新商品 → 填名称、单价、图片 URL → 上架后回列表并出现新商品；前台 `/index.html` 也能看到。

## 非目标（不要做）

支付、退款、订单取消、购物车数量修改/删除、商品修改/删除、用户改资料/改密码、图片上传、密码加密、验证码、分页、搜索、分类、评分、推荐。这些任务书没要求，多做不加分。

本项目只卖宠物用品；不要把商品数据、示例或图片素材做成电子产品、文具、家居百货等非宠物商品。`db/seed.sql` 的 12 个宠物用品就是基准目录。
