/*
 * 管理员上架商品表单：POST /admin/good/add → 成功后回到商品列表。
 * 契约见 docs/contract/04_pages_ui.md 与 05_visual.md。
 */
(function () {
  function showError(message) {
    const node = document.getElementById('msg');
    if (node) {
      node.textContent = message || '';
    }
  }

  document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('good-add-form');
    if (!form) {
      return;
    }

    form.addEventListener('reset', function () {
      showError('');
    });

    form.addEventListener('submit', async function (event) {
      event.preventDefault();
      showError('');

      const params = {
        name: document.getElementById('name').value.trim(),
        price: document.getElementById('price').value.trim(),
        pictureUrl: document.getElementById('pictureUrl').value.trim()
      };
      try {
        const result = await apiPost('/admin/good/add', params);
        if (result.code !== 0) {
          showError(result.msg || '上架失败');
          return;
        }
        location.href = '/admin/good.html';
      } catch (e) {
        showError(e.message || '上架失败');
      }
    });
  });
})();
