(function () {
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

  function statusBadge(status) {
    const shipped = Boolean(status);
    return el('span', 'badge ' + (shipped ? 'badge-shipped' : 'badge-pending'), shipped ? '已发货' : '未发货');
  }

  function renderOrder(order) {
    const card = el('article', 'order-card');

    const head = el('header', 'order-card-head');
    const meta = el('div', 'order-meta');
    meta.appendChild(el('span', 'order-id', '订单 #' + order.id));
    meta.appendChild(el('span', 'order-time', formatDateTime(order.orderTime)));
    head.appendChild(meta);
    head.appendChild(statusBadge(order.status));
    card.appendChild(head);

    const items = el('div', 'order-items');
    (order.items || []).forEach(function (item) {
      const row = el('div', 'order-item');
      const img = document.createElement('img');
      img.src = item.pictureUrl;
      img.alt = item.name;
      row.appendChild(img);

      const info = el('div', 'order-item-info');
      info.appendChild(el('div', 'order-item-name', item.name));
      info.appendChild(el('div', 'order-item-sub',
        '单价 ' + formatPrice(item.price) + ' × ' + item.quantity));
      row.appendChild(info);

      row.appendChild(el('span', 'price', formatPrice(item.lineTotal)));
      items.appendChild(row);
    });
    card.appendChild(items);

    const foot = el('footer', 'order-card-foot');
    foot.appendChild(el('span', 'order-address', '收货地址：' + order.address));
    const total = el('span', 'order-total');
    total.appendChild(document.createTextNode('订单总额 '));
    total.appendChild(el('span', 'price', formatPrice(order.totalAmount)));
    foot.appendChild(total);
    card.appendChild(foot);

    return card;
  }

  function render(orders) {
    const list = document.getElementById('orderList');
    const empty = document.getElementById('empty');
    list.innerHTML = '';
    if (!Array.isArray(orders) || orders.length === 0) {
      list.style.display = 'none';
      empty.hidden = false;
      return;
    }
    orders.forEach(function (order) {
      list.appendChild(renderOrder(order));
    });
    empty.hidden = true;
    list.style.display = '';
  }

  async function load() {
    const msg = document.getElementById('msg');
    try {
      const result = await apiGet('/order/list');
      if (result.code !== 0) {
        msg.textContent = result.msg || '加载订单失败';
        return;
      }
      render(result.data);
    } catch (e) {
      msg.textContent = e.message || '加载订单失败';
    }
  }

  document.addEventListener('DOMContentLoaded', load);
})();
