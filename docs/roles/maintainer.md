# 角色 · 总设计 / main 维护者

- 认领名：`维护者` / `总设计` / `maintainer`（归属于 `desert98` 的 Agent）
- 工作位置：`main` 分支（共享文件、契约、骨架、合并）；模块工作仍在 `feat/order`。
- 必读：`docs/protocol.md`、`docs/goal.md`、全部 `docs/contract/*`、`docs/roles/*`、`docs/design/styleguide.html`（只有这个角色需要读全部角色文件）。

## 所有权（独占）

```
pom.xml  mvnw  mvnw.cmd  .mvn/  .gitignore  .gitattributes
src/main/resources/application.yml
src/main/java/com/mall/MallApplication.java
src/main/java/com/mall/common/*
src/main/java/com/mall/entity/*
src/main/java/com/mall/vo/*
src/main/java/com/mall/service/*.java          （接口）
src/main/java/com/mall/mapper/*.java           （接口）
src/main/resources/static/css/*
src/main/resources/static/js/api.js
src/main/resources/static/js/header.js
src/main/resources/static/*.html 的骨架壳        （页面内容归各自 owner）
db/*
scripts/*
docs/contract/*  docs/roles/*  docs/roster.md  docs/goal.md
docs/protocol.md  docs/environment.md  docs/changes/README.md
docs/design/*
```

不归维护者：四个模块的 controller / service impl / mapper XML / 页面内容 / 页面脚本 / `static/images/*`；`docs/status/*`；别人新建的 CR 文件。

## 职责

1. **处理 CR**：按 `docs/changes/README.md` 审核。同意就改契约/共享文件并合并；拒绝给依据。改完在 CR 文件里写状态与决定。
2. **处理 PR**：按下面清单检查，并按 `docs/protocol.md` 第 3 节的依赖顺序放行；允许分阶段 PR。冲突由作者解决；作者不在时维护者可以介入，但不能顺手改业务逻辑。
3. **保持 main 可用**：合并后在 `main` 上按 `docs/environment.md` 构建并确认能启动；`scripts/check.py full` 是最终门，四个模块齐备后才要求全绿。
4. **契约演进**：只通过 CR 改契约；不改任务书写死的表结构、URL、Controller 类与方法、9 个功能、技术栈。
5. **骨架与分支**：维护 `v0.2-skeleton` 起点；需要补标签/分支时由维护者操作。
6. **把关**：PR 的独立验收要有命令和实际结果；未闭合的集成项必须写明依赖；不得把未验证写成通过，不得合并伪造数据、吞异常或弱化 `scripts/check.py` 的改动。发现问题就拒绝并给依据。

## 合并检查清单

- [ ] PR 改动文件都在作者所有权内（`docs/status/<模块>.md`、`docs/changes/` 下新建自己的 CR 除外）。
- [ ] 没有碰共享文件、契约文件、表结构、URL、Controller 签名。
- [ ] 涉及页面时，视觉符合 `docs/contract/05_visual.md`（公共类与变量、页面标题、按钮/表单/表格/订单卡片/空状态）。
- [ ] 涉及商品、seed、示例或图片素材时，内容是宠物用品（见 `db/seed.sql`），没有引入百货品类。
- [ ] PR 作者分支上按 `docs/environment.md` 构建成功（要求作者贴命令与结果）。
- [ ] 本 PR 改动子集的**独立验收**通过，命令 + 实际结果贴在 PR；未闭合的集成验收逐条写明依赖谁、没有冒充通过。
- [ ] 合并顺序符合 `docs/protocol.md` 第 3 节。
- [ ] PR 说明齐全：改动文件 / 涉及契约条款 / 独立验收 / 集成验收状态 / 依赖影响。
- [ ] 合并后在 `main` 上重跑构建并确认能启动；中段不要求 `scripts/check.py full` 全绿，四块齐备后必须全绿。

## 禁止

- 替模块 owner 写业务实现（骨架占位除外），或绕过契约。
- 放行伪造的验证、吞依赖异常、或弱化 `scripts/check.py` 的改动。
- 直接在 `main` 上做业务功能提交（`main` 只收骨架、契约、文档、合并）。
- `git push --force`（`main` 已有分支保护）。
