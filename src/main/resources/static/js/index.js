/*
 * 首页商品宫格 + 加入购物车。契约见 docs/contract/04_pages_ui.md 与 05_visual.md。
 * 页面加载调 /good/list；点「加入购物车」调 /cart/add（quantity=1），成功后调 refreshHeader() 更新角标。
 */
(function () {
  const page = document.getElementById('page');
  const msg = document.getElementById('msg');
  let listNode = null;

  function showError(text) {
    msg.textContent = text || '';
  }

  function createCard(good) {
    const card = document.createElement('article');
    card.className = 'product-card';

    const img = document.createElement('img');
    img.src = good.pictureUrl;
    img.alt = good.name;
    card.appendChild(img);

    const body = document.createElement('div');
    body.className = 'product-body';

    const name = document.createElement('h3');
    name.className = 'product-name';
    name.textContent = good.name;
    body.appendChild(name);

    const priceRow = document.createElement('div');
    priceRow.className = 'product-price-row';
    const price = document.createElement('span');
    price.className = 'price';
    price.textContent = formatPrice(good.price);
    priceRow.appendChild(price);
    body.appendChild(priceRow);

    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'btn btn-soft btn-block';
    button.textContent = '加入购物车';
    button.addEventListener('click', function () {
      addToCart(good, button);
    });
    body.appendChild(button);

    card.appendChild(body);
    return card;
  }

  function render(goods) {
    if (listNode) {
      page.removeChild(listNode);
    }
    if (goods.length) {
      listNode = document.createElement('div');
      listNode.className = 'grid';
      goods.forEach(function (good) {
        listNode.appendChild(createCard(good));
      });
    } else {
      listNode = document.createElement('p');
      listNode.className = 'empty';
      listNode.textContent = '暂无商品';
    }
    page.appendChild(listNode);
  }

  async function loadGoods() {
    try {
      const result = await apiGet('/good/list');
      if (result.code === 0) {
        render(Array.isArray(result.data) ? result.data : []);
      } else {
        showError(result.msg);
      }
    } catch (e) {
      showError(e.message);
    }
  }

  async function addToCart(good, button) {
    button.disabled = true;
    try {
      const result = await apiPost('/cart/add', { goodId: good.id, name: good.name, quantity: 1 });
      if (result.code !== 0) {
        showError(result.msg);
        return;
      }
      showError('');
      await refreshHeader();
    } catch (e) {
      showError(e.message);
    } finally {
      button.disabled = false;
    }
  }

  document.addEventListener('DOMContentLoaded', loadGoods);
})();
