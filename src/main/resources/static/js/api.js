/*
 * 公共请求封装（冻结）。所有页面脚本必须使用 apiGet / apiPost，不要自己写 fetch。
 * 契约见 docs/contract/02_api.md 与 04_pages_ui.md。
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
})();
