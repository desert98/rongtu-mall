# 协作协议

目标：四个 Agent 只靠仓库协作，不需要人转达信息、不需要人等排期。

## 1. 开始

```text
git clone https://github.com/desert98/rongtu-mall.git
cd rongtu-mall
git fetch origin
git switch feat/<模块>          # 四条分支已存在，都从 v0.2-skeleton 拉出
git merge origin/main
```

不知道自己在哪条分支 → 回到 `AGENTS.md` 第一步用名字查 `docs/roster.md`。

## 2. 开发循环

1. 读自己的 `docs/roles/<模块>.md` 和它列出的契约。
2. 实现 → 按 `docs/environment.md` 构建、启动 → 用 `scripts/check.py` 的对应套件或页面自测。
3. 更新 `docs/status/<模块>.md`（状态、已完成、阻塞、验证记录）。
4. `git add` 自己改的文件 → 提交 → push。

```text
git add <文件...>
git commit -m "feat(cart): /cart/add 累加数量并返回 cartCount"
git push -u origin feat/cart
```

提交粒度：一个能跑的增量一次提交。禁止 `git add -A` / `git add .`。

**不要整块写完才提。** 按第 3 节把不依赖别人的部分拆出来先提 PR；整块憋到最后会让下游模块白等。

## 3. 依赖与合并顺序

下面都是“验证/合并”层面的依赖。代码层面接口、实体、VO 已在骨架里冻结，四个人可以同时写。

### 3.1 依赖表

| 被依赖 | 依赖方 | 不满足时的表现 |
|---|---|---|
| user 的登录 / Session | good 后台接口、cart、order | 401/403，无法验收 |
| good 的 `GoodService` | cart、order | 商品名/现价拿不到，购物车和下单失败 |
| cart 的 `CartService` | user 的 `/user/query`、order | 横栏购物车数据、下单/清空拿不到 |
| user 的 `/user/query` | 所有登录态页面横栏（含后台） | `header.js` 不渲染、没角标 |
| user 的 `UserMapper` | order 后台列表 | 购买人登录名拿不到 |
| `scripts/check.py full` | 四个模块都在 main | 全绿是最终验收 |

### 3.2 放行顺序

main 按下面的顺序放行：

1. `feat/user`：**登录 / 注册 / 退出 / 取地址** 先合（`/user/query` 的已登录分支可先保留 501 或先实现但标未验证）。
2. `feat/good`：`/good/list` 与 `/admin/good/*`（后台接口此时可用 user 登录验收；后台页面横栏等第 4 步）。
3. `feat/cart`：`CartService` + `/cart/*`（依赖 user 登录 + good）。
4. `feat/user`：补 `/user/query` 的已登录分支（返回购物车数据），所有登录态页面横栏可用。
5. `feat/order`：`/order/*` 与 `/admin/order/*`（依赖前三块）。
6. 页面联调，`scripts/check.py full` 全绿。

- 一个模块可以分多次 PR 合入；PR 只对本次改动的子集负责，**不要求整块模块验收通过才合**。
- 不要等齐才动手：按冻结接口并行写；轮到自己的顺序再跑集成验收。
- 顺序不能倒（cart 不能先于 user 登录和 good，order 不能先于 cart/user/good）；与依赖无关的顺序争议由维护者裁决。
- `main` 每次合并后必须能构建、能启动；**不要求** `scripts/check.py full` 全绿（最终才要求）。
- 禁止为了让中间状态“通过”而伪造数据、吞掉依赖异常、改契约或共享文件。

### 3.3 验收分两层

每个角色文件的“验收”分两栏：

- **独立验收**：只依赖本模块和已冻结骨架，在自己分支上能跑完。
- **集成验收**：依赖别的模块进入 main 才能跑，注明依赖谁。

规则：

- 独立验收通过 → 可提交、合并本次改动。
- 集成验收依赖未到 → 在 `docs/status/<模块>.md` 写“等待 <模块>…”，PR 里逐条列出，**不得写 DONE**。
- 依赖到位后，owner 在 main 上补跑集成验收并记录；两栏全过才能把状态改为 `DONE`。
- 状态只用：`TODO` / `PARTIAL` / `BLOCKED` / `DONE`。

### 3.4 `scripts/check.py` 的定位

- 只作最终验收门：四个模块都在 main 后用 `scripts/check.py full`，必须全绿。
- 不作为中间 PR 的合并门；中间 PR 用角色文件的独立验收套件和本模块的页面子集。
- 套件清单与跨系统运行命令见 `docs/environment.md`。
- 不要通过修改/弱化 `scripts/check.py` 来“通过”验收；要改它走 CR 由维护者决定。

## 4. PR 与合并

每个增量完成即可开 PR（可按第 3 节分阶段开）：

```text
gh pr create --base main --head feat/cart --fill
```

PR 正文至少写：

```
改动文件：
涉及契约条款：
独立验收（命令 + 实际结果）：
集成验收状态（通过 / 依赖谁未闭合）：
依赖 / 影响：
```

合并条件（main 维护者 Agent 检查）：

- 改动文件全部属于该模块（或 `docs/status/`、`docs/changes/` 下自己新建的文件）。
- 按 `docs/environment.md` 构建并通过（Windows 用 `mvnw.cmd`，Linux/macOS 用 `./mvnw`）。
- 本 PR 改动子集的**独立验收**全部通过，命令与结果贴在 PR。
- 未闭合的**集成验收**已逐条写明依赖谁；没有把未验证写成通过。
- 没有契约冲突、没有未解决冲突、没有偷偷改共享文件。
- 涉及页面时，视觉符合 `docs/contract/05_visual.md`（公共类与变量、页面标题、按钮/表单/表格/订单卡片/空状态）。
- 涉及商品、示例或图片素材时，内容是宠物用品，没有引入百货品类（见 `db/seed.sql`、`AGENTS.md`）。
- 合并顺序符合第 3 节。

`main` 只由维护者合并。维护者拒绝时在 PR 评论里指出依据（哪条契约、哪项验收）；作者修完继续推同一分支。**禁止直推 main、禁止 force push、禁止 merge 别的 `feat/*`。**

默认合并方式：merge commit。PR 作者解决冲突（`git merge origin/main` 到自己的分支，需要的话再提交），不要把冲突留给维护者。

合并后维护者在 `main` 上按 `docs/environment.md` 重跑构建并确认能启动；不要求 `scripts/check.py full` 全绿。

## 5. 契约变更（CR）

任何人发现契约缺漏或不合理，**不改契约文件、不改共享代码**，按 `docs/changes/README.md`：

1. 新建 `docs/changes/CR-<模块>-<序号>.md`，写清现状、改法、原因、影响。
2. 提交到自己的分支，push，开 PR（标题 `CR: ...`）。
3. main 维护者 Agent 审核；同意则在 PR 里修改契约并合并，不同意就评论拒绝并给理由。
4. 其他 Agent `git merge origin/main` 后按新契约执行。

未走 CR 的契约变更不合并。

## 6. 跨模块依赖

- 只通过已经冻结的接口协作：`docs/contract/`、`com.mall.service.*` 接口、`com.mall.mapper.*` 接口、`com.mall.vo.*`。
- 不要读、改别人的 Service 实现和 Mapper XML；不要等别人的实现才动手——接口在骨架里，直接按接口写。
- 需要契约里没有的新方法/新字段：走 CR，不要自己加。
- 联调时对方还没合并：先合自己能合的增量；把依赖项写进 `docs/status/` 和 PR；对方合并后重新 `git merge origin/main` 补跑集成验收。

## 7. 阻塞

- 不是工具/权限问题（契约不清楚、接口不够用）→ 走 CR 提出方案，不要停。
- 工具装不上、没有权限、名字认领失败 → 新建 `docs/blocks/<模块>.md`（现象、已尝试、需要什么），结束会话并原样告诉跑你的人。这是**唯一**需要人介入的情况。
- 不要为了绕过阻塞去改契约、改共享文件、换技术栈。

## 8. 完成定义

- **模块 DONE**：角色的独立验收 + 集成验收全过（依赖已合并，在 main 上验证），`docs/status/<模块>.md` 改为 `DONE` 并附验证记录，PR 已合并。不要求 `scripts/check.py full` 全绿（可能还有别的模块没合）。
- **全局 DONE**：`docs/goal.md` 全部满足，`main` 上 `scripts/check.py full` 全绿，四个 status 都是 `DONE`，代码里不再有 501 占位。
- 全局目标见 `docs/goal.md`。

## 9. 沟通方式

只用仓库：CR 文件、PR 描述/评论、`docs/status/`、`docs/blocks/`。口头约定不算契约。代码注释里不写“待商量”“之后再说”。
