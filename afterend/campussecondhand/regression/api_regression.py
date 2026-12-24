import json, urllib.request, urllib.error

BASE = "http://localhost:8082"

def req(method, path, token=None, body=None):
    url = BASE + path
    data = json.dumps(body).encode() if body is not None else None
    r = urllib.request.Request(url, data=data, method=method)
    r.add_header("Content-Type", "application/json")
    if token:
        r.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(r, timeout=10) as resp:
            raw = resp.read().decode()
            return resp.status, json.loads(raw) if raw else {}
    except urllib.error.HTTPError as e:
        raw = e.read().decode()
        return e.code, json.loads(raw) if raw else {}
    except Exception as e:
        return -1, {"code": -999, "message": str(e)}

def login(username, password="123456"):
    st, b = req("POST", "/api/auth/login", body={"username": username, "password": password})
    return b.get("data", {}).get("token"), b

results = []
def check(name, cond, detail=""):
    results.append((name, cond, detail))
    print(("PASS" if cond else "FAIL"), name, "|", detail)

admin_t, _ = login("admin")
stu_t, _ = login("stu")
lin_t, _ = login("林晓雨")
chen_t, _ = login("陈志强")
li_t, _  = login("李沐宸")
zhou_t, _ = login("周浩然")
check("登录三角色取到token", all([admin_t, stu_t, chen_t, li_t]),
      f"admin={bool(admin_t)} stu={bool(stu_t)}")

# ---- 鉴权基线 ----
st, b = req("GET", "/api/products/my")
check("A1 无token受保护接口→401", b.get("code") == 401, f"code={b.get('code')}")
st, b = req("GET", "/api/products/my", token="bad.token.xyz")
check("A2 非法token→401", b.get("code") == 401, f"code={b.get('code')}")
st, b = req("GET", "/api/admin/stats", token=stu_t)
check("A3 普通用户访问后台→403", b.get("code") == 403, f"code={b.get('code')}")
st, b = req("GET", "/api/categories")
check("A4 分类列表匿名公开→200", b.get("code") == 200, f"code={b.get('code')}")

# ---- 修复1：分类写接口须管理员 ----
st, b = req("POST", "/api/categories", token=stu_t, body={"name": "hacker", "description": "x"})
check("F1a 普通用户建分类→403", b.get("code") == 403, f"code={b.get('code')} msg={b.get('message')}")
st, b = req("PUT", "/api/categories/1", token=stu_t, body={"name": "hacker"})
check("F1b 普通用户改分类→403", b.get("code") == 403, f"code={b.get('code')}")
st, b = req("DELETE", "/api/categories/1", token=stu_t)
check("F1c 普通用户删分类→403", b.get("code") == 403, f"code={b.get('code')}")

# admin 放行：建→改→删
st, b = req("POST", "/api/categories", token=admin_t, body={"name": "regtest", "description": "回归临时"})
check("F1d1 管理员建分类→200", b.get("code") == 200, f"code={b.get('code')}")
new_id = b.get("data", {}).get("id")
if new_id:
    st, b = req("PUT", f"/api/categories/{new_id}", token=admin_t, body={"name": "regtest2"})
    check("F1d2 管理员改分类→200", b.get("code") == 200, f"code={b.get('code')}")
    st, b = req("DELETE", f"/api/categories/{new_id}", token=admin_t)
    check("F1d3 管理员删分类→200", b.get("code") == 200, f"code={b.get('code')}")
else:
    check("F1d2 管理员改分类", False, "未拿到新分类id")
    check("F1d3 管理员删分类", False, "未拿到新分类id")

# ---- 修复2：消息已读归属校验 ----
# 消息1: sender2 receiver3；陈志强(4)既非收发方
st, b = req("PUT", "/api/messages/read/1", token=chen_t)
check("F2a 非收发方标记已读→403", b.get("code") == 403, f"code={b.get('code')} msg={b.get('message')}")
# stu(2) 是消息1 sender，放行
st, b = req("PUT", "/api/messages/read/1", token=stu_t)
check("F2b 收发方本人标记已读→200", b.get("code") == 200, f"code={b.get('code')}")
st, b = req("PUT", "/api/messages/read/9999", token=stu_t)
check("F2c 不存在消息→404", b.get("code") == 404, f"code={b.get('code')}")

# ---- 修复3：禁止购买自家商品 ----
# 李沐宸(5) 商品1归属5
st, b = req("POST", "/api/orders", token=li_t, body={"productId": 1})
check("F3a 买自家商品→400", b.get("code") == 400, f"code={b.get('code')} msg={b.get('message')}")

# ---- 修复4：对外用户信息不泄邮箱手机 ----
st, b = req("GET", "/api/user/user/3")
data = b.get("data") or {}
leak = ("email" in data) or ("phone" in data)
check("F4a 他人资料不含email/phone", (b.get("code") == 200) and (not leak),
      f"keys={list(data.keys())}")
st, b = req("GET", "/api/user/profile", token=stu_t)
pd = b.get("data") or {}
check("F4b 本人资料保留email/phone", ("email" in pd) and ("phone" in pd), f"keys={list(pd.keys())}")

print("\n==== 汇总 ====")
total = len(results); passed = sum(1 for _,c,_ in results if c)
print(f"通过 {passed}/{total}")
