# AGENTS.md —— 给 AI 的第一入口

你在一个 4 人并行开发的课程设计仓库里工作。动手前按顺序读完本文件 → `docs/02_环境与自检.md` → `docs/03_分工与流程.md` → `docs/01_契约.md`（相关章节；该文件 12.16 前加入，当前尚未存在）。

## 项目一句话

“优选商城”课程设计：Spring Boot 3.5.16 + MyBatis + MariaDB/MySQL，前后端分离，纯 HTML/CSS/JS + Fetch，只做任务书指定的 9 个功能。

## 先确认识别

```bash
git branch --show-current
```

当前分支只可能是 `feat/user`、`feat/good`、`feat/cart`、`feat/order` 之一。到 `docs/03_分工与流程.md` 找到这一行，**只允许改这一行列出的文件**。

## 硬约束（违反即返工）

- 4 张表 `users` / `goods` / `orders` / `orders_goods` 的字段、类型、主键、外键不可改；不加表、不加字段。
- URL、controller 类名与方法名按 `docs/01_契约.md`，不可改；只做任务书 9 个功能。
- 统一响应结构 `Result`、Session key、公共横栏 `header.js` 归 PM，不可改。
- 分层：controller 只处理请求与响应；service 写业务与事务；mapper 只写 SQL。业务逻辑不许写进 controller，SQL 不许写进 service。
- 不引入 Lombok、Spring Security、模板引擎、前端框架、Redis，不使用 JPA/Hibernate。

## 你只能改的文件

自己分支对应的模块文件（见 `docs/03_分工与流程.md`）。其他文件一律不动，包括：`pom.xml`、`application.yml`、`db/*`、`entity/*`、`vo/*`、`common/*`、Service/Mapper 接口、`static/css/common.css`、`static/js/header.js`、`docs/*`（自己的 `docs/logs/<模块>.md` 除外）。

需要改上述共享文件 → **停手**，向 PM 发一条 `CR:` 变更请求，不要自行修改。

## Git（GitHub）

- 禁止直接提交 `main`；禁止 `git push --force`；禁止把别的 `feat/*` 分支 merge 进自己的分支。
- 禁止 `git add -A`、`git add .`。只 `git add <自己改的文件>`，提交前跑 `git status` 核对。
- 提交信息：`feat(<模块>): <一句话>`，一次提交一个能跑的增量。
- 每天开工先 `git fetch origin && git merge origin/main`。

## 自测

改完必须能证明：服务能启动；自己负责的接口用 curl 实测通过；页面在浏览器里点得通。截图/curl 输出写进 `docs/logs/<模块>.md`。

## 记日志

每天在 `docs/logs/<模块>.md` 追加三行：做了什么 / 测了什么（附实际结果）/ 卡在哪。这是报告和答辩的素材，也是下一个 AI 会话的上下文。
