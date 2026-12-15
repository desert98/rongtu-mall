# 状态 · 商品（feat/good）

- owner：zhengyv
- 状态：DONE（独立验收 + main 集成验收全过）
- 最近验证：2026-12-14 `scripts/check.py full`（MySQL 8.0.46）PASS=59 FAIL=0

环境：JDK 17.0.7 ✓ / Maven 3.10.2 ✓ / MySQL 8.0.29 ✓ / Python 3.13.14 ✓ / Maven Central 200 ✓

## 已完成

- `GoodServiceImpl`：listAll 降序、get 不存在返回 null、listByIds 空集合返回空列表、add 校验参数/单价并回填 id。
- `GoodMapper.xml`：findAll / findById / findByIds（`<foreach>` IN）/ insert（useGeneratedKeys 回填 id），完成 snake_case → camelCase 映射。
- `GoodController`：list 同时映射 `/good/list` 与 `/admin/good/list`，add 映射 `/admin/good/add` 返回 `{id}`。
- 后台页面：`admin/good.html` + `admin-good.js` 商品表格；`admin/good_add.html` + `admin-good-add.js` 上架表单；均使用 `common.css` 类与 `api.js`，横栏由 `header.js` 注入。
- 图片素材：g01.jpg…g12.jpg 已替换为与 `db/seed.sql` 12 个宠物用品一一对应的实物风格方图（720×720，均 < 500 KB），文件名与 URL 不变。
- 构建：`JAVA_HOME="C:/Program Files/Java/jdk-17" ./mvnw.cmd -q -DskipTests package` 成功。

## 阻塞 / 依赖

- 无（user/cart 均已合入 main，`good-admin` 与全量集成验收通过）。

## 验证记录

- 2026-12-14 | `git fetch origin && git merge origin/main` | Already up to date；工作区商品目录为 12 个宠物用品，无旧数码商品名。
- 2026-12-14 | 人工目检 g01.jpg…g12.jpg 拼图 | 12 张均为宠物用品（猫粮、幼犬粮、豆腐猫砂、膨润土猫砂、航空箱、宠物窝、饮水机、猫抓板、磨牙玩具、针梳、牵引绳、冻干鸡胸肉零食），无水印、无百货品类残留。
- 2026-12-14 | `python scripts/check.py good-independent` | PASS=3 FAIL=0（/good/list ≥12 且降序；未登录 /admin/good/list → 401；/images/g01.jpg → 200）。
- 2026-12-14 | `python scripts/check.py pages` | PASS=8 FAIL=0（含 /admin/good.html、/admin/good_add.html）。
- 2026-12-14 | `python scripts/check.py good-admin` | PASS=0 FAIL=6；原因：user 登录为 501 骨架，非本模块代码缺陷。依赖闭合后补跑。
- 2026-12-14 | **main 集成（MySQL 8.0.46）** `scripts/check.py full` | **PASS=59 FAIL=0**（含 good-independent、good-admin；全项目） |
