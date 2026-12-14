/*
 * 公共请求与展示格式封装（冻结）。所有页面脚本必须使用 apiGet / apiPost，不要自己写 fetch。
 * 金额、时间显示必须用 formatPrice / formatDateTime（契约 05_visual.md）。
 * 接口契约见 docs/contract/02_api.md 与 04_pages_ui.md。
 */
(function () {
  function toQuery(params) {
    const usp = new URLSearchParams();
    if (params) {
      Object.keys(params).forEach(function (key) {
        const value = params[key];
        if (value !== undefined && value !== null) {
          usp.append(key, value);
        }
      });
    }
    return usp.toString();
  }

  async function request(method, url, params) {
    const qs = toQuery(params);
    const options = { method: method, credentials: 'same-origin', headers: {} };
    let finalUrl = url;
    if (method === 'GET') {
      if (qs) {
        finalUrl += (url.indexOf('?') === -1 ? '?' : '&') + qs;
      }
    } else {
      options.headers['Content-Type'] = 'application/x-www-form-urlencoded;charset=UTF-8';
      options.body = qs;
    }

    const response = await fetch(finalUrl, options);
    let result;
    try {
      result = await response.json();
    } catch (e) {
      throw new Error('服务器响应格式错误');
    }

    if (result.code === 401) {
      if (location.pathname !== '/login.html' && location.pathname !== '/register.html') {
        location.href = '/login.html';
      }
      throw new Error(result.msg || '未登录');
    }
    if (result.code === 403) {
      location.href = '/index.html';
      throw new Error(result.msg || '无权限');
    }
    return result;
  }

  window.apiGet = function (url, params) {
    return request('GET', url, params);
  };
  window.apiPost = function (url, params) {
    return request('POST', url, params);
  };

  /*
   * 展示格式统一（视觉契约 05_visual.md）：所有页面用下面两个函数格式化金额与时间。
   */
  window.formatPrice = function (value) {
    const number = Number(value);
    return '¥' + (Number.isFinite(number) ? number.toFixed(2) : '0.00');
  };

  window.formatDateTime = function (value) {
    if (value === null || value === undefined) {
      return '';
    }
    return String(value).replace('T', ' ').slice(0, 16);
  };
})();
