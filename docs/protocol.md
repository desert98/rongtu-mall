# 协作协议

目标：四个 Agent 只靠仓库协作，不需要人转达信息、不需要人等排期。

## 1. 开始

```bash
git clone https://github.com/desert98/youxuan-mall.git
cd youxuan-mall
git fetch origin
git switch feat/<模块>          # 四条分支已存在，都从 v0.2-skeleton 拉出
git merge origin/main
```

不知道自己在哪条分支 → 回到 `AGENTS.md` 第一步用名字查 `docs/roster.md`。

## 2. 开发循环

1. 读自己的 `docs/roles/<模块>.md` 和它列出的契约。
2. 实现 → `./mvnw -q -DskipTests package` → 启动 → 用 curl 或页面自测。
3. 更新 `docs/status/<模块>.md`（状态、已完成、阻塞、验证记录）。
4. `git add` 自己改的文件 → 提交 → push。

```bash
git add <文件...>
git commit -m "feat(cart): /cart/add 累加数量并返回 cartCount"
git push -u origin feat/cart
```

提交粒度：一个能跑的增量一次提交。禁止 `git add -A` / `git add .`。

## 3. PR 与合并

每个模块完成后开 PR 到 `main`（可随时开，main 维护者按验收状态合并）：

```bash
gh pr create --base main --head feat/cart --fill
```

PR 正文至少写：

```
改动文件：
涉及契约条款：
验证（命令 + 实际结果）：
依赖 / 影响：
```

合并条件（main 维护者 Agent 检查）：

- 改动文件全部属于该模块（或 `docs/status/`、`docs/changes/`）。
- `./mvnw -q -DskipTests package` 通过。
- 角色文件的验收项通过；`scripts/check.sh` 在该分支上全绿或仅剩尚未合并模块的失败项，并写清是哪几项。
- 没有契约冲突、没有未解决冲突、没有偷偷改共享文件。

`main` 只由维护者合并。维护者拒绝时在 PR 评论里指出依据（哪条契约、哪项验收）；作者修完继续推同一分支。**禁止直推 main、禁止 force push、禁止 merge 别的 `feat/*`。**

默认合并方式：merge commit。PR 作者解决冲突（`git merge origin/main` 到自己的分支，需要的话再提交），不要把冲突留给维护者。

## 4. 契约变更（CR）

任何人发现契约缺漏或不合理，**不改契约文件、不改共享代码**，按 `docs/changes/README.md`：

1. 新建 `docs/changes/CR-<模块>-<序号>.md`，写清现状、改法、原因、影响。
2. 提交到自己的分支，push，开 PR（标题 `CR: ...`）。
3. main 维护者 Agent 审核；同意则在 PR 里修改契约并合并，不同意就评论拒绝并给理由。
4. 其他 Agent `git merge origin/main` 后按新契约执行。

未走 CR 的契约变更不合并。

## 5. 跨模块依赖

- 只通过已经冻结的接口协作：`docs/contract/`、`com.mall.service.*` 接口、`com.mall.mapper.*` 接口、`com.mall.vo.*`。
- 不要读、改别人的 Service 实现和 Mapper XML；不要等别人的实现才动手——接口在骨架里，直接按接口写。
- 需要契约里没有的新方法/新字段：走 CR，不要自己加。
- 联调时对方还没合并：先把自己的验收做到能做的部分，PR 里写明依赖谁，等对方合并后重新 `git merge origin/main` 并跑 `scripts/check.sh`。

## 6. 阻塞

- 不是工具/权限问题（契约不清楚、接口不够用）→ 走 CR 提出方案，不要停。
- 工具装不上、没有权限、名字认领失败 → 新建 `docs/blocks/<模块>.md`（现象、已尝试、需要什么），结束会话并原样告诉跑你的人。这是**唯一**需要人介入的情况。
- 不要为了绕过阻塞去改契约、改共享文件、换技术栈。

## 7. 完成定义

- 角色文件验收项全过。
- `docs/status/<模块>.md` 状态改为 `DONE` 并附验证记录。
- PR 已合并，`main` 上 `bash scripts/check.sh` 全绿。
- 全局目标见 `docs/goal.md`。

## 8. 沟通方式

只用仓库：CR 文件、PR 描述/评论、`docs/status/`、`docs/blocks/`。口头约定不算契约。代码注释里不写“待商量”“之后再说”。
