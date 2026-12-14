# 角色 · 订单 + 后台订单（feat/order）

- 认领名：`desert98` / `订单` / `order` / `feat/order`
- 分支：`feat/order`
- 必读：`docs/contract/01_database.md` 的 orders / orders_goods；`docs/contract/02_api.md` 的通用约定与接口 10、11、12、13；`docs/contract/03_session_auth.md`；`docs/contract/04_pages_ui.md` 的订单列表页、管理员订单列表页。
- 附加身份：`desert98` 的 Agent 同时是 `main` 维护者，合并、CR、共享文件按 `docs/roles/maintainer.md` 执行（当前文档不重复）。

## 所有权（只能改这些文件）

```
src/main/java/com/mall/controller/OrderController.java
src/main/java/com/mall/service/impl/OrderServiceImpl.java
src/main/resources/mapper/OrderMapper.xml
src/main/resources/static/order.html
src/main/resources/static/admin/order.html
src/main/resources/static/js/order.js
src/main/resources/static/js/admin-order.js
docs/status/order.md
```

`OrderService`、`OrderMapper` 接口、`common/*`、`api.js`、`header.js`、页面骨架都已冻结，不是你的。

## 任务

1. **OrderServiceImpl**
   - `add(session)`：当前用户 + `CartService.summary(session)`；购物车为空抛 `BusinessException("购物车为空")`；`@Transactional` 内写 `orders`（now、BigDecimal 汇总后转 double、status=false、用户地址快照）与 `orders_goods`（逐项 quantity）；成功后 `CartService.clear(session)`；返回订单 id。
   - `listByUser(session)`：当前用户订单，按下单时间降序；每个订单组装 `items`。
   - `listAll()`：全部订单，未发货在前、同组按下单时间降序；每个订单带 `userName`（通过 `UserMapper.findById`）。
   - `deliver(orderId)`：订单不存在抛 `BusinessException("订单不存在")`；已发货时直接成功；否则 `status=true`。
   - 组装 `OrderVO`：用 `OrderMapper.findItems` 取 `OrderItemVO`（商品名、单价、图片现查 goods）。
2. **OrderMapper.xml**：`insert`（回填订单 id）、`insertItem`、`findByUserId`、`findAll`（`ORDER BY status ASC, order_time DESC`）、`findById`、`updateStatus`、`findItems`（`orders_goods join goods`，返回 `OrderItemVO`，含 `line_total = price * purchase_quantity`）。
3. **OrderController**（方法名固定）
   - `add`：映射 `/order/add`，返回 `{orderId}`。
   - `list`：同时映射 `/order/list` 与 `/admin/order/list`，参数 `userId` 可选但忽略；按 Session 判定：管理员走 `listAll()`，普通用户走 `listByUser(session)`。
   - `deliver`：映射 `/admin/order/deliver`，参数 `orderId`。
4. **页面**
   - `order.html` + `order.js`：用户横栏、订单列表（订单编号、商品名、单价、购买数量、订单总额、下单时间、地址、状态文字）。
   - `admin/order.html` + `admin-order.js`：管理员横栏、所有用户订单表格（购买人登录名、商品名、单价、数量、总额、时间、地址、状态、操作）；未发货显示 `发货` 按钮，已发货显示文字 `已发货`；点击发货调 `/admin/order/deliver`，成功后把按钮换成文字。
   - 按 `04_pages_ui.md` 的骨架与布局，用 `api.js`。
5. 更新 `docs/status/order.md`（状态、验证记录、阻塞）。

## 依赖

- `CartService.summary/clear`（cart 模块）、`UserMapper.findById`（user 模块的 Mapper 实现，接口已冻结）。不要改它们的 XML/实现。
- 管理员身份由 `/user/login` 与 Session 提供；你的 controller 不重复做权限判断。

## 独立验收（不依赖其他模块）

```bash
./mvnw -q -DskipTests package
curl -s -X POST http://127.0.0.1:8080/order/add
# 未登录期望 401
curl -s http://127.0.0.1:8080/order/list
# 未登录期望 401
curl -s -X POST -d 'orderId=1' http://127.0.0.1:8080/admin/order/deliver
# 未登录期望 401
```

order 的全部业务验收都要 user 登录、cart 购物车、good 商品数据，没有能单独完成的部分。

## 集成验收（依赖 user、good、cart 全部合入；按 protocol 第 5 步）

```bash
# 四个模块都在 main 后
curl -s -c /tmp/u.jar -X POST -d 'name=alice&password=pw' http://127.0.0.1:8080/user/login
curl -s -c /tmp/a.jar -X POST -d 'name=admin&password=123456' http://127.0.0.1:8080/user/login
curl -s -b /tmp/a.jar http://127.0.0.1:8080/admin/order/list
# 期望 code=0，数组，未发货在前
```

- 购物车非空 → `/order/add` 成功返回 `orderId`；`/cart/list` 变空。
- `/order/list` 只返回自己的订单，含 items；下单用户地址与总额正确。
- 管理员 `/admin/order/list` 含所有订单、带 `userName`；`/admin/order/deliver` 后状态变 true；重复调用仍成功。
- 普通用户调 `/admin/order/list` 返回 403；未登录调 `/order/list` 返回 401。
- 页面：`/order.html`、`/admin/order.html` 布局、按钮、状态文字、排序正确；横栏依赖 user.query。
- 最终门：四个模块都在 main 后跑 `bash scripts/check.sh` 全绿。

## 完成

业务验收依赖 user/good/cart 全部合入（第 5 步），在此之前 `docs/status/order.md` 只能是 `TODO` / `PARTIAL`，不能标 `DONE`。集成验收通过且 `scripts/check.sh` 全绿后，再把状态改为 `DONE` 并附验证记录。
