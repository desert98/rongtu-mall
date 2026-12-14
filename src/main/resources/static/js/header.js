/*
 * 公共横栏（冻结）：调 /user/query，注入 #site-header，负责页面登录守卫。
 * 契约见 docs/contract/04_pages_ui.md 与 05_visual.md。
 * 页面脚本在购物车数量变化后调用 window.refreshHeader()。
 *
 * 购物车用内联 SVG 而不是 emoji，保证 Windows / Linux / macOS 渲染一致。
 */
(function () {
  const isAdminPage = location.pathname.indexOf('/admin/') === 0;
  const CART_ICON_SVG =
    '<svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" ' +
    'stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" ' +
    'aria-hidden="true" focusable="false">' +
    '<path d="M3 4h2l2.2 10.2a1.6 1.6 0 0 0 1.6 1.3h8.7a1.6 1.6 0 0 0 1.5-1.2L21 7.5H6"/>' +
    '<circle cx="9.5" cy="19.5" r="1.2"/>' +
    '<circle cx="17.5" cy="19.5" r="1.2"/>' +
    '</svg>';
  let currentUser = null;

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) {
      node.className = className;
    }
    if (text !== undefined) {
      node.textContent = text;
    }
    return node;
  }

  function link(href, text) {
    const a = el('a', '', text);
    a.href = href;
    return a;
  }

  function logoutLink(url) {
    const a = link('#', '退出');
    a.addEventListener('click', async function (event) {
      event.preventDefault();
      try {
        await apiPost(url);
      } catch (e) {
        /* 会话已失效也继续回首页 */
      }
      location.href = '/index.html';
    });
    return a;
  }

  function render() {
    const mount = document.getElementById('site-header');
    if (!mount) {
      return;
    }
    mount.innerHTML = '';

    const header = el('header', 'site-header');
    const brand = link(isAdminPage ? '/admin/order.html' : '/index.html', '');
    brand.className = 'brand';
    brand.setAttribute('aria-label', isAdminPage ? '绒途商城后台' : '绒途商城');

    const brandLogo = document.createElement('img');
    brandLogo.src = '/images/logo-header.png';
    brandLogo.alt = '绒途商城';
    brandLogo.width = 211;
    brandLogo.height = 96;
    brand.appendChild(brandLogo);

    if (isAdminPage) {
      const brandSuffix = el('span', 'brand-suffix', '后台');
      brandSuffix.setAttribute('aria-hidden', 'true');
      brand.appendChild(brandSuffix);
    }

    header.appendChild(brand);

    const nav = el('nav', 'nav');
    if (isAdminPage) {
      if (!currentUser || !currentUser.isAdmin) {
        return;
      }
      nav.appendChild(el('span', 'nav-user', currentUser.name));
      if (location.pathname === '/admin/order.html') {
        nav.appendChild(link('/admin/good.html', '上架商品列表'));
      } else {
        nav.appendChild(link('/admin/order.html', '订单列表'));
      }
      nav.appendChild(logoutLink('/admin/user/logout'));
    } else if (currentUser && currentUser.login) {
      nav.appendChild(el('span', 'nav-user', currentUser.name));

      const cartCount = currentUser.cartCount || 0;
      const cartLink = el('a', 'cart-link');
      cartLink.href = '/cart.html';
      cartLink.title = '购物车';
      cartLink.setAttribute('aria-label', '购物车（' + cartCount + ' 件）');

      const cartIcon = el('span', 'cart-icon');
      cartIcon.innerHTML = CART_ICON_SVG;
      cartLink.appendChild(cartIcon);

      const cartBadge = el('span', 'cart-badge', String(cartCount));
      cartBadge.setAttribute('aria-hidden', 'true');
      cartLink.appendChild(cartBadge);

      nav.appendChild(cartLink);

      nav.appendChild(link('/order.html', '我的订单'));
      nav.appendChild(logoutLink('/user/logout'));
    } else {
      nav.appendChild(link('/login.html', '登录'));
      nav.appendChild(link('/register.html', '注册'));
    }

    header.appendChild(nav);
    mount.appendChild(header);
  }

  function guard() {
    const path = location.pathname;
    if (isAdminPage) {
      if (!currentUser || !currentUser.login) {
        location.replace('/login.html');
        return false;
      }
      if (!currentUser.isAdmin) {
        location.replace('/index.html');
        return false;
      }
    } else if (path === '/cart.html' || path === '/order.html') {
      if (!currentUser || !currentUser.login) {
        location.replace('/login.html');
        return false;
      }
    }
    return true;
  }

  async function load() {
    let result;
    try {
      result = await apiGet('/user/query');
    } catch (e) {
      return;
    }
    if (result.code !== 0) {
      return;
    }
    currentUser = result.data;
    if (guard()) {
      render();
    }
  }

  window.refreshHeader = async function () {
    try {
      const result = await apiGet('/user/query');
      if (result.code === 0) {
        currentUser = result.data;
        if (guard()) {
          render();
        }
      }
    } catch (e) {
      /* 忽略：接口不可用时保留当前画面 */
    }
  };

  document.addEventListener('DOMContentLoaded', load);
})();
