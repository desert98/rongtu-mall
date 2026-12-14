#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""绒途宠物用品商城跨平台验收脚本。

只依赖 Python 3 标准库（3.8+），不使用 bash、curl、/tmp 或操作系统专用路径。
Linux / macOS:  python3 scripts/check.py [suite]
Windows:        py -3 scripts/check.py [suite]

suite 默认 full；可选：
  user-independent  good-independent  cart-independent  order-independent
  user-query  good-admin  cart-flow  order-flow  pages

服务需已启动，数据库需已执行 db/schema.sql 与 db/seed.sql。
base 默认 http://127.0.0.1:8080，可用 --base 或环境变量 BASE 覆盖。
"""

import argparse
import http.cookiejar
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")

PASS = 0
FAIL = 0


def check(desc, result, pred):
    global PASS, FAIL
    try:
        ok = bool(pred(result))
    except Exception:
        ok = False
    if ok:
        print("PASS  " + desc)
        PASS += 1
    else:
        print("FAIL  " + desc)
        try:
            print("      " + json.dumps(result, ensure_ascii=True, separators=(",", ":")))
        except Exception:
            pass
        FAIL += 1
    return ok


def check_page(base, path):
    global PASS, FAIL
    ok = False
    try:
        opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))
        with opener.open(base.rstrip("/") + path, timeout=20) as response:
            ok = response.status == 200
    except Exception as exc:
        print("      %s: %s" % (path, exc))
    if ok:
        print("PASS  页面 %s -> 200" % path)
        PASS += 1
    else:
        print("FAIL  页面 %s" % path)
        FAIL += 1


def unique(prefix):
    return "%s_%d" % (prefix, time.time_ns())


class Client:
    """带独立 Cookie/Session 的 HTTP 客户端。"""

    def __init__(self, base):
        self.base = base.rstrip("/")
        self.opener = urllib.request.build_opener(
            urllib.request.ProxyHandler({}),
            urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()),
        )

    def request(self, method, path, params=None):
        url = self.base + path
        headers = {"Accept": "application/json"}
        body = None
        encoded = urllib.parse.urlencode(params or {}).encode("utf-8")
        if method == "GET":
            if encoded:
                url += ("&" if "?" in url else "?") + encoded.decode("ascii")
        else:
            body = encoded
            headers["Content-Type"] = "application/x-www-form-urlencoded; charset=UTF-8"
        request = urllib.request.Request(url, data=body, headers=headers, method=method)
        try:
            with self.opener.open(request, timeout=20) as response:
                raw = response.read().decode("utf-8")
            return json.loads(raw)
        except urllib.error.HTTPError as exc:
            raw = exc.read().decode("utf-8", errors="replace")
            return {"code": -1, "msg": "HTTP %s: %s" % (exc.code, raw[:200]), "data": None}
        except Exception as exc:
            return {"code": -1, "msg": "request failed: %s" % exc, "data": None}

    def get(self, path, params=None):
        return self.request("GET", path, params)

    def post(self, path, params=None):
        return self.request("POST", path, params)


# ---------- 断言辅助 ----------

def first_good(result):
    try:
        return result["data"][0]
    except Exception:
        return None


def goods_ok(result, min_len=12):
    data = result.get("data")
    if result.get("code") != 0 or not isinstance(data, list) or len(data) < min_len:
        return False
    return all(
        data[i].get("releaseTime", "") >= data[i + 1].get("releaseTime", "")
        for i in range(len(data) - 1)
    )


def contains_good(result, name=None, good_id=None):
    data = result.get("data")
    if result.get("code") != 0 or not isinstance(data, list):
        return False
    for item in data:
        if name is not None and item.get("name") == name:
            return True
        if good_id is not None and item.get("id") == good_id:
            return True
    return False


def login_ok(result, name, is_admin):
    if result.get("code") != 0:
        return False
    data = result.get("data")
    return isinstance(data, dict) and data.get("name") == name and data.get("isAdmin") is is_admin


def query_logged_out(result):
    data = result.get("data")
    return result.get("code") == 0 and isinstance(data, dict) and data.get("login") is False


def query_logged_in(result, name, cart_count, good_id):
    if result.get("code") != 0:
        return False
    data = result.get("data")
    if not isinstance(data, dict) or data.get("login") is not True:
        return False
    if data.get("name") != name or data.get("isAdmin") is not False:
        return False
    if data.get("cartCount") != cart_count:
        return False
    items = data.get("cart")
    if not isinstance(items, list) or not items:
        return False
    return any(item.get("goodId") == good_id and item.get("quantity") == cart_count for item in items)


def cart_ok(result, good_id, quantity, total):
    if result.get("code") != 0:
        return False
    data = result.get("data")
    if not isinstance(data, dict):
        return False
    items = data.get("items")
    if not isinstance(items, list) or len(items) != 1:
        return False
    item = items[0]
    if item.get("goodId") != good_id or item.get("quantity") != quantity:
        return False
    if data.get("cartCount") != quantity:
        return False
    return abs((data.get("totalPrice") or 0) - total) < 0.01


def order_in_list(result, order_id, status=None, user_name=None, quantity=None, total=None, address=None):
    data = result.get("data")
    if result.get("code") != 0 or not isinstance(data, list):
        return False
    for order in data:
        if order.get("id") != order_id:
            continue
        if status is not None and order.get("status") is not status:
            continue
        if user_name is not None and order.get("userName") != user_name:
            continue
        if address is not None and order.get("address") != address:
            continue
        if quantity is not None:
            items = order.get("items")
            if not isinstance(items, list) or not items:
                continue
            if not any(item.get("quantity") == quantity for item in items):
                continue
        if total is not None and abs((order.get("totalAmount") or 0) - total) >= 0.01:
            continue
        return True
    return False


def orders_sorted(result):
    data = result.get("data")
    if result.get("code") != 0 or not isinstance(data, list):
        return False
    for i in range(len(data) - 1):
        current, following = data[i], data[i + 1]
        if current.get("status") is True and following.get("status") is False:
            return False
        if current.get("status") == following.get("status") and current.get("orderTime", "") < following.get("orderTime", ""):
            return False
    return True


def register(client, name, address):
    return client.post("/user/register", {"name": name, "password": "pw123456", "address": address})


def login(client, name):
    return client.post("/user/login", {"name": name, "password": "pw123456"})


# ---------- 套件 ----------

def suite_user_independent(base):
    admin = Client(base)
    check(
        "user: admin/123456 登录，isAdmin=true",
        admin.post("/user/login", {"name": "admin", "password": "123456"}),
        lambda r: login_ok(r, "admin", True),
    )
    user = Client(base)
    name = unique("it_user")
    address = "addr_" + name
    check("user: 注册新用户", register(user, name, address), lambda r: r.get("code") == 0)
    check("user: 重复用户名 -> code=1", register(user, name, address), lambda r: r.get("code") == 1)
    check(
        "user: 错误密码 -> code=1",
        user.post("/user/login", {"name": name, "password": "wrong"}),
        lambda r: r.get("code") == 1,
    )
    check("user: 登录成功", login(user, name), lambda r: login_ok(r, name, False))
    check(
        "user: /user/getAddress",
        user.get("/user/getAddress"),
        lambda r: r.get("code") == 0 and r.get("data") == address,
    )
    check("user: 退出登录", user.post("/user/logout"), lambda r: r.get("code") == 0)
    check(
        "user: 退出后 /user/getAddress -> 401",
        user.get("/user/getAddress"),
        lambda r: r.get("code") == 401,
    )
    check_page(base, "/login.html")
    check_page(base, "/register.html")


def suite_good_independent(base):
    anon = Client(base)
    check("good: /good/list（≥12 个，按上架时间降序）", anon.get("/good/list"), goods_ok)
    check(
        "good: 未登录 /admin/good/list -> 401",
        anon.get("/admin/good/list"),
        lambda r: r.get("code") == 401,
    )
    check_page(base, "/images/g01.jpg")


def suite_cart_independent(base):
    anon = Client(base)
    check(
        "cart: 未登录 /cart/add -> 401",
        anon.post("/cart/add", {"goodId": "1", "name": "x", "quantity": "1"}),
        lambda r: r.get("code") == 401,
    )
    check(
        "cart: 未登录 /cart/list -> 401",
        anon.get("/cart/list"),
        lambda r: r.get("code") == 401,
    )


def suite_order_independent(base):
    anon = Client(base)
    check("order: 未登录 /order/add -> 401", anon.post("/order/add"), lambda r: r.get("code") == 401)
    check("order: 未登录 /order/list -> 401", anon.get("/order/list"), lambda r: r.get("code") == 401)
    check(
        "order: 未登录 /admin/order/deliver -> 401",
        anon.post("/admin/order/deliver", {"orderId": "1"}),
        lambda r: r.get("code") == 401,
    )


def suite_user_query(base):
    anon = Client(base)
    check("user: 未登录 /user/query -> login=false", anon.get("/user/query"), query_logged_out)

    good = first_good(Client(base).get("/good/list"))
    if good is None:
        print("      skip: /good/list 不可用")
        return
    good_id = good.get("id")

    user = Client(base)
    name = unique("it_query")
    address = "addr_" + name
    check("user: 注册（query 套件）", register(user, name, address), lambda r: r.get("code") == 0)
    check("user: 登录（query 套件）", login(user, name), lambda r: login_ok(r, name, False))
    check(
        "cart: 加购 2 件（query 套件）",
        user.post("/cart/add", {"goodId": good_id, "name": good.get("name"), "quantity": "2"}),
        lambda r: r.get("code") == 0 and (r.get("data") or {}).get("cartCount") == 2,
    )
    check(
        "user: 已登录 /user/query 返回登录名 + 购物车数据",
        user.get("/user/query"),
        lambda r: query_logged_in(r, name, 2, good_id),
    )
    check("user: 退出（query 套件）", user.post("/user/logout"), lambda r: r.get("code") == 0)
    check(
        "cart: 退出后 /cart/list -> 401",
        user.get("/cart/list"),
        lambda r: r.get("code") == 401,
    )
    check("user: 重新登录（query 套件）", login(user, name), lambda r: r.get("code") == 0)
    check(
        "cart: 退出后购物车为空",
        user.get("/cart/list"),
        lambda r: r.get("code") == 0
        and (r.get("data") or {}).get("cartCount") == 0
        and len(((r.get("data") or {}).get("items") or [])) == 0,
    )


def suite_good_admin(base):
    admin = Client(base)
    check(
        "admin: 登录（good 套件）",
        admin.post("/user/login", {"name": "admin", "password": "123456"}),
        lambda r: login_ok(r, "admin", True),
    )
    check("good: /admin/good/list", admin.get("/admin/good/list"), goods_ok)
    name = unique("it_good")
    result = admin.post(
        "/admin/good/add",
        {"name": name, "price": "12.34", "pictureUrl": "/images/g01.jpg"},
    )
    check(
        "good: /admin/good/add",
        result,
        lambda r: r.get("code") == 0 and isinstance((r.get("data") or {}).get("id"), int),
    )
    new_id = (result.get("data") or {}).get("id")
    check(
        "good: 新商品出现在 /admin/good/list",
        admin.get("/admin/good/list"),
        lambda r: contains_good(r, name=name) and contains_good(r, good_id=new_id),
    )
    anon = Client(base)
    check(
        "good: 新商品出现在 /good/list",
        anon.get("/good/list"),
        lambda r: contains_good(r, name=name),
    )
    other = Client(base)
    other_name = unique("it_nonadmin")
    other_address = "addr_" + other_name
    register(other, other_name, other_address)
    login(other, other_name)
    check(
        "good: 普通用户访问 /admin/good/list -> 403",
        other.get("/admin/good/list"),
        lambda r: r.get("code") == 403,
    )


def suite_cart_flow(base):
    good = first_good(Client(base).get("/good/list"))
    if good is None:
        print("      skip: /good/list 不可用")
        return
    good_id = good.get("id")
    price = float(good.get("price") or 0)

    user = Client(base)
    name = unique("it_cart")
    address = "addr_" + name
    check("cart: 注册（cart 套件）", register(user, name, address), lambda r: r.get("code") == 0)
    check("cart: 登录（cart 套件）", login(user, name), lambda r: login_ok(r, name, False))
    check(
        "cart: 加购 2 件 -> cartCount=2",
        user.post("/cart/add", {"goodId": good_id, "name": good.get("name"), "quantity": "2"}),
        lambda r: r.get("code") == 0 and (r.get("data") or {}).get("cartCount") == 2,
    )
    check(
        "cart: 再加 1 件 -> cartCount=3",
        user.post("/cart/add", {"goodId": good_id, "name": good.get("name"), "quantity": "1"}),
        lambda r: r.get("code") == 0 and (r.get("data") or {}).get("cartCount") == 3,
    )
    check(
        "cart: /cart/list 数量与总价",
        user.get("/cart/list"),
        lambda r: cart_ok(r, good_id, 3, price * 3),
    )
    check(
        "cart: /user/getAddress",
        user.get("/user/getAddress"),
        lambda r: r.get("code") == 0 and r.get("data") == address,
    )


def suite_order_flow(base):
    good = first_good(Client(base).get("/good/list"))
    if good is None:
        print("      skip: /good/list 不可用")
        return
    good_id = good.get("id")
    price = float(good.get("price") or 0)

    user = Client(base)
    name = unique("it_order")
    address = "addr_" + name
    check("order: 注册（order 套件）", register(user, name, address), lambda r: r.get("code") == 0)
    check("order: 登录（order 套件）", login(user, name), lambda r: login_ok(r, name, False))
    check(
        "order: 加购 2 件",
        user.post("/cart/add", {"goodId": good_id, "name": good.get("name"), "quantity": "2"}),
        lambda r: r.get("code") == 0 and (r.get("data") or {}).get("cartCount") == 2,
    )
    result = user.post("/order/add")
    if not check(
        "order: /order/add",
        result,
        lambda r: r.get("code") == 0 and isinstance((r.get("data") or {}).get("orderId"), int),
    ):
        return
    order_id = result["data"]["orderId"]
    check(
        "order: 下单后购物车清空",
        user.get("/cart/list"),
        lambda r: r.get("code") == 0
        and (r.get("data") or {}).get("cartCount") == 0
        and len(((r.get("data") or {}).get("items") or [])) == 0,
    )
    check(
        "order: /order/list 含新订单、总额与地址",
        user.get("/order/list"),
        lambda r: order_in_list(
            r, order_id, status=False, quantity=2, total=price * 2, address=address
        ),
    )
    check(
        "order: 普通用户访问 /admin/order/list -> 403",
        user.get("/admin/order/list"),
        lambda r: r.get("code") == 403,
    )

    admin = Client(base)
    check(
        "admin: 登录（order 套件）",
        admin.post("/user/login", {"name": "admin", "password": "123456"}),
        lambda r: login_ok(r, "admin", True),
    )
    check(
        "order: /admin/order/list 含 userName 与本单",
        admin.get("/admin/order/list"),
        lambda r: order_in_list(
            r, order_id, status=False, user_name=name, quantity=2, total=price * 2
        ),
    )
    check(
        "order: /admin/order/deliver",
        admin.post("/admin/order/deliver", {"orderId": order_id}),
        lambda r: r.get("code") == 0,
    )
    check(
        "order: 重复发货仍成功",
        admin.post("/admin/order/deliver", {"orderId": order_id}),
        lambda r: r.get("code") == 0,
    )
    check(
        "order: 发货后为已发货，后台排序正确",
        admin.get("/admin/order/list"),
        lambda r: order_in_list(r, order_id, status=True) and orders_sorted(r),
    )


def suite_pages(base):
    for path in (
        "/index.html",
        "/login.html",
        "/register.html",
        "/cart.html",
        "/order.html",
        "/admin/order.html",
        "/admin/good.html",
        "/admin/good_add.html",
    ):
        check_page(base, path)


def suite_full(base):
    for runner in (
        suite_user_independent,
        suite_user_query,
        suite_good_independent,
        suite_good_admin,
        suite_cart_independent,
        suite_cart_flow,
        suite_order_independent,
        suite_order_flow,
        suite_pages,
    ):
        print("\n-- " + runner.__name__)
        runner(base)


SUITES = {
    "full": suite_full,
    "user-independent": suite_user_independent,
    "user-query": suite_user_query,
    "good-independent": suite_good_independent,
    "good-admin": suite_good_admin,
    "cart-independent": suite_cart_independent,
    "cart-flow": suite_cart_flow,
    "order-independent": suite_order_independent,
    "order-flow": suite_order_flow,
    "pages": suite_pages,
}


def main():
    parser = argparse.ArgumentParser(description="绒途宠物用品商城跨平台验收脚本")
    parser.add_argument("suite", nargs="?", default="full", choices=list(SUITES))
    parser.add_argument("--base", default=os.environ.get("BASE", "http://127.0.0.1:8080"))
    args = parser.parse_args()
    base = args.base.rstrip("/")

    print("== 绒途宠物用品商城验收：%s（suite=%s）" % (base, args.suite))
    SUITES[args.suite](base)
    print("\n== 结果：PASS=%d FAIL=%d" % (PASS, FAIL))
    return 0 if FAIL == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
