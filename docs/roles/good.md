# 角色 · 商品（feat/good）

- 认领名：`zhengyv` / `商品` / `good` / `feat/good`
- 分支：`feat/good`
- 必读：`docs/contract/02_api.md` 的通用约定与接口 2、14、15；`docs/contract/01_database.md` 的 goods 表；`docs/contract/04_pages_ui.md` 的管理员上架商品列表页、上架商品页；`docs/contract/03_session_auth.md` 的管理员权限部分。

## 所有权（只能改这些文件）

```
src/main/java/com/mall/controller/GoodController.java
src/main/java/com/mall/service/impl/GoodServiceImpl.java
src/main/resources/mapper/GoodMapper.xml
src/main/resources/static/admin/good.html
src/main/resources/static/admin/good_add.html
src/main/resources/static/js/admin-good.js
src/main/resources/static/js/admin-good-add.js
src/main/resources/static/images/g01.jpg … g12.jpg
docs/status/good.md
```

`GoodService`、`GoodMapper` 接口、`common/*`、页面骨架、`api.js`、`header.js` 都已冻结，不是你的。

## 任务

1. **GoodServiceImpl**
   - `listAll()`：全部商品，按 `releaseTime` 降序。
   - `get(id)`：不存在返回 null（调用方处理）。
   - `listByIds(ids)`：一次查多个商品（购物车/订单用）；空集合直接返回空 List。
   - `add(name, price, pictureUrl)`：三个参数不能为空，`price` 必须 > 0，否则抛 `BusinessException`；`releaseTime = now`；插入后返回带 id 的商品。
2. **GoodMapper.xml**：`findAll`（按 `release_time DESC`）、`findById`、`findByIds`（`<foreach>` 拼 IN）、`insert`（回填 id）。`picture_url → pictureUrl`、`release_time → releaseTime` 要正确映射。
3. **GoodController**（方法名固定）
   - `list`：同时映射 `/good/list` 与 `/admin/good/list`，返回全部商品（降序）。
   - `add`：映射 `/admin/good/add`，返回 `{id}`。
4. **页面**
   - `admin/good.html` + `admin-good.js`：管理员横栏（`header.js` 注入）、商品表格（名称、单价、图片、上架时间，后端已按上架时间降序）、`上架新商品` 按钮 → `/admin/good_add.html`。
   - `admin/good_add.html` + `admin-good-add.js`：管理员横栏、输入商品名称/单价/图片URL、`上架` 与 `重置` 按钮；成功回 `/admin/good.html`。
   - 按 `04_pages_ui.md` 的骨架和布局，用 `api.js`。
5. **图片素材**：仓库里已有 `g01.jpg`…`g12.jpg` 占位图。把它们换成真实商品照片（可用手机拍），**文件名不变**、覆盖同一路径；`seed.sql` 中的 URL 不需要改。图片统一为方图（页面会裁切），单张尽量小于 500 KB。
6. 更新 `docs/status/good.md`（状态、验证记录、阻塞）。

## 依赖

- 页面横栏与管理员守卫由 `header.js` 负责；登录/权限接口由 user 模块实现。
- 其他模块通过 `GoodService.get/listByIds` 读商品，你改实现时保持这些语义（特别是 `listByIds` 返回顺序不限但必须带 id）。

## 独立验收（不依赖其他模块）

```bash
./mvnw -q -DskipTests package

# 启动后
curl -s http://127.0.0.1:8080/good/list
# 期望 code=0，含 12 个商品，releaseTime 降序

# 未登录访问后台接口被拦截器挡住（不依赖 user 实现）
curl -s http://127.0.0.1:8080/admin/good/list
# 期望 code=401

# 图片静态资源可访问
curl -s -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8080/images/g01.jpg
# 期望 200
```

## 集成验收（依赖 user 登录；后台页面横栏还依赖 user.query→cart）

- 用 `admin/123456` 登录后：`/admin/good/list` 正常；`/admin/good/add` 成功返回 `id`；新商品出现在 `/admin/good/list` 与 `/good/list`。
- 普通用户登录后调 `/admin/good/list` → 403。
- 浏览器（管理员）：`/admin/good.html` 表格按上架时间降序；点“上架新商品”进 `/admin/good_add.html`；填表上架成功回列表。
- 后台页面横栏显示“优选商城后台”、登录名、列表链接、退出（依赖 user.query，第 4 步后补验）。
- 新商品出现在 `/index.html` 宫格（依赖 cart 的前端实现）。

## 完成

独立验收通过即可先开 PR；集成验收里依赖 user/cart 的部分等对应模块合入并完成 user.query 后补跑。两栏全过后把 `docs/status/good.md` 改为 `DONE`，依赖未闭合时用 `PARTIAL`。
