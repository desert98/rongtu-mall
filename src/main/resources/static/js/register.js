/*
 * 注册页（owner: user）。契约见 docs/contract/04_pages_ui.md 注册页、02_api.md 第 4 条。
 * 成功回登录页；失败留在本页显示 msg（例如“用户名已被注册”）。
 */
(function () {
  const form = document.getElementById('register-form');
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
    const address = form.elements.address.value.trim();
    if (!name || !password || !address) {
      showMsg('用户名、密码和收货地址都要填写');
      return;
    }

    submit.disabled = true;
    try {
      const result = await apiPost('/user/register', {
        name: name,
        password: password,
        address: address
      });
      if (result.code === 0) {
        location.href = '/login.html';
        return;
      }
      showMsg(result.msg || '注册失败');
    } catch (e) {
      showMsg(e.message || '注册失败，请稍后重试');
    } finally {
      submit.disabled = false;
    }
  });

  form.addEventListener('reset', function () {
    showMsg('');
  });
})();
