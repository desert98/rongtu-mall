/*
 * 登录页（owner: user）。契约见 docs/contract/04_pages_ui.md 登录页、02_api.md 第 3 条。
 * 成功按 isAdmin 跳后台或首页；失败留在本页显示 msg。
 */
(function () {
  const form = document.getElementById('login-form');
  const msg = document.getElementById('msg');
  const submit = form.querySelector('button[type="submit"]');

  function showMsg(text) {
    msg.textContent = text || '';
  }

  form.addEventListener('submit', async function (event) {
    event.preventDefault();
    showMsg('');

    const name = form.elements.name.value.trim();
    const password = form.elements.password.value;
    if (!name || !password) {
      showMsg('请输入用户名和密码');
      return;
    }

    submit.disabled = true;
    try {
      const result = await apiPost('/user/login', { name: name, password: password });
      if (result.code === 0) {
        const isAdmin = result.data && result.data.isAdmin === true;
        location.href = isAdmin ? '/admin/order.html' : '/index.html';
        return;
      }
      showMsg(result.msg || '登录失败');
    } catch (e) {
      showMsg(e.message || '登录失败，请稍后重试');
    } finally {
      submit.disabled = false;
    }
  });

  form.addEventListener('reset', function () {
    showMsg('');
  });
})();
