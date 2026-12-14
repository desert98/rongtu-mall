# 契约 · 页面与公共前端

视觉与排版（色板、字号、标题文字、按钮、卡片、表格、徽章、标题位置）以 `05_visual.md` 和[视觉参考页](../design/styleguide.html)为准；本文件定义页面清单、页面骨架、接口调用与交互，不重复视觉细节。

## 页面清单（8 个，全在 `src/main/resources/static/`）

| 页面 | 路径 | owner | 是否含横栏 |
|---|---|---|---|
| 首页 | `/index.html` | cart | 用户横栏 |
| 登录页 | `/login.html` | user | 无 |
| 注册页 | `/register.html` | user | 无 |
| 购物车页 | `/cart.html` | cart | 用户横栏 |
| 订单列表页 | `/order.html` | order | 用户横栏 |
| 管理员订单列表 | `/admin/order.html` | order | 管理员横栏 |
| 管理员上架商品列表 | `/admin/good.html` | good | 管理员横栏 |
| 管理员上架商品页 | `/admin/good_add.html` | good | 管理员横栏 |

登录页、注册页按任务书布局不含横栏。其余六页顶部都放同一个横栏（由 `header.js` 注入）。

## 页面骨架（已冻结，各页面必须保留这些挂载点）

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>… - 绒途商城</title>
  <link rel="stylesheet" href="/css/common.css">
</head>
<body>
<div id="site-header"></div>          <!-- 仅带横栏的页面保留；登录/注册页没有 -->
<main class="container" id="page">
  <!-- 页面内容由 owner 实现 -->
</main>

<script src="/js/api.js"></script>
<script src="/js/header.js"></script>  <!-- 仅带横栏的页面保留 -->
<script src="/js/<页面脚本>.js"></script>
</body>
</html>
```

- 登录/注册页只有 `api.js` + `login.js` / `register.js`，没有 `header.js`。
- 公共横栏只由 `static/js/header.js` 生成，页面不得自己复制横栏 HTML。
- 页面内 `<style>` 只允许布局补充（列宽、对齐、间距）；颜色、字号、圆角、阴影、按钮、卡片、表格外观全部来自 `common.css`。不要改 `common.css`，需要新视觉语法走 CR。

## 公共前端文件（main 维护者独占）

### `static/js/api.js`

- 提供全局函数 `apiGet(url, params?)`、`apiPost(url, params?)`，返回 Promise，解析为 `{code,msg,data}`。
- `GET` 时把 params 拼到 query string；`POST` 用 `application/x-www-form-urlencoded`。
- 自动带 Cookie（`credentials: 'same-origin'`）。
- `code=401` → 跳 `/login.html`（登录页/注册页自身除外）。
- `code=403` → 跳 `/index.html`。
- 网络错误或响应不是 JSON 时抛异常，由页面提示。
- 提供全局 `formatPrice(value)`（`¥` + 两位小数）和 `formatDateTime(value)`（`YYYY-MM-DD HH:mm`）。页面显示金额、时间必须用这两个函数，见 `05_visual.md`。

页面脚本必须用 `apiGet` / `apiPost`，不要自己写 `fetch`。

### `static/js/header.js`

- 在 DOMContentLoaded 时调 `GET /user/query`，把横栏注入 `#site-header`。
- 暴露 `window.refreshHeader()`：重新请求 `/user/query` 并重绘（购物车数量变化后由购物车/首页脚本调用）。
- 页面守卫：`/cart.html`、`/order.html` 未登录 → `/login.html`；`/admin/*.html` 未登录 → `/login.html`、非管理员 → `/index.html`。

**用户横栏**（`/index.html`、`/cart.html`、`/order.html`）：

- 左：品牌 logo（`/images/logo-header.png`，链接 `/index.html`）。
- 右（已登录）：登录名、购物车图标（链接 `/cart.html`，上面覆盖数量角标 `cartCount`）、`我的订单`（`/order.html`）、`退出`（`POST /user/logout` 成功后回 `/index.html`）。
- 右（未登录）：`登录`（`/login.html`）、`注册`（`/register.html`）。

**管理员横栏**（`/admin/order.html`、`/admin/good.html`、`/admin/good_add.html`）：

- 左：品牌 logo + `后台`（`.brand-suffix`，链接 `/admin/order.html`）。
- 右：登录名（admin）、一个列表链接、`退出`（`POST /admin/user/logout` 成功后回 `/index.html`）。
- 列表链接：在 `/admin/order.html` 上显示 `上架商品列表`（`/admin/good.html`）；在 `/admin/good.html`、`/admin/good_add.html` 上显示 `订单列表`（`/admin/order.html`）。

### `static/css/common.css`

视觉基线与组件库，变量在 `:root`。完整类清单、组件规则、页面配方与代码片段以 `05_visual.md` 为准；页面必须使用这些类，不得另立一套颜色/字号/圆角/阴影。

## 各页面布局（按任务书，不得增删功能）

### 首页 `/index.html`（cart）

- 顶部用户横栏。
- 下方剩余区域：宫格显示所有商品；每个商品显示图片、名称、单价，下方一个 `加入购物车` 按钮。
- 页面加载时调 `/good/list` 渲染；点击加入购物车调 `/cart/add`，参数 `goodId`、`name`、`quantity=1`；成功后调 `refreshHeader()` 更新角标。未登录由接口返回 401 → 跳登录页。
- 顶部横栏状态来自 `header.js` 的 `/user/query`。

### 登录页 `/login.html`（user）

- 布局：输入用户名、密码；下方有注册链接；再下方有 `登录`、`重置` 两个按钮（重置清空输入）。
- 提交 `POST /user/login`（`name`、`password`）。成功按 `isAdmin` 跳 `/admin/order.html` 或 `/index.html`；失败显示 `msg`。
- 点注册链接 → `/register.html`。无横栏。

### 注册页 `/register.html`（user）

- 布局：输入用户名、密码、收货地址；下方 `注册`、`重置` 按钮。
- 提交 `POST /user/register`（`name`、`password`、`address`）。成功 → `/login.html`；失败显示 `msg`。无横栏。

### 购物车页 `/cart.html`（cart）

- 顶部用户横栏。
- 表格表头：`名称`、`图片`、`单价`、`购买数量`、`商品总价`；每行一个购物车项。
- 表格下方显示 `订单总价`；再下方显示收货地址（`/user/getAddress`）；最下方一个 `提交订单` 按钮。
- 页面加载调 `/cart/list` 与 `/user/getAddress`。
- 点击提交订单调 `POST /order/add`；成功 → `/order.html`，失败显示 `msg`。

### 订单列表页 `/order.html`（order）

- 顶部用户横栏。
- 显示当前用户的所有订单：订单编号、订单内所有商品名称、单价、购买数量、订单总额、下单时间、收货地址、订单状态（`未发货` / `已发货`）。
- 页面加载调 `/order/list`。

### 管理员订单列表 `/admin/order.html`（order）

- 顶部管理员横栏。
- 表格显示所有用户的订单：购买人登录名、所有商品名称、单价、购买数量、订单总额、下单时间、收货地址、订单状态、操作。
- 每个未发货订单有 `发货` 按钮；已发货的显示文字 `已发货`。
- 排序由后端保证：未发货在前，已发货在后，同组按下单时间降序。
- 发货：`POST /admin/order/deliver`（`orderId`）；成功后按钮替换为“已发货”文字。

### 管理员上架商品列表 `/admin/good.html`（good）

- 顶部管理员横栏。
- 表格显示所有商品：名称、单价、图片、上架时间，按上架时间降序。
- 表格下方 `上架新商品` 按钮 → `/admin/good_add.html`。

### 管理员上架商品页 `/admin/good_add.html`（good）

- 顶部管理员横栏。
- 输入商品名称、单价、图片URL；下方 `上架`、`重置` 按钮。
- 提交 `POST /admin/good/add`（`name`、`price`、`pictureUrl`）；成功 → `/admin/good.html`；失败显示 `msg`。

## 图片

- 商品图片放在 `src/main/resources/static/images/`，文件名 `g01.jpg` … `g12.jpg`，seed 里的 `picture_url` 为 `/images/g01.jpg` … `/images/g12.jpg`。图片内容必须是种子里的宠物用品（或替换后的真实宠物用品照片），不要用百货商品图。
- 页面用 `<img src="${pictureUrl}" alt="${name}">` 直接引用，CSS 统一裁切为方图。
- 当前仓库里的 12 张是宠物主题占位图，由 `feat/good` 替换为真实宠物用品照片，**文件名保持不变**。

## 其他

- 所有金额用 `formatPrice` 显示，时间用 `formatDateTime` 显示；格式见 `05_visual.md`。
- 页面无需登录即可打开静态文件；权限由接口与 `header.js` 守卫。
- 不使用任何前端框架、构建工具、npm 包；所有 JS 为原生。
