# 状态 · 用户（feat/user）

环境：JDK 25.0.1 ✓ / Maven 3.10.2 ✓ / MySQL 8.0.45 ✓ / Python 3.14 ✓ / Maven Central ✓

- owner：singen78
- 状态：PARTIAL（独立验收全过；`/user/query` 已登录分支等待 cart 才能验）
- 最近验证：2026-12-14 `scripts/check.py user-independent` + 浏览器交互 6 项，全过

## 已完成

- `UserMapper.xml`：`findById` / `findByName` / `insert`，`Is_admin` 映射到 `isAdmin`，`insert` 用 `useGeneratedKeys` 回填自增 id。
- `UserServiceImpl`：`authenticate`（登录名 + 明文密码比对，失败返回 null）；`register`（三参数为空抛 `BusinessException`，登录名重复抛「用户名已被注册」，插入 `isAdmin=false`）。
- `UserController`：`query` / `login` / `register` / `logout`（含 `/admin/user/logout`）/ `getAddress`，方法名与路径未改。登录成功写 `LOGIN_USER` 并清空旧购物车；失败返回 `code=1` 且不写 Session。
- `login.html` + `login.js`、`register.html` + `register.js`：按 04_pages_ui 布局与 05_visual 视觉实现（`.auth-shell` + `.auth-brand` + `.form.auth-form`），只用 `api.js`，无横栏。
- `/user/query`：未登录分支返回 `login=false`；已登录分支调 `CartService.summary(session)` 返回 `name`/`isAdmin`/`cartCount`/`cart`，**尚未验证**（见下）。

## 阻塞 / 依赖

- 集成验收 `scripts/check.py user-query` 等待 **cart** 合入 main：`CartServiceImpl.summary` 目前仍是骨架占位，调用会抛 `UnsupportedOperationException`。cart 合入后补跑，通过才改 DONE。

## 验证记录

| 日期 | 命令或页面 | 实际结果 |
|---|---|---|
| 2026-12-14 | `mvnw.cmd -q -DskipTests package` | BUILD SUCCESS，jar 27.1 MB |
| 2026-12-14 | `py -3 scripts/check.py user-independent` | PASS=10 FAIL=0 |
| 2026-12-14 | `/login.html` 错误密码提交 | 留在本页，`.msg-error` 显示「用户名或密码错误」 |
| 2026-12-14 | `/login.html` admin/123456 提交 | 跳 `/admin/order.html` |
| 2026-12-14 | `/register.html` 新用户提交 | 跳 `/login.html` |
| 2026-12-14 | `/register.html` 重复用户名提交 | 留在本页，提示「用户名已被注册」 |
| 2026-12-14 | `/register.html` 点重置 | 三个输入与提示全部清空 |
| 2026-12-14 | `/login.html` 注册用户登录 | 跳 `/index.html` |
| 2026-12-14 | `/login.html`、`/register.html` 在 1440 / 768 / 390 宽度 | 无页面级横向溢出（`scrollWidth == clientWidth`）；标题逐字为「登录」「注册」；登录页有「立即注册」链接、注册页无；空提示不占位 |
