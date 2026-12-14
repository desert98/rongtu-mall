# 认领表

调用方给出任意一个名字，在下面这张表里找到包含这个名字的那一行（Windows 没有 grep 就直接打开文件搜索；也可运行 `python scripts/whoami.py <名字>`，Windows 用 `py -3`）。

| 认领名（任写一个即可） | 分支 | 模块 | 角色文件 |
|---|---|---|---|
| desert98 / 订单 / order / feat/order | `feat/order` | 订单 + 后台订单 | `docs/roles/order.md` |
| singen78 / 用户 / user / feat/user | `feat/user` | 用户 | `docs/roles/user.md` |
| chen-codes629 / 购物车 / cart / feat/cart | `feat/cart` | 购物车 + 首页 | `docs/roles/cart.md` |
| zhengyv / 商品 / good / feat/good | `feat/good` | 商品 + 后台商品 | `docs/roles/good.md` |

## 附注

- `desert98` 同时是总设计 / `main` 维护者：共享文件、骨架、合并由他（的 Agent）负责，职责见 `docs/roles/maintainer.md`。模块层面他仍是 `feat/order` 的 owner。
- 分支 `feat/user`、`feat/good`、`feat/cart`、`feat/order` 已创建，都指向 `v0.2-skeleton`。
- 名字对不上时按 `AGENTS.md` 的“认领身份”处理，不要自己选一个模块。
