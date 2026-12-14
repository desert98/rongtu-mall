# 角色 · 用户（feat/user）

- 认领名：`singen78` / `用户` / `user` / `feat/user`
- 分支：`feat/user`
- 必读：`docs/contract/02_api.md` 的通用约定与接口 1、3、4、5、6、9；`docs/contract/03_session_auth.md`；`docs/contract/04_pages_ui.md` 的页面骨架、登录页、注册页；`docs/contract/01_database.md` 的 users 表与实体。

## 所有权（只能改这些文件）

```
src/main/java/com/mall/controller/UserController.java
src/main/java/com/mall/service/impl/UserServiceImpl.java
src/main/resources/mapper/UserMapper.xml
src/main/resources/static/login.html
src/main/resources/static/register.html
src/main/resources/static/js/login.js
src/main/resources/static/js/register.js
docs/status/user.md
```

`UserService`、`UserMapper` 接口、`common/*`、页面骨架、`api.js`、`header.js` 都已冻结，不是你的。

## 任务

1. **UserServiceImpl**
   - `authenticate(name, password)`：按登录名查用户，密码明文比对；查不到/不匹配返回 null（由 controller 转成 `code=1`）。
   - `register(name, password, address)`：参数为空抛 `BusinessException`；登录名已存在抛 `BusinessException("用户名已被注册")`；否则插入 `isAdmin=false` 的用户。
2. **UserMapper.xml**：实现 `findByName`、`findById`、`insert`（插入后回填自增 id）。列名 `Is_admin` 映射到 `isAdmin`。
3. **UserController**（方法名固定）
   - `query`：未登录返回 `{login:false,...}`；已登录返回 `{login:true,name,isAdmin,cartCount,cart}`，购物车数据通过 `CartService.summary(session)` 取。
   - `login`：成功写 Session `LOGIN_USER`、清除旧购物车、返回 `{name,isAdmin}`；失败返回 `code=1` 且不写 Session。**admin 走同一个登录接口**，靠 seed 里的管理员数据识别 `isAdmin`。
   - `register`：调 service，成功 `Result.ok()`。
   - `logout`：同时映射 `/user/logout` 与 `/admin/user/logout`，`session.invalidate()`。
   - `getAddress`：返回 Session 用户的 `address` 字符串。
4. **页面**：`login.html` + `login.js`、`register.html` + `register.js`，按 `04_pages_ui.md` 的布局与跳转约定。用 `api.js`，不自己写 fetch；不写横栏。
5. 更新 `docs/status/user.md`（状态、验证记录、阻塞）。

## 依赖

- `/user/query` 需要 `CartService.summary`（cart 模块实现，接口已冻结）。
- 管理员账号来自 `db/seed.sql`，你不需要造数据。
- 购物车清空/登录态规则见契约 03，不要自行改 Session 键。

## 独立验收（不依赖其他模块）

```bash
./mvnw -q -DskipTests package

# 启动后（服务在 8080，admin 来自 seed）
curl -s -X POST -d 'name=admin&password=123456' http://127.0.0.1:8080/user/login
# 期望 code=0, data.isAdmin=true

curl -s -X POST -d 'name=newuser&password=pw&address=郑州' http://127.0.0.1:8080/user/register
curl -s -X POST -d 'name=newuser&password=pw&address=郑州' http://127.0.0.1:8080/user/register
# 第二次期望 code=1, msg=用户名已被注册

curl -s -X POST -d 'name=newuser&password=wrong' http://127.0.0.1:8080/user/login
# 期望 code=1

curl -s -c /tmp/u.jar -X POST -d 'name=newuser&password=pw' http://127.0.0.1:8080/user/login
curl -s -b /tmp/u.jar http://127.0.0.1:8080/user/getAddress
# 期望 data=郑州

curl -s -b /tmp/u.jar -X POST http://127.0.0.1:8080/user/logout
curl -s -b /tmp/u.jar http://127.0.0.1:8080/user/getAddress
# 期望 401（退出后登录态失效）
```

浏览器：`/register.html` 注册 → 跳 `/login.html`；重复用户名提示；`/login.html` 错误密码提示；普通用户登录跳 `/index.html`；admin 登录跳 `/admin/order.html`；`/login.html`、`/register.html` 布局与重置按钮正常。

`/user/query` 整个接口放到集成验收：它在已登录分支要购物车数据。

## 集成验收（依赖 cart，待 cart 合入 main 后补跑）

- `GET /user/query` 未登录返回 `login=false`；登录后返回 `name`、`isAdmin`、`cart`、`cartCount`，且 `cart` 与 `cart` 模块加购后的数据一致。
- 退出登录后购物车清空（用 `/cart/list` 验证）。
- 所有登录态页面横栏（index/cart/order/admin）显示登录名、购物车角标、「我的订单」「退出」。
- 依赖未合入时不得标 `DONE`，在 `docs/status/user.md` 写“等待 cart”。

## 完成

独立验收通过即可先开 PR 合并登录/注册/退出/取地址部分；依赖未闭合时 `docs/status/user.md` 用 `PARTIAL`，不得标 `DONE`。集成验收补跑通过后，再把状态改为 `DONE` 并附验证记录。
