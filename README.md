# 优选商城 · Java 开发实践课程设计

华北水利水电大学 · 信息工程学院 · 2026–2027 学年 第 1 学期 · 4 人小组

技术栈：Spring Boot 3.5.16 + MyBatis 3.0.5 + MariaDB/MySQL + 原生 HTML/CSS/JS（Fetch）。

## 当前状态

`v0.1-docs`：仓库初始化 + 流程规则。业务代码尚未开始；契约与骨架在 12.16 前冻结为 `v0.2-skeleton`。

## 先读

1. `AGENTS.md` —— 所有 AI 会话的第一入口
2. `docs/02_环境与自检.md` —— 到任何一台机器上的第一件事
3. `docs/03_分工与流程.md` —— 谁做哪块、分支怎么走

## 快速开始

```bash
git clone git@github.com:desert98/youxuan-mall.git
cd youxuan-mall
git switch feat/<你的模块>
```

环境自检、建库建表、启动方式见 `docs/02_环境与自检.md`（启动命令随骨架提交补上）。

## 重要红线

- 只做任务书里写明的 9 个功能，不做增减；4 张表结构、URL、controller 方法签名不可改。
- `main` 上永远只留能跑通的版本，只有 PM 合并。
- 各自只改 `docs/03_分工与流程.md` 里属于自己模块的文件。
