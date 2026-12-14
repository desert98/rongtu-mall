# 角色 · 购物车 + 首页（feat/cart）

- 认领名：`chen-codes629` / `购物车` / `cart` / `feat/cart`
- 分支：`feat/cart`
- 必读：`docs/contract/02_api.md` 的通用约定与接口 1、7、8、10（下单按钮流程）；`docs/contract/03_session_auth.md` 的 Session/CART 部分；`docs/contract/04_pages_ui.md` 的首页、购物车页、公共前端；`docs/contract/01_database.md` 的 goods 表。

## 所有权（只能改这些文件）

```
src/main/java/com/mall/controller/CartController.java
src/main/java/com/mall/service/impl/CartServiceImpl.java
src/main/resources/static/index.html
src/main/resources/static/cart.html
src/main/resources/static/js/index.js
src/main/resources/static/js/cart.js
docs/status/cart.md
```

`CartService` 接口、`common/*`、`api.js`、`header.js`、`common.css`、页面骨架都已冻结，不是你的。购物车没有独立 Mapper；商品数据通过 `GoodService.get/listByIds` 获取。

## 任务

1. **CartServiceImpl**（购物车存 Session，键 `CART`，类型 `LinkedHashMap<Integer,Integer>`，见契约 03）
   - `add(session, goodId, quantity)`：校验商品存在与数量 ≥1（失败抛 `BusinessException`）；同商品数量累加；返回 `CartSummary`。
   - `summary(session)`：按 Session 里的商品 id 批量查 `GoodService.listByIds`，组装 `CartItem`（现价、lineTotal）；计算 `totalPrice`、`cartCount = Σquantity`；按购物车插入顺序返回。
   - `clear(session)`：清空购物车。
2. **CartController**（方法名固定）
   - `add`：映射 `/cart/add`，参数 `goodId, name, quantity`（`name` 接收但忽略），返回 `{cartCount}`。
   - `list`：映射 `/cart/list`，返回 `CartSummary`。
   - 参数缺失/被拦截器 401 的处理由全局机制负责，不要自己写权限判断。
3. **页面**
   - `index.html` + `index.js`：用户横栏（`header.js` 注入）、商品宫格（图片、名称、单价、`加入购物车` 按钮）；加载时调 `/good/list`；点击调 `/cart/add`（`goodId`、`name`、`quantity=1`），成功后调 `refreshHeader()` 更新角标。
   - `cart.html` + `cart.js`：用户横栏、表格（名称/图片/单价/购买数量/商品总价）、订单总价、收货地址（`/user/getAddress`）、`提交订单` 按钮（`/order/add`，成功后 `/order.html`）。
   - 按 `04_pages_ui.md` 的骨架与布局，用 `api.js`；登录守卫由 `header.js` 处理。
4. 更新 `docs/status/cart.md`（状态、验证记录、阻塞）。

## 依赖

- 依赖 `GoodService`（good 模块实现）与 `/user/getAddress`、`/user/query`（user 模块实现）。接口/契约已冻结，直接按接口写，不用等。
- 下单后清空购物车由 order 模块调用你的 `clear` 完成；你只需保证 `clear` 正确。

## 独立验收（不依赖其他模块）

```bash
./mvnw -q -DskipTests package
curl -s -X POST -d 'goodId=1&name=x&quantity=1' http://127.0.0.1:8080/cart/add
# 未登录期望 401
curl -s http://127.0.0.1:8080/cart/list
# 未登录期望 401
```

已登录的购物车链路要 user 登录和 good 的商品数据，没有能单独完成的业务验收。

## 集成验收（依赖 user 登录/getAddress、good；页面横栏依赖 user.query）

```bash
# user 与 good 已合入 main 后，在自己的分支 merge main 再测
curl -s -c /tmp/u.jar -X POST -d 'name=alice&password=pw&address=郑州' http://127.0.0.1:8080/user/register
curl -s -c /tmp/u.jar -X POST -d 'name=alice&password=pw' http://127.0.0.1:8080/user/login
curl -s -b /tmp/u.jar -X POST -d 'goodId=1&name=x&quantity=2' http://127.0.0.1:8080/cart/add
# 期望 code=0, data.cartCount=2
curl -s -b /tmp/u.jar -X POST -d 'goodId=1&name=x&quantity=1' http://127.0.0.1:8080/cart/add
# 期望 cartCount=3
curl -s -b /tmp/u.jar http://127.0.0.1:8080/cart/list
# 期望 items 一项，quantity=3，totalPrice=price*3
```

- 浏览器：登录后 `/index.html` 宫格、加购后角标增加；`/cart.html` 展示表格、总价、地址、`提交订单` 按钮。
- 页面横栏与登录态显示依赖 user 的 `/user/query`（第 4 步），在此之前页面级验收标待验。
- `提交订单` 成功跳 `/order.html` 依赖 order 模块（第 5 步）；按钮和请求参数可先验，成功跳转等 order 合入后补跑。

## 完成

独立验收通过即可先开 PR（构建 + 401 类）；真正的业务验收等 user、good 合入后补跑；`提交订单` 成功跳转等 order 合入后补跑。两栏全过后把 `docs/status/cart.md` 改为 `DONE`；依赖未闭合时用 `PARTIAL`。
