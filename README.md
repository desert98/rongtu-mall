<p align="center"><img src="docs/design/logo-on-white.png" alt="绒途 · 给毛孩子更好的生活" width="360"></p>

# 绒途商城 · Java 开发实践课程设计

华北水利水电大学 · 信息工程学院 · 2026–2027 学年 第 1 学期

**项目定位**：绒途商城是一家**只卖宠物用品**的垂直商城（猫狗主粮、零食、猫砂、窝具、牵引、玩具、护理等），不是百货商城。商品数据、示例与图片素材都围绕宠物用品。

技术栈：Spring Boot 3.5.16 + MyBatis 3.0.5 + MySQL 8.0 + 原生 HTML/CSS/JS（Fetch）。

数据库固定为 **MySQL 8.0**（MySQL Connector/J 9.7.0），默认连接串 `jdbc:mysql://127.0.0.1:3306/mall`；安装、初始化与验收命令见 `docs/environment.md`。不使用 MariaDB。

开发、构建、验收脚本全部跨平台（Windows / macOS / Linux）：Windows 用 `mvnw.cmd` 与 `py -3`，Linux/macOS 用 `./mvnw` 与 `python3`；详见 `docs/environment.md`。

## 给人类的一句话

把仓库和**一个名字**（GitHub 用户名或模块名）交给 Agent，说「按 AGENTS.md 开工」即可。认领、分工、契约、验收、合并全在仓库里，不需要人转达。

## 给 Agent 的一句话

读 `AGENTS.md`。第一步用你的名字去 `docs/roster.md` 认领身份，然后只读 `docs/roles/<模块>.md` 和它引用的契约。合并顺序与分阶段验收见 `docs/protocol.md` 第 3 节。

## 谁在哪个分支

| 名字 | 分支 | 模块 |
|---|---|---|
| desert98（兼总设计 / main 维护者） | `feat/order` | 订单 + 后台订单 |
| singen78 | `feat/user` | 用户 |
| chen-codes629 | `feat/cart` | 购物车 + 首页 |
| zhengyv | `feat/good` | 商品 + 后台商品 |

## 文件地图

| 位置 | 作用 |
|---|---|
| `AGENTS.md` | AI 唯一入口：认领身份 → 读契约 → 开工 → 验收 |
| `docs/roster.md` | 名字 → 分支 → 角色文件 |
| `docs/goal.md` | 目标、硬约束、功能归属、全局验收 |
| `docs/protocol.md` | 分支、PR、依赖与合并顺序、两层验收、CR、跨模块依赖 |
| `docs/environment.md` | 环境自检与补齐、建库、启动、验收命令 |
| `docs/contract/` | 冻结的契约（数据库 / 接口 / 会话 / 页面 / 视觉） |
| `docs/design/` | 视觉参考页 `styleguide.html`（不属于系统页面） |
| `docs/roles/` | 四个模块的责任、所有权、验收 |
| `docs/status/` | 各模块当前状态（由 owner 维护） |
| `docs/changes/` | 契约变更请求（CR） |
| `db/` | `schema.sql`、`seed.sql` |
| `scripts/` | 验收脚本 |

## 状态

骨架已冻结在 `v0.2-skeleton`，四条分支从它拉出。各模块是否完成看 `docs/status/*.md`。
