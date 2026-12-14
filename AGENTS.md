# AGENTS.md —— AI 的唯一入口

这是一个 4 人、4 个 Agent 并行开发的课程设计仓库。分工与协调全部写在本仓库里，**不依赖人类转达**。

**项目定位**：绒途商城是一家**只卖宠物用品**的商城（猫狗主粮、零食、猫砂、窝具、牵引、玩具、护理等）。所有商品数据、示例文案、图片素材都必须使用宠物用品，不要做成百货商城。

## 第一步：认领身份

调用方会给你一个名字（GitHub 用户名、模块名或分支名，例如 `singen78` / `用户` / `user` / `feat/user`）。

打开 `docs/roster.md`，找到包含这个名字的那一行。装了 Python 3 也可以运行：

```
python scripts/whoami.py <名字>        # Windows: py -3 scripts/whoami.py <名字>
```

- 命中一行 → 该行的分支和角色文件就是你的身份。
- 没命中或多行命中 → 不要猜。写 `docs/blocks/<你的名字>.md`（内容：调用方原话 + 你能确认的信息），结束本次会话。

然后**只读以下内容**，不要读其他角色文件、不要通读全部契约、不要翻 git 历史：

1. 你的角色文件：`docs/roles/<模块>.md`
2. 该角色文件“必读”一节列出的契约文件
3. 第一次在这台机器上工作：`docs/environment.md`
4. 需要流程时：`docs/protocol.md`

## 第二步：按角色文件工作

角色文件给出：你的分支、你能改的文件、要实现的功能、验收命令、依赖谁。`docs/contract/` 是唯一真源；代码和契约冲突时以契约为准。

按 `docs/protocol.md` 第 3 节**分阶段提 PR**：独立验收通过就能合，集成验收可以随后补；不要因为依赖还没合并就停下，也不要把未闭合项写成 `DONE`。

## 铁律

- **只改**角色文件“所有权”里列出的文件。`docs/changes/` 和 `docs/blocks/` 下只能新建自己的文件。
- 不改 4 张表结构；不改 URL、Controller 类名与方法名；不做任务书之外的功能。
- 数据库固定 MySQL 8.0（MySQL Connector/J）；不得换成 MariaDB 驱动、连接串或其它数据库。
- 商品目录与图片素材以当前 `db/seed.sql` 为准（12 个宠物用品）。如果工作区仍出现耳机、键盘、鼠标、保温杯等旧数码商品名，先 `git merge origin/main`，不要继续写示例或生成图片。
- 店铺只卖宠物用品：商品名称、示例、占位图/照片素材都用宠物用品，不引入电子产品、文具、家居百货等品类。
- 不引入 `docs/environment.md`「版本红线」之外的依赖。
- 分层：controller 只收请求/发响应，service 写业务与事务，mapper 只写 SQL。
- 页面视觉只用 `common.css` 的类与变量；不自造颜色、字号、圆角、阴影，不复制视觉参考页的 `guide-*` 样式；需要新组件走 CR。页面必须读 `docs/contract/05_visual.md`。

## 契约有问题时

不要改共享文件、不要等人。按 `docs/changes/README.md` 建 CR 文件，提交到自己的分支并开 PR；同时继续做不受影响的部分。跨模块依赖按 `docs/protocol.md`。

## Git

- 自己的分支：`feat/<模块>`，已由 main 维护者创建。
- 禁止直接 push `main`、禁止 `--force`、禁止 merge 别人的 `feat/*`。
- 禁止 `git add -A` / `git add .`；只 `git add <自己改的文件>`。
- 提交信息：`feat(<模块>): <一句话>`。
- 开工先 `git fetch origin`，再 `git merge origin/main`；完成后开 PR，等 main 维护者合并。

## 完成

角色文件的验收项全过；更新 `docs/status/<模块>.md`；提交、推送、开 PR。验收脚本见 `docs/environment.md` 与 `scripts/check.py`（Windows / Linux / macOS 都能跑）。
