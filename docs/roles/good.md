# 角色 · 商品（feat/good）

- 认领名：`zhengyv` / `商品` / `good` / `feat/good`
- 分支：`feat/good`
- 必读：`docs/contract/02_api.md` 的通用约定与接口 2、14、15；`docs/contract/01_database.md` 的 goods 表；`docs/contract/04_pages_ui.md` 的管理员上架商品列表页、上架商品页；`docs/contract/05_visual.md`（视觉与标题，对照 `docs/design/styleguide.html`）；`docs/contract/03_session_auth.md` 的管理员权限部分。
- 店铺定位：只卖宠物用品。`db/seed.sql` 的 12 个宠物用品（猫粮、狗粮、猫砂、航空箱、宠物窝、饮水机、猫抓板、玩具、针梳、牵引绳、零食）就是商品目录；图片素材与新商品示例也必须围绕宠物用品，不要做成百货商城。
- **开工前**：先 `git fetch origin && git merge origin/main`，再打开 `db/seed.sql` 核对商品。如果仍看到旧数码商品名（无线蓝牙耳机、机械键盘、电竞鼠标、保温杯、双肩背包、护眼台灯、移动电源、运动水壶、笔记本、鼠标垫、数据线、桌面音箱），说明工作区过旧；立即停止生成图片，先合并 main。已经生成的数码商品图片全部作废，不得提交。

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
   - 按 `04_pages_ui.md` 的骨架和布局、`05_visual.md` 的视觉实现，用 `api.js`。
5. **图片素材**：仓库里已有 `g01.jpg`…`g12.jpg` 占位图。把它们换成真实**宠物用品**照片（猫粮、狗粮、猫砂、航空箱、宠物窝、饮水机、玩具、牵引绳等，可用手机拍），**文件名不变**、覆盖同一路径；`seed.sql` 中的 URL 不需要改。生成/替换前再次以最新 `db/seed.sql` 为准，不要沿用旧数码商品目录，不要用电子产品、文具、家居百货的图片。图片统一为方图（页面会裁切），单张尽量小于 500 KB。
6. 更新 `docs/status/good.md`（状态、验证记录、阻塞）。

## 依赖

- 页面横栏与管理员守卫由 `header.js` 负责；登录/权限接口由 user 模块实现。
- 其他模块通过 `GoodService.get/listByIds` 读商品，你改实现时保持这些语义（特别是 `listByIds` 返回顺序不限但必须带 id）。

## 独立验收（不依赖其他模块）

先按 `docs/environment.md` 构建并启动服务，然后运行 `scripts/check.py good-independent`：

- `/good/list`：≥12 个、按上架时间降序。
- 未登录 `/admin/good/list` → 401。
- 图片 `/images/g01.jpg` 可访问（200）。
- 人工目检 `g01.jpg`…`g12.jpg`：与当前 seed 的 12 个宠物用品对应，不能出现数码/百货商品图。
- 后台页面横栏和上架页面需要登录，放到集成验收。

## 集成验收（依赖 user 登录；后台页面横栏还依赖 user.query→cart）

运行 `scripts/check.py good-admin`：

- 管理员登录后 `/admin/good/list`、`/admin/good/add` 正常；新商品出现在后台和前台列表；普通用户访问后台接口 → 403。
- 浏览器（管理员）：`/admin/good.html` 表格按上架时间降序；点“上架新商品”进 `/admin/good_add.html`；填表上架成功回列表。
- 后台页面横栏显示品牌 logo + `后台`、登录名、列表链接、退出（依赖 user.query，第 4 步后补验）。
- 新商品出现在 `/index.html` 宫格（依赖 cart 的前端实现）。

## 完成

独立验收通过即可先开 PR；集成验收里依赖 user/cart 的部分等对应模块合入并完成 user.query 后补跑。两栏全过后把 `docs/status/good.md` 改为 `DONE`，依赖未闭合时用 `PARTIAL`。
