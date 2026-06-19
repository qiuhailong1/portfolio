# tests/test_config.py
# 自动化测试配置文件

import os

# ============================================================
# 基础配置
# ============================================================
BASE_URL = os.environ.get("TEST_BASE_URL", "http://localhost:5173")
API_BASE_URL = os.environ.get("TEST_API_URL", "http://localhost:8080")

# 浏览器配置
BROWSER = os.environ.get("TEST_BROWSER", "chrome")  # chrome / edge / firefox
HEADLESS = os.environ.get("TEST_HEADLESS", "false").lower() == "true"
IMPLICIT_WAIT = 10  # 隐式等待时间（秒）
PAGE_LOAD_TIMEOUT = 30  # 页面加载超时（秒）

# ============================================================
# 测试账号
# ============================================================
TEST_ACCOUNTS = {
    "resident": {
        "username": "resident1",
        "password": "resident123",
        "role": "RESIDENT",
        "real_name": "王住户",
    },
    "property": {
        "username": "admin",
        "password": "admin123",
        "role": "PROPERTY",
        "real_name": "管理员",
    },
    "repairman": {
        "username": "repairman1",
        "password": "admin123",
        "role": "PROPERTY",
        "real_name": "张师傅",
    },
}

# ============================================================
# API端点
# ============================================================
API_ENDPOINTS = {
    "login": "/api/auth/login",
    "repair_submit": "/api/repair/submit",
    "repair_user_list": "/api/repair/user/{userId}",
    "repair_all": "/api/repair/all",
    "repair_accept": "/api/repair/accept/{orderId}",
    "repair_complete": "/api/repair/complete/{orderId}",
    "visitor_apply": "/api/visitor/apply",
    "visitor_resident_list": "/api/visitor/resident/{userId}",
    "visitor_pending": "/api/visitor/pending",
    "visitor_approve": "/api/visitor/approve/{visitorId}",
    "visitor_reject": "/api/visitor/reject/{visitorId}",
    "announcement_list": "/api/announcement/list",
    "announcement_publish": "/api/announcement/publish",
}

# ============================================================
# 测试数据
# ============================================================
REPAIR_TEST_DATA = {
    "title": "水管漏水",
    "description": "厨房水龙头下方水管漏水，需要紧急维修",
}

VISITOR_TEST_DATA = {
    "visitor_name": "张三",
    "visitor_phone": "15800001111",
    "reason": "探访亲友",
}
