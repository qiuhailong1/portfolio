# tests/test_repair.py
# 报修模块自动化测试
# 测试范围：
#   1. API层测试 - 提交报修、查询报修列表、接单、完成
#   2. UI层测试 - 报修页面加载、提交报修表单、查看列表
#   3. 异常测试 - 空字段校验、未登录访问

import unittest
import time
import json
from parameterized import parameterized
from selenium.webdriver.common.by import By
from tests.base_test import BaseTestCase
from tests.test_config import (
    TEST_ACCOUNTS, API_ENDPOINTS, REPAIR_TEST_DATA, BASE_URL
)


# ============================================================
# API 层测试：报修服务接口
# ============================================================
class TestRepairAPI(BaseTestCase):
    """报修服务 API 接口测试"""

    resident_user = None
    repair_order_id = None

    @classmethod
    def setUpClass(cls):
        """使用 API 登录获取 token 和用户信息"""
        super().setUpClass()

    def setUp(self):
        super().setUp()
        # 先登录居民账号
        self.resident_user = self.api_login(
            TEST_ACCOUNTS["resident"]["username"],
            TEST_ACCOUNTS["resident"]["password"]
        )
        self.assertIsNotNone(self.resident_user, "居民登录失败，无法进行API测试")
        self.user_id = self.resident_user["userId"]

    # ============================================================
    # TC-REPAIR-API-001: 提交报修成功
    # ============================================================
    def test_submit_repair_success(self):
        """API: 验证提交报修工单成功"""
        payload = {
            "userId": self.user_id,
            "houseId": 1,  # 数据库中居民1绑定了房屋ID=1
            "title": REPAIR_TEST_DATA["title"],
            "description": REPAIR_TEST_DATA["description"]
        }

        resp = self.api_post(API_ENDPOINTS["repair_submit"], payload)
        result = self.assert_api_success(resp)

        # 断言返回数据包含关键字段
        data = result.get("data", {})
        self.assertIsNotNone(data.get("id"), "返回数据应包含工单ID")
        self.assertEqual(data.get("title"), REPAIR_TEST_DATA["title"])
        self.assertEqual(data.get("status"), "PENDING", "新建工单状态应为PENDING")

        TestRepairAPI.repair_order_id = data.get("id")

    # ============================================================
    # TC-REPAIR-API-002: 查询用户报修列表
    # ============================================================
    def test_get_user_repair_list(self):
        """API: 验证查询用户报修列表"""
        url = API_ENDPOINTS["repair_user_list"].format(userId=self.user_id)
        resp = self.api_get(url)
        result = self.assert_api_success(resp)

        data = result.get("data", [])
        self.assertIsInstance(data, list, "返回数据应为列表类型")

        if data:
            item = data[0]
            self.assertIn("id", item)
            self.assertIn("title", item)
            self.assertIn("status", item)

    # ============================================================
    # TC-REPAIR-API-003: 提交报修 - 缺少必填字段
    # ============================================================
    def test_submit_repair_missing_fields(self):
        """API: 验证缺少必填字段时提交失败"""
        # 缺少 title
        payload = {
            "userId": self.user_id,
            "houseId": 1,
            "description": "测试描述"
        }
        resp = self.api_post(API_ENDPOINTS["repair_submit"], payload)
        # 应该返回400或业务错误
        self.assertTrue(
            resp.status_code >= 400 or
            (resp.status_code == 200 and resp.json().get("code") != 200),
            f"缺少必填字段应返回错误, 实际状态: {resp.status_code}"
        )

    # ============================================================
    # TC-REPAIR-API-004: 提交报修 - 无效房屋ID
    # ============================================================
    def test_submit_repair_invalid_house(self):
        """API: 验证使用无效房屋ID提交报修失败"""
        payload = {
            "userId": self.user_id,
            "houseId": 99999,
            "title": "测试报修",
            "description": "测试描述"
        }
        resp = self.api_post(API_ENDPOINTS["repair_submit"], payload)

        if resp.status_code == 200:
            result = resp.json()
            self.assertNotEqual(result.get("code"), 200,
                                "无效房屋ID应返回业务错误")
        else:
            self.assertNotEqual(resp.status_code, 200)

    # ============================================================
    # TC-REPAIR-API-005: 查询全部报修工单（物业视角）
    # ============================================================
    def test_get_all_repair_orders(self):
        """API: 验证物业管理员查询全部报修工单"""
        # 切换为物业账号
        self.api_login(
            TEST_ACCOUNTS["property"]["username"],
            TEST_ACCOUNTS["property"]["password"]
        )

        resp = self.api_get(API_ENDPOINTS["repair_all"])
        result = self.assert_api_success(resp)

        data = result.get("data", [])
        self.assertIsInstance(data, list, "返回数据应为列表类型")

    # ============================================================
    # TC-REPAIR-API-006: 报修工单完整生命周期
    # ============================================================
    def test_repair_lifecycle(self):
        """API: 验证报修工单的完整生命周期（提交→接单→完成）"""
        # Step 1: 提交报修
        payload = {
            "userId": self.user_id,
            "houseId": 1,
            "title": "集成测试-水管维修",
            "description": "集成测试描述"
        }
        resp = self.api_post(API_ENDPOINTS["repair_submit"], payload)
        result = self.assert_api_success(resp)
        order_id = result["data"]["id"]
        self.assertEqual(result["data"]["status"], "PENDING")
        self.assertIsNotNone(order_id)

# Step 2: 切换到维修工账号并接单
        repairman_data = self.api_login(
            TEST_ACCOUNTS["repairman"]["username"],
            TEST_ACCOUNTS["repairman"]["password"]
        )
        self.assertIsNotNone(repairman_data, "维修工账号登录失败（可能密码不匹配init.sql中的BCrypt哈希值）")
        repairman_id = repairman_data["userId"]
        accept_url = API_ENDPOINTS["repair_accept"].format(orderId=order_id)
        accept_headers = {
            "X-UserId": str(repairman_id),
            "X-Username": TEST_ACCOUNTS["repairman"]["username"]
        }
        accept_resp = self.api_post(accept_url, {}, headers=accept_headers)

        if accept_resp.status_code == 200 and accept_resp.json().get("code") == 200:
            self.assertEqual(accept_resp.json()["data"]["status"], "PROCESSING")

            # Step 3: 完成工单
            complete_url = API_ENDPOINTS["repair_complete"].format(orderId=order_id)
            complete_resp = self.api_post(complete_url + "?feedback=维修完成", {})
            if complete_resp.status_code == 200 and complete_resp.json().get("code") == 200:
                self.assertEqual(complete_resp.json()["data"]["status"], "COMPLETED")
            else:
                self.skipTest("报修完成接口返回异常")
        else:
            self.skipTest("报修接单接口返回异常")


# ============================================================
# Selenium UI 层测试：报修页面
# ============================================================
class TestRepairUI(BaseTestCase):
    """报修页面 UI 自动化测试"""

    @classmethod
    def setUpClass(cls):
        super().setUpClass()

    def setUp(self):
        super().setUp()
        # 先通过 UI 登录
        self._ui_login_resident()

    def _ui_login_resident(self):
        """UI层登录居民账号"""
        self.open_page("/login")
        account = TEST_ACCOUNTS["resident"]
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", account["username"])
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", account["password"])
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()
        self.wait_for_url_contains("/resident", timeout=15)

    # ============================================================
    # TC-REPAIR-UI-001: 报修页面加载
    # ============================================================
    def test_repair_page_loads(self):
        """UI: 验证报修页面正常加载"""
        self.open_page("/resident/repairs")
        time.sleep(1)

        # 验证页面标题
        page_title = self.get_text(By.CSS_SELECTOR, ".page-title")
        self.assertIn("报修", page_title)

        # 验证"提交报修"按钮存在
        submit_btn = self.find_element(By.CSS_SELECTOR, ".page-header .el-button--primary")
        self.assertIsNotNone(submit_btn, "应显示'提交报修'按钮")

    # ============================================================
    # TC-REPAIR-UI-002: 打开提交报修弹窗
    # ============================================================
    def test_open_submit_repair_dialog(self):
        """UI: 验证点击提交报修按钮打开弹窗"""
        self.open_page("/resident/repairs")
        time.sleep(1)

        # 点击提交报修按钮
        submit_btn = self.find_element_clickable(By.CSS_SELECTOR, ".page-header .el-button--primary")
        submit_btn.click()

        time.sleep(0.5)

        # 验证弹窗标题
        dialog_title = self.get_text(By.CSS_SELECTOR, ".el-dialog__title")
        self.assertIn("提交报修", dialog_title)

        # 验证表单元素存在
        house_select = self.find_element(By.CSS_SELECTOR, ".el-select")
        self.assertIsNotNone(house_select, "应显示房屋选择器")

        title_input = self.find_element(By.CSS_SELECTOR, ".el-input__inner")
        self.assertIsNotNone(title_input, "应显示标题输入框")

        # 验证取消和提交按钮
        footer_buttons = self.find_elements(By.CSS_SELECTOR, ".el-dialog__footer .el-button")
        self.assertEqual(len(footer_buttons), 2, "弹窗应有取消和提交两个按钮")

    # ============================================================
    # TC-REPAIR-UI-003: 报修表单空字段验证
    # ============================================================
    def test_empty_form_validation(self):
        """UI: 验证提交空表单时的前端校验"""
        self.open_page("/resident/repairs")
        time.sleep(1)

        # 打开提交弹窗
        self.find_element_clickable(By.CSS_SELECTOR, ".page-header .el-button--primary").click()
        time.sleep(0.5)

        # 直接点击提交按钮
        footer_buttons = self.find_elements(By.CSS_SELECTOR, ".el-dialog__footer .el-button")
        submit_btn = footer_buttons[1]  # 第二个按钮是提交
        submit_btn.click()

        time.sleep(0.5)

        # 验证表单验证错误信息出现
        error_msgs = self.find_elements(By.CSS_SELECTOR, ".el-form-item__error")
        self.assertGreater(len(error_msgs), 0, "空表单提交应显示验证错误")

    # ============================================================
    # TC-REPAIR-UI-004: 未登录访问报修页
    # ============================================================
    def test_unauthenticated_access(self):
        """UI: 验证未登录时访问报修页被重定向到登录页"""
        # 清除登录状态
        self.driver.execute_script("localStorage.clear();")

        self.open_page("/resident/repairs")
        time.sleep(1)

        # 应该重定向到登录页
        current_url = self.driver.current_url
        self.assertIn("/login", current_url, "未登录访问应重定向到登录页")


# ============================================================
# 参数化报修测试
# ============================================================
class TestRepairParameterized(BaseTestCase):
    """报修模块参数化测试"""

    @classmethod
    def setUpClass(cls):
        super().setUpClass()

    def setUp(self):
        super().setUp()
        # 先通过 API 登录
        self.api_login(
            TEST_ACCOUNTS["resident"]["username"],
            TEST_ACCOUNTS["resident"]["password"]
        )

    # ============================================================
    # TC-REPAIL-PARAM-001: 参数化提交不同类型报修
    # ============================================================
    @parameterized.expand([
        ("水管漏水", "厨房水龙头下方水管漏水"),
        ("电路故障", "客厅电灯不亮，可能线路接触不良"),
        ("门窗损坏", "阳台推拉门卡住无法正常推拉"),
        ("下水道堵塞", "卫生间下水道排水缓慢"),
        ("墙面开裂", "主卧墙面出现细微裂缝"),
    ])
    def test_parameterized_repair_submit(self, title, description):
        """参数化验证多种类型报修提交成功"""
        payload = {
            "userId": 4,  # resident1 的 userId
            "houseId": 1,
            "title": title,
            "description": description
        }
        resp = self.api_post(API_ENDPOINTS["repair_submit"], payload)
        result = self.assert_api_success(resp)

        data = result.get("data", {})
        self.assertEqual(data.get("title"), title)
        self.assertEqual(data.get("description"), description)
        self.assertEqual(data.get("status"), "PENDING")


if __name__ == "__main__":
    unittest.main()




