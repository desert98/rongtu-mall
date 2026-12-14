# 契约 · 视觉与排版

这是 8 个页面的视觉唯一真源。页面实现前先读 `04_pages_ui.md`（页面骨架、接口与交互），再按本文件做视觉；实际效果对照[视觉参考页](../design/styleguide.html)。

店铺定位：**只卖宠物用品**的商城。示例商品、订单、图片素材都使用宠物用品（见 `db/seed.sql`），不要用电子产品、文具、家居百货等非宠物商品做示例。

## 1. 方向

暖白、纸感、克制、清晰：暖灰纸底 + 白色卡片 + 一点砖红强调色，线条细、留白足、信息层级靠字号和间距而不是堆装饰。

- 不做：玻璃拟态、重渐变、彩色阴影、大面积红色、emoji 图标、外链字体、图标库、动效堆叠。
- 所有颜色、字体、圆角、阴影只能来自 `common.css` 的变量；需要新视觉语法走 CR，由维护者加入。
- 页面内 `<style>` 只允许做布局补充（列宽、对齐、间距）；不得定义新的颜色、字号、圆角、阴影，不得覆盖公共组件的外观。
- 图标只用内联 SVG（当前只有横栏购物车图标，由 `header.js` 生成）；不要用 emoji 代替图标。
- 视觉参考页 `docs/design/styleguide.html` 中的 `guide-*` 样式仅供展示，系统页面不得复制。

## 2. Token

唯一来源是 `static/css/common.css` 的 `:root`。页面不得写死这些值。

| 类别 | 变量 | 值 |
|---|---|---|
| 底色 | `--bg` / `--bg-glow` | `#F6F4EF` / `#FFF7EE` |
| 表面 | `--surface` / `--surface-2` / `--surface-3` | `#FFFFFF` / `#FBF9F5` / `#F2EDE6` |
| 文字 | `--ink` / `--ink-2` / `--ink-3` | `#1F1D1A` / `#635D54` / `#6F675C` |
| 描边 | `--line` / `--line-strong` | `#E8E1D7` / `#D8CFC2` |
| 品牌 | `--brand` / `--brand-strong` / `--brand-soft` | `#C53D2F` / `#A93226` / `#FDECE9` |
| 状态 | `--success` / `--warning` / `--danger` | `#1F7A4D` / `#8A5D12` / `#B42318` |
| 圆角 | `--radius-sm` / `--radius-md` / `--radius-lg` | `10px` / `14px` / `20px` |
| 阴影 | `--shadow-xs` / `--shadow-sm` / `--shadow-md` | 见 CSS |
| 布局 | `--content-max` / `--page-pad` | `1200px` / `24px`（≤640px 时 `16px`） |

字号层级（页面不能新增）：

| 用途 | 字号/行高 | 字重 | 类 |
|---|---|---|---|
| 页面标题 | 24/1.35（≤640px 22） | 700 | `.page-title` |
| 商品名 | 15/1.45（≤640px 14） | 600 | `.product-name` |
| 正文 | 14/1.6 | 400 | 页面默认 |
| 辅助 / 标签 | 13/1.5 | 400 / 600 | `.muted`、`.form-row label` |
| 金额 | 20（大号 24，表格内 15） | 700 | `.price` / `.price-lg` |

所有金额用 tabular 数字。正文与表格内容默认左对齐，数字列右对齐；只有登录/注册页的品牌 logo `.auth-brand` 与表单提示 `.form-note` 居中。

## 3. 页面标题与品牌

| 页面 | 横栏 | 可见标题 | 标题位置 |
|---|---|---|---|
| `/index.html` | 用户 | 无 | 不显示 h1，宫格直接在横栏下方 |
| `/login.html` | 无 | `登录` | `.form.auth-form` 内 |
| `/register.html` | 无 | `注册` | `.form.auth-form` 内 |
| `/cart.html` | 用户 | `购物车` | `.page-head` |
| `/order.html` | 用户 | `我的订单` | `.page-head` |
| `/admin/order.html` | 管理员 | `订单列表` | `.page-head` |
| `/admin/good.html` | 管理员 | `上架商品列表` | `.page-head` |
| `/admin/good_add.html` | 管理员 | `上架新商品` | `.page-head` |

- 标题文字必须逐字一致；不要自创副标题、营销文案、面包屑。
- 登录/注册页在表单卡片上方居中显示 `.auth-brand`（品牌完整 logo `/images/logo.png`），纯视觉装饰。
- 其他页面使用 `.page-head` 包住唯一的 `.page-title`；标题下不要再加其他装饰线。
- 品牌资产：`/images/logo-header.png` 是横栏紧凑版（猫狗图形 + 绒途字标，不含 slogan），`/images/logo.png` 是完整 logo（含 slogan）；源文件与白底版在 `docs/design/`。横栏图片高 44px（≤640px 38px），登录/注册页图片宽 300px（≤640px 240px）。不要重绘、拉伸、改色或换成文字；后台横栏在 logo 后显示 `后台`（`.brand-suffix`）。

## 4. 组件规则

### 4.1 横栏（`header.js` 生成，页面不得自己复制）

- 用户横栏：左边品牌 logo（`/images/logo-header.png`）→ `/index.html`；右边登录态依次是登录名、购物车图标（链接 `/cart.html`，角标始终显示，包括 0）、`我的订单` → `/order.html`、`退出`；未登录时是 `登录` → `/login.html`、`注册` → `/register.html`。
- 管理员横栏：左边品牌 logo + `后台`（`.brand-suffix`）→ `/admin/order.html`；右边是登录名、一个列表链接、`退出`。在 `/admin/order.html` 上链接文字是 `上架商品列表`；在 `/admin/good.html`、`/admin/good_add.html` 上是 `订单列表`。
- 购物车图标由 `header.js` 输出内联 SVG（类 `.cart-icon`、`.cart-badge`），不用 emoji。
- 页面上的 `<div id="site-header"></div>` 是唯一挂载点；不要自己写横栏 HTML、不要改 `header.js`。

### 4.2 按钮

| 场景 | 类 | 例子 |
|---|---|---|
| 页面主操作 | `.btn.btn-primary` | 登录、注册、提交订单、上架、发货 |
| 轻量/批量操作 | `.btn.btn-soft` | 商品卡片里的 `加入购物车` |
| 重置/次要操作 | `.btn` | 重置 |
| 表格里的操作 | `.btn.btn-small`（主操作加 `.btn-primary`） | 管理员发货 |
| 卡片整行按钮 | 加 `.btn-block` | 首页 `加入购物车` |

- 每个页面只保留一个最显眼的主操作（登录、注册、提交订单等）；表格里的发货可用小号主按钮。
- 不要自造按钮颜色、圆角、图标或“幽灵按钮”变体；按钮内文字用中文，不加箭头/emoji。
- 不可用时用 `disabled`；hover / focus / active 状态由 `common.css` 负责。

### 4.3 表单

- 结构固定为 `.form` → 若干 `.form-row`（`label` + `input`）→ 提示（`.form-note`）→ 错误/成功提示（`.msg-error` / `.msg-success`，空内容时自动隐藏）→ `.form-actions`。
- 登录/注册卡片结构（标签文案固定）：

```html
<main class="container narrow auth-shell" id="page">
  <div class="auth-brand"><img src="/images/logo.png" alt="绒途商城"></div>
  <form class="form auth-form">
    <h1 class="page-title">登录</h1>
    <div class="form-row">
      <label for="name">用户名</label>
      <input id="name" name="name" type="text" autocomplete="username">
    </div>
    <div class="form-row">
      <label for="password">密码</label>
      <input id="password" name="password" type="password" autocomplete="current-password">
    </div>
    <p class="form-note">还没有账号？<a href="/register.html">立即注册</a></p>
    <p class="msg-error" id="msg" role="alert"></p>
    <div class="form-actions">
      <button class="btn btn-primary" type="submit">登录</button>
      <button class="btn" type="reset">重置</button>
    </div>
  </form>
</main>
```

- 注册页同样式，三个输入：用户名、密码、收货地址；按钮文字 `注册` / `重置`；没有注册链接。
- 上架商品页用 `container narrow` + `.page-head` 标题 `上架新商品` + `.form`；输入 `商品名称`、`单价`、`图片URL`，按钮 `上架` / `重置`。
- 占位提示可用，不得替代标签；按钮与输入框高度使用公共样式，不要内联改尺寸。

### 4.4 商品宫格与卡片

```html
<div class="grid">
  <article class="product-card">
    <img src="/images/g01.jpg" alt="无谷全价猫粮 2.5kg">
    <div class="product-body">
      <h3 class="product-name">无谷全价猫粮 2.5kg</h3>
      <div class="product-price-row">
        <span class="price">¥129.00</span>
      </div>
      <button class="btn btn-soft btn-block" type="button">加入购物车</button>
    </div>
  </article>
</div>
```

- 图片 1:1 裁切、`alt` 用商品名；名称最多两行；单价用 `formatPrice`，按钮文字固定 `加入购物车`，点击传 `quantity=1`。
- 首页不显示页面标题；宫格直接放在 `<main class="container">` 里。
- 列表为空时显示 `.empty`，不要显示一个空宫格。

### 4.5 表格

- 所有表格必须包在 `.table-wrap` 里（负责圆角与横向滚动）；表格本身用 `.table`；管理员订单表用 `.table.table-wide`（最小宽度 980px）。
- 数值列（单价、购买数量、金额）的表头和单元格加 `.num`，右对齐、等宽数字。
- 每行图片 64×64，加 `alt`；表头文字用任务书原文，不新增隐晦缩写。
- 空列表时用 `.empty` 代替空表格（或同时用 `hidden` 隐藏表格），不要把表头裸露在空内容上。

**购物车表格列顺序**：名称、图片、单价（`.num`）、购买数量（`.num`）、商品总价（`.num`）。名称左对齐，图片左对齐。

**管理员订单表格列**：购买人、商品、订单总额（`.num`）、下单时间、收货地址、状态、操作。每个单元格中的多商品明细用 `.order-lines` / `.order-line`：

```html
<td>
  <div class="order-lines">
    <span class="order-line"><strong>无谷全价猫粮 2.5kg</strong> ¥129.00 × 2</span>
    <span class="order-line"><strong>全价幼犬粮 2kg</strong> ¥149.00 × 1</span>
  </div>
</td>
```

- 该单元格必须完整显示每个商品的名称、单价、数量，不得漏项或合并数量。
- 未发货：状态列用 `<span class="badge badge-pending">未发货</span>`，操作列放 `.btn.btn-primary.btn-small` 文字 `发货`；已发货：状态列用 `<span class="badge badge-shipped">已发货</span>`，操作列显示文字 `已发货`（可用 `.muted`）。
- 排序由后端保证，前端不要重排。
- 管理员商品表格列：名称、单价（`.num`）、图片、上架时间；表格下方右侧放 `上架新商品` 按钮（`.actions.actions-end`）。

### 4.6 我的订单卡片

- 用卡片，不用表格：`.order-list` > `.order-card`。
- 卡片头：`.order-card-head` 左侧 `.order-meta`（`订单 #编号`、下单时间），右侧 `.badge` 状态。
- 商品明细：`.order-items` > `.order-item`（`img` + `.order-item-info`（名称、`单价 ¥x × 数量`）+ 行小计 `.price`）。
- 卡片底：`.order-card-foot` 左侧 `.order-address` 收货地址，右侧 `.order-total` 订单总额。
- 时间用 `formatDateTime`，金额用 `formatPrice`；状态文字只能是 `未发货` / `已发货`。
- 没有订单时隐藏 `.order-list`，显示 `.empty`。

### 4.7 提示与状态

- 错误：`.msg-error`；成功：`.msg-success`；空状态：`.empty`。空内容不占位。
- 状态徽标只用 `.badge-pending`（未发货，琥珀）和 `.badge-shipped`（已发货，绿色）。
- 不要新增 toast、modal、下拉框；本任务书没有这些交互。

### 4.8 金额与时间

`api.js` 提供两个全局函数，所有页面必须使用：

```js
formatPrice(129);            // "¥129.00"
formatDateTime("2026-12-17T10:00:00");  // "2026-12-17 10:00"
```

- 金额一律 `¥` + 两位小数，不显示千分位；后端返回的 `price`、`totalAmount`、行小计都走 `formatPrice`。
- 时间一律 `YYYY-MM-DD HH:mm`；不要显示秒或 `T`。

## 5. 页面配方

### 首页 `/index.html`

顶部用户横栏 → `<main class="container">` 直接放 `.grid`；不显示页面标题。页面加载后渲染卡片；空列表时 `.empty`。

### 登录页 / 注册页

顶部无横栏。`.container.narrow.auth-shell` → `.auth-brand`（品牌完整 logo）→ `.form.auth-form`（标题在卡片内）。登录页在输入和按钮之间放注册链接；注册页没有链接。

### 购物车页 `/cart.html`

`.page-head`（`购物车`）→ `.table-wrap` 表格 → `.empty`（空时）→ `.summary`（左侧 `订单总价`，右侧 `.price.price-lg`）→ `.address`（`收货地址：`）→ `.actions.actions-end`（`提交订单` 主按钮）。

- 空车：隐藏表格，显示 `.empty`；订单总价显示 `¥0.00`；`提交订单` 禁用。
- 表格与横栏之间的间距由 `.container` 和 `.page-head` 统一控制，不需要额外包装。

### 我的订单页 `/order.html`

`.page-head`（`我的订单`）→ `.order-list` → 空时替换为 `.empty`。

### 管理员订单页 `/admin/order.html`

`.page-head`（`订单列表`）→ `.table-wrap` 内 `.table.table-wide`；表头与列如上。

### 管理员商品列表页 `/admin/good.html`

`.page-head`（`上架商品列表`）→ `.table-wrap` 表格（名称、单价、图片、上架时间）→ 表格下方 `.actions.actions-end` 内的 `上架新商品` 主按钮。

### 管理员上架商品页 `/admin/good_add.html`

`.page-head`（`上架新商品`）→ `.form`（商品名称、单价、图片URL、上架/重置）。页面用 `.container.narrow`。

## 6. 响应式与可访问性

- 断点：900px（内容边距 20px）、640px（边距 16px、宫格两列、表单内边距 20px、标题 22px、横栏可换行）。
- 移动端不能出现横向溢出（页面级）；表格在 `.table-wrap` 内部横向滚动是允许且必须的，不得隐藏任务书要求的列。
- 横栏在窄屏允许换行，不得隐藏登录名、购物车、订单或退出。
- 所有可点击元素有可见的 `:focus-visible` 焦点环；表单用 `label for` 关联输入；图片有有意义的 `alt`；购物车链接有无障碍名称（`header.js` 已处理）。
- 装饰性元素（角标、SVG 图标）标 `aria-hidden`；不要移除文字链接。
- 遵守 `prefers-reduced-motion`（`common.css` 已处理）。

## 7. 验收清单（页面 owner 自检 + 维护者复核）

- [ ] 使用 `common.css` 的类与变量；页面内没有新的颜色/字号/圆角/阴影，没有复制 `guide-*`。
- [ ] 可见标题与第 3 节逐字一致；登录/注册页有 `.auth-brand`；首页无标题。
- [ ] 横栏由 `header.js` 生成，未手写横栏；购物车图标为内联 SVG。
- [ ] 横栏品牌为 `/images/logo-header.png`，登录/注册页为 `/images/logo.png`；没有重绘、拉伸、改色或换成文字。
- [ ] 按钮只用第 4.2 节的变体；表单使用 `.form` / `.form-row` / `.form-actions`。
- [ ] 商品卡片结构为 `.product-card` > `img` + `.product-body`；金额用 `formatPrice`。
- [ ] 表格包裹在 `.table-wrap` 中，数值列 `.num`，管理员订单表 `.table-wide`，所有任务书字段可见。
- [ ] 订单用 `.order-card` 结构；状态只用两种 `.badge`；时间用 `formatDateTime`。
- [ ] 空列表使用 `.empty`；错误/成功用 `.msg-error` / `.msg-success`。
- [ ] 在 1440 / 768 / 390 宽度下检查：无页面级横向溢出，横栏可读，表单和卡片不挤。
- [ ] 仅原生 HTML/CSS/JS；无外部字体、图标库、前端框架、emoji 图标。

## 8. 变更

`common.css`、`header.js`、`api.js`、本文件和视觉参考页由 main 维护者独占。页面 owner 想新增视觉组件或修改视觉规范，走 `docs/changes/README.md` 的 CR，不要私自在页面里另起一套。页面内 `<style>` 只允许布局补充。
