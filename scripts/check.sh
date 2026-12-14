#!/usr/bin/env bash
# 优选商城端到端验收（需要服务已启动，数据库已执行 schema.sql + seed.sql）。
# 用法：bash scripts/check.sh          # 默认 http://127.0.0.1:8080
#       BASE=http://127.0.0.1:8080 bash scripts/check.sh
set -u

BASE="${BASE:-http://127.0.0.1:8080}"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

PASS=0
FAIL=0

JAR_USER="$TMP/user.jar"
JAR_ADMIN="$TMP/admin.jar"
JAR_ANON="$TMP/anon.jar"

get() {
  curl -sS -b "$2" -c "$2" "$BASE$1"
}

post() {
  local path="$1" jar="$2"
  shift 2
  curl -sS -b "$jar" -c "$jar" -X POST "$@" "$BASE$path"
}

check() {
  local desc="$1" json="$2" expr="$3"
  if printf '%s' "$json" | python3 -c "import sys,json;r=json.load(sys.stdin);assert ($expr), r" >/dev/null 2>&1; then
    printf 'PASS  %s\n' "$desc"
    PASS=$((PASS + 1))
  else
    printf 'FAIL  %s\n' "$desc"
    printf '      %s\n' "$json"
    FAIL=$((FAIL + 1))
  fi
}

jget() {
  printf '%s' "$1" | python3 -c "import sys,json;r=json.load(sys.stdin);print($2)"
}

page_ok() {
  local path="$1"
  local code
  code=$(curl -s -o /dev/null -w '%{http_code}' "$BASE$path")
  if [ "$code" = "200" ]; then
    printf 'PASS  页面 %s 可访问\n' "$path"
    PASS=$((PASS + 1))
  else
    printf 'FAIL  页面 %s 返回 %s\n' "$path" "$code"
    FAIL=$((FAIL + 1))
  fi
}

echo "== 优选商城验收：$BASE"
echo

# ---------- 商品列表 ----------
r=$(get /good/list "$JAR_ANON")
check "商品列表 /good/list（≥12 个，按上架时间降序）" "$r" \
  'r["code"]==0 and len(r["data"])>=12 and all(r["data"][i]["releaseTime"]>=r["data"][i+1]["releaseTime"] for i in range(len(r["data"])-1))'
GOOD_ID=$(jget "$r" 'r["data"][0]["id"]')
GOOD_PRICE=$(jget "$r" 'r["data"][0]["price"]')
if [ -z "$GOOD_ID" ] || [ -z "$GOOD_PRICE" ]; then
  echo "无法从 /good/list 取到商品，终止。"
  exit 1
fi

# ---------- 未登录 ----------
r=$(get /cart/list "$JAR_ANON")
check "未登录 /cart/list → 401" "$r" 'r["code"]==401'
r=$(post /cart/add "$JAR_ANON" --data-urlencode "goodId=$GOOD_ID" --data-urlencode "name=x" --data-urlencode "quantity=1")
check "未登录 /cart/add → 401" "$r" 'r["code"]==401'
r=$(post /order/add "$JAR_ANON")
check "未登录 /order/add → 401" "$r" 'r["code"]==401'

# ---------- 注册 / 登录 ----------
NAME="it_$(date +%s)"
ADDR="测试地址_$NAME"
r=$(post /user/register "$JAR_USER" --data-urlencode "name=$NAME" --data-urlencode "password=pw123456" --data-urlencode "address=$ADDR")
check "注册新用户" "$r" 'r["code"]==0'
r=$(post /user/register "$JAR_USER" --data-urlencode "name=$NAME" --data-urlencode "password=pw123456" --data-urlencode "address=$ADDR")
check "重复用户名注册 → code=1" "$r" 'r["code"]==1'
r=$(post /user/login "$JAR_USER" --data-urlencode "name=$NAME" --data-urlencode "password=wrong")
check "错误密码登录 → code=1" "$r" 'r["code"]==1'
r=$(post /user/login "$JAR_USER" --data-urlencode "name=$NAME" --data-urlencode "password=pw123456")
check "普通用户登录" "$r" 'r["code"]==0 and r["data"]["isAdmin"] is False'
r=$(get /user/query "$JAR_USER")
check "查询登录态（含登录名）" "$r" 'r["code"]==0 and r["data"]["login"] is True and r["data"]["name"]=="'"$NAME"'"'

# ---------- 购物车 ----------
r=$(post /cart/add "$JAR_USER" --data-urlencode "goodId=$GOOD_ID" --data-urlencode "name=x" --data-urlencode "quantity=2")
check "加入购物车 2 件 → cartCount=2" "$r" 'r["code"]==0 and r["data"]["cartCount"]==2'
r=$(post /cart/add "$JAR_USER" --data-urlencode "goodId=$GOOD_ID" --data-urlencode "name=x" --data-urlencode "quantity=1")
check "同商品再次加购 → cartCount=3" "$r" 'r["code"]==0 and r["data"]["cartCount"]==3'
r=$(get /cart/list "$JAR_USER")
check "购物车列表（1 项、数量 3、总额=单价*3）" "$r" \
  'r["code"]==0 and len(r["data"]["items"])==1 and r["data"]["items"][0]["quantity"]==3 and abs(r["data"]["totalPrice"]-float("'"$GOOD_PRICE"'")*3)<0.01'
r=$(get /user/getAddress "$JAR_USER")
check "获取收货地址" "$r" 'r["code"]==0 and r["data"]=="'"$ADDR"'"'

# ---------- 下单 ----------
r=$(post /order/add "$JAR_USER")
check "提交订单" "$r" 'r["code"]==0 and isinstance(r["data"]["orderId"], int)'
ORDER_ID=$(jget "$r" 'r["data"]["orderId"]')
r=$(get /cart/list "$JAR_USER")
check "下单后购物车清空" "$r" 'r["code"]==0 and r["data"]["cartCount"]==0 and len(r["data"]["items"])==0'
r=$(get /order/list "$JAR_USER")
check "我的订单（含商品明细与状态）" "$r" \
  'r["code"]==0 and any(o["id"]==int("'"$ORDER_ID"'") and o["status"] is False and len(o["items"])==1 and o["items"][0]["quantity"]==3 and abs(o["totalAmount"]-float("'"$GOOD_PRICE"'")*3)<0.01 for o in r["data"])'
r=$(get /admin/order/list "$JAR_USER")
check "普通用户访问后台订单列表 → 403" "$r" 'r["code"]==403'

# ---------- 管理员 ----------
r=$(post /user/login "$JAR_ADMIN" --data-urlencode "name=admin" --data-urlencode "password=123456")
check "管理员登录（admin/123456）" "$r" 'r["code"]==0 and r["data"]["isAdmin"] is True'
r=$(get /admin/order/list "$JAR_ADMIN")
check "后台订单列表（含 userName、本单未发货）" "$r" \
  'r["code"]==0 and any(o["id"]==int("'"$ORDER_ID"'") and o.get("userName")=="'"$NAME"'" and o["status"] is False for o in r["data"])'
r=$(post /admin/order/deliver "$JAR_ADMIN" --data-urlencode "orderId=$ORDER_ID")
check "发货" "$r" 'r["code"]==0'
r=$(post /admin/order/deliver "$JAR_ADMIN" --data-urlencode "orderId=$ORDER_ID")
check "重复发货幂等" "$r" 'r["code"]==0'
r=$(get /admin/order/list "$JAR_ADMIN")
check "发货后状态为已发货且未发货排在前面" "$r" \
  'r["code"]==0 and any(o["id"]==int("'"$ORDER_ID"'") and o["status"] is True for o in r["data"]) and all(r["data"][i]["status"]<=r["data"][i+1]["status"] for i in range(len(r["data"])-1))'

# ---------- 上架商品 ----------
GN="测试商品_$(date +%s)"
r=$(post /admin/good/add "$JAR_ADMIN" --data-urlencode "name=$GN" --data-urlencode "price=12.34" --data-urlencode "pictureUrl=/images/g01.jpg")
check "上架新商品" "$r" 'r["code"]==0 and isinstance(r["data"]["id"], int)'
NEW_GOOD_ID=$(jget "$r" 'r["data"]["id"]')
r=$(get /admin/good/list "$JAR_ADMIN")
check "后台商品列表包含新商品" "$r" 'r["code"]==0 and any(g["id"]==int("'"$NEW_GOOD_ID"'") and g["name"]=="'"$GN"'" for g in r["data"])'
r=$(get /good/list "$JAR_ANON")
check "前台商品列表包含新商品" "$r" 'r["code"]==0 and any(g["id"]==int("'"$NEW_GOOD_ID"'") and g["name"]=="'"$GN"'" for g in r["data"])'

# ---------- 退出 ----------
r=$(post /user/logout "$JAR_USER")
check "用户退出" "$r" 'r["code"]==0'
r=$(get /user/query "$JAR_USER")
check "退出后查询为未登录" "$r" 'r["code"]==0 and r["data"]["login"] is False'
r=$(post /admin/user/logout "$JAR_ADMIN")
check "管理员退出" "$r" 'r["code"]==0'

# ---------- 静态页面 ----------
for page in /index.html /login.html /register.html /cart.html /order.html /admin/order.html /admin/good.html /admin/good_add.html; do
  page_ok "$page"
done

echo
echo "== 结果：PASS=$PASS FAIL=$FAIL"
if [ "$FAIL" -eq 0 ]; then
  exit 0
fi
exit 1
