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

  function statusBadge(shipped) {
    return el('span', 'badge ' + (shipped ? 'badge-shipped' : 'badge-pending'), shipped ? '已发货' : '未发货');
  }

  function renderOrder(order) {
    const row = el('tr');

    row.appendChild(el('td', '', order.userName));

    const goodsCell = el('td');
    const lines = el('div', 'order-lines');
    (order.items || []).forEach(function (item) {
      const line = el('span', 'order-line');
      line.appendChild(el('strong', '', item.name));
      line.appendChild(document.createTextNode(' ' + formatPrice(item.price) + ' × ' + item.quantity));
      lines.appendChild(line);
    });
    goodsCell.appendChild(lines);
    row.appendChild(goodsCell);

    const totalCell = el('td', 'num');
    totalCell.appendChild(el('span', 'price', formatPrice(order.totalAmount)));
    row.appendChild(totalCell);

    row.appendChild(el('td', 'nowrap', formatDateTime(order.orderTime)));
    row.appendChild(el('td', '', order.address));

    const statusCell = el('td');
    statusCell.appendChild(statusBadge(order.status));
    row.appendChild(statusCell);

    const actionCell = el('td');
    if (order.status) {
      actionCell.appendChild(el('span', 'muted', '已发货'));
    } else {
      const button = el('button', 'btn btn-primary btn-small', '发货');
      button.type = 'button';
      button.addEventListener('click', async function () {
        const msg = document.getElementById('msg');
        button.disabled = true;
        try {
          const result = await apiPost('/admin/order/deliver', { orderId: order.id });
          if (result.code !== 0) {
            msg.textContent = result.msg || '发货失败';
            button.disabled = false;
            return;
          }
          msg.textContent = '';
          statusCell.innerHTML = '';
          statusCell.appendChild(statusBadge(true));
          actionCell.innerHTML = '';
          actionCell.appendChild(el('span', 'muted', '已发货'));
        } catch (e) {
          msg.textContent = e.message || '发货失败';
          button.disabled = false;
        }
      });
      actionCell.appendChild(button);
    }
    row.appendChild(actionCell);

    return row;
  }

  function render(orders) {
    const tableWrap = document.getElementById('tableWrap');
    const tbody = document.getElementById('orderBody');
    const empty = document.getElementById('empty');
    tbody.innerHTML = '';
    if (!Array.isArray(orders) || orders.length === 0) {
      tableWrap.hidden = true;
      empty.hidden = false;
      return;
    }
    orders.forEach(function (order) {
      tbody.appendChild(renderOrder(order));
    });
    empty.hidden = true;
    tableWrap.hidden = false;
  }

  async function load() {
    const msg = document.getElementById('msg');
    try {
      const result = await apiGet('/admin/order/list');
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
