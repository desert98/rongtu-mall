/*
 * 管理员上架商品列表：/admin/good/list → 商品表格，按后端返回的上架时间降序展示。
 * 契约见 docs/contract/04_pages_ui.md 与 05_visual.md。
 */
(function () {
  function showError(message) {
    const node = document.getElementById('msg');
    if (node) {
      node.textContent = message || '';
    }
  }

  function cell(tag, className, text) {
    const node = document.createElement(tag);
    if (className) {
      node.className = className;
    }
    if (text !== undefined && text !== null) {
      node.textContent = text;
    }
    return node;
  }

  function render(goods) {
    const tbody = document.getElementById('good-rows');
    const tableWrap = document.getElementById('good-table-wrap');
    const empty = document.getElementById('good-empty');
    if (!tbody || !tableWrap || !empty) {
      return;
    }
    tbody.innerHTML = '';
    const hasGoods = Array.isArray(goods) && goods.length > 0;
    tableWrap.hidden = !hasGoods;
    empty.hidden = hasGoods;
    if (!hasGoods) {
      return;
    }

    goods.forEach(function (good) {
      const tr = document.createElement('tr');

      tr.appendChild(cell('td', '', good.name));
      tr.appendChild(cell('td', 'num', formatPrice(good.price)));

      const imageCell = cell('td');
      const img = document.createElement('img');
      img.src = good.pictureUrl;
      img.alt = good.name;
      imageCell.appendChild(img);
      tr.appendChild(imageCell);

      tr.appendChild(cell('td', '', formatDateTime(good.releaseTime)));
      tbody.appendChild(tr);
    });
  }

  document.addEventListener('DOMContentLoaded', async function () {
    try {
      const result = await apiGet('/admin/good/list');
      if (result.code !== 0) {
        showError(result.msg || '商品列表加载失败');
        return;
      }
      render(result.data);
    } catch (e) {
      showError(e.message || '商品列表加载失败');
    }
  });
})();
