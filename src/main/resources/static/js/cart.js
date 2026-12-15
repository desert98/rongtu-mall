/*
 * 购物车表格 + 收货地址 + 提交订单。契约见 docs/contract/04_pages_ui.md 与 05_visual.md。
 * 页面加载调 /cart/list 与 /user/getAddress；点「提交订单」调 /order/add，成功后跳 /order.html。
 * 登录守卫由 header.js 负责，这里不重复判断。
 */
(function () {
  const tableWrap = document.getElementById('cart-table');
  const tbody = document.getElementById('cart-body');
  const empty = document.getElementById('cart-empty');
  const totalPrice = document.getElementById('total-price');
  const address = document.getElementById('address');
  const msg = document.getElementById('msg');
  const submit = document.getElementById('submit-order');

  function showError(text) {
    msg.textContent = text || '';
  }

  function textCell(row, text, className) {
    const td = document.createElement('td');
    if (className) {
      td.className = className;
    }
    td.textContent = text;
    row.appendChild(td);
  }

  function createRow(item) {
    const row = document.createElement('tr');
    textCell(row, item.name);

    const pictureCell = document.createElement('td');
    const img = document.createElement('img');
    img.src = item.pictureUrl;
    img.alt = item.name;
    pictureCell.appendChild(img);
    row.appendChild(pictureCell);

    textCell(row, formatPrice(item.price), 'num');
    textCell(row, String(item.quantity), 'num');

    const lineTotalCell = document.createElement('td');
    lineTotalCell.className = 'num';
    const lineTotal = document.createElement('span');
    lineTotal.className = 'price';
    lineTotal.textContent = formatPrice(item.lineTotal);
    lineTotalCell.appendChild(lineTotal);
    row.appendChild(lineTotalCell);

    return row;
  }

  function render(summary) {
    const items = summary && Array.isArray(summary.items) ? summary.items : [];
    tbody.innerHTML = '';
    items.forEach(function (item) {
      tbody.appendChild(createRow(item));
    });

    const hasItems = items.length > 0;
    tableWrap.hidden = !hasItems;
    empty.hidden = hasItems;
    totalPrice.textContent = formatPrice(summary ? summary.totalPrice : 0);
    submit.disabled = !hasItems;
  }

  async function loadCart() {
    try {
      const result = await apiGet('/cart/list');
      if (result.code === 0) {
        render(result.data);
      } else {
        showError(result.msg);
      }
    } catch (e) {
      showError(e.message);
    }
  }

  async function loadAddress() {
    try {
      const result = await apiGet('/user/getAddress');
      if (result.code === 0) {
        address.textContent = result.data || '';
      } else {
        showError(result.msg);
      }
    } catch (e) {
      showError(e.message);
    }
  }

  async function submitOrder() {
    submit.disabled = true;
    try {
      const result = await apiPost('/order/add');
      if (result.code === 0) {
        location.href = '/order.html';
      } else {
        showError(result.msg);
        submit.disabled = false;
      }
    } catch (e) {
      showError(e.message);
      submit.disabled = false;
    }
  }

  document.addEventListener('DOMContentLoaded', function () {
    loadCart();
    loadAddress();
    submit.addEventListener('click', submitOrder);
  });
})();
