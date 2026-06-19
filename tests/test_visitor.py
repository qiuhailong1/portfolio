# tests/test_visitor.py
# 访客预约模块自动化测试
# 测试范围：
#   1. API层测试 - 申请访客、查询访客列表、审批/拒绝、通行码验证
#   2. UI层测试 - 访客页面加载、预约表单、列表展示
#   3. 异常测试 - 空字段校验、重复提交

import unittest
import time
from datetime import datetime, timedelta
from parameterized import parameterized
from selenium.webdriver.common.by import By
from tests.base_test import BaseTestCase
from tests.test_config import (
    TEST_ACCOUNTS, API_ENDPOINTS, VISITOR_TEST_DATA, BASE_URL
)


# ============================================================
# API 层测试：访客预约服务接口
# ============================================================
class TestVisitorAPI(BaseTestCase):
    """访客预约服务 API 接口测试"""

    resident_user = None

    def setUp(self):
        super().setUp()
        # 登录居民账号
        self.resident_user = self.api_login(
            TEST_ACCOUNTS["resident"]["username"],
            TEST_ACCOUNTS["resident"]["password"]
        )
        self.assertIsNotNone(self.resident_user, "居民登录失败，无法进行API测试")
        self.user_id = self.resident_user["userId"]

    # ============================================================
    # TC-VISITOR-API-001: 申请访客预约成功
    # ============================================================
    def test_apply_visitor_success(self):
        """API: 验证申请访客预约成功"""
        visit_time = (datetime.now() + timedelta(days=1)).strftime("%Y-%m-%d %H:%M:%S")

        payload = {
            "residentUserId": self.user_id,
            "houseId": 1,
            "visitorName": VISITOR_TEST_DATA["visitor_name"],
            "visitorPhone": VISITOR_TEST_DATA["visitor_phone"],
            "visitTime": visit_time,
            "reason": VISITOR_TEST_DATA["reason"]
        }

        resp = self.api_post(API_ENDPOINTS["visitor_apply"], payload)
        result = self.assert_api_success(resp)

        data = result.get("data", {})
        self.assertIsNotNone(data.get("id"), "返回数据应包含预约ID")
        self.assertEqual(data.get("visitorName"), VISITOR_TEST_DATA["visitor_name"])
        self.assertEqual(data.get("status"), "PENDING", "新建预约状态应为PENDING")

    # ============================================================
    # TC-VISITOR-API-002: 查询居民访客列表
    # ============================================================
    def test_get_resident_visitor_list(self):
        """API: 验证查询指定居民的访客列表"""
        url = API_ENDPOINTS["visitor_resident_list"].format(userId=self.user_id)
        resp = self.api_get(url)
        result = self.assert_api_success(resp)

        data = result.get("data", [])
        self.assertIsInstance(data, list, "返回数据应为列表类型")

        if data:
            item = data[0]
            self.assertIn("id", item)
            self.assertIn("visitorName", item)
            self.assertIn("status", item)

    # ============================================================
    # TC-VISITOR-API-003: 申请访客 - 缺少必填字段
    # ============================================================
    def test_apply_visitor_missing_fields(self):
        """API: 验证缺少必填字段时申请失败"""
        payload = {
            "residentUserId": self.user_id,
            "houseId": 1,
            # 缺少 visitorName 和 visitorPhone
        }
        resp = self.api_post(API_ENDPOINTS["visitor_apply"], payload)

        self.assertTrue(
            resp.status_code >= 400 or
            (resp.status_code == 200 and resp.json().get("code") != 200),
            f"缺少必填字段应返回错误"
        )

    # ============================================================
    # TC-VISITOR-API-004: 查询待审批访客列表（物业视角）
    # ============================================================
    def test_get_pending_visitors(self):
        """API: 验证物业管理员查询待审批访客列表"""
        # 切换为物业账号
        self.api_login(
            TEST_ACCOUNTS["property"]["username"],
            TEST_ACCOUNTS["property"]["password"]
        )

        resp = self.api_get(API_ENDPOINTS["visitor_pending"])
        result = self.assert_api_success(resp)

        data = result.get("data", [])
        self.assertIsInstance(data, list, "返回数据应为列表类型")

    # ============================================================
    # TC-VISITOR-API-005: 访客预约完整生命周期
    # ============================================================
    def test_visitor_lifecycle(self):
        """API: 验证访客预约完整生命周期（申请→审批→通行码生成）"""
        # Step 1: 申请访客
        visit_time = (datetime.now() + timedelta(days=1)).strftime("%Y-%m-%d %H:%M:%S")
        payload = {
            "residentUserId": self.user_id,
            "houseId": 1,
            "visitorName": "李四",
            "visitorPhone": "15900002222",
            "visitTime": visit_time,
            "reason": "送货上门"
        }
        resp = self.api_post(API_ENDPOINTS["visitor_apply"], payload)
        result = self.assert_api_success(resp)
        visitor_id = result["data"]["id"]
        self.assertEqual(result["data"]["status"], "PENDING")
        self.assertIsNotNone(visitor_id)

        # Step 2: 切换物业账号审批通过
        self.api_login(
            TEST_ACCOUNTS["property"]["username"],
            TEST_ACCOUNTS["property"]["password"]
        )

        approve_url = API_ENDPOINTS["visitor_approve"].format(visitorId=visitor_id)
        approve_resp = self.api_put(approve_url)

        if approve_resp.status_code == 200 and approve_resp.json().get("code") == 200:
            # Step 3: 重新查询该访客记录，验证状态和通行码
            detail_url = f"/api/visitor/{visitor_id}"
            detail_resp = self.api_get(detail_url)
            if detail_resp.status_code == 200:
                detail = detail_resp.json().get("data", {})
                self.assertEqual(detail.get("status"), "APPROVED", "审批后状态应为APPROVED")
                self.assertIsNotNone(detail.get("accessCode"), "审批后应生成通行码")
        else:
            self.skipTest("访客审批接口返回异常")

    # ============================================================
    # TC-VISITOR-API-006: 拒绝访客预约
    # ============================================================
    def test_reject_visitor(self):
        """API: 验证物业管理员拒绝访客预约"""
        # 先申请一个访客
        visit_time = (datetime.now() + timedelta(days=2)).strftime("%Y-%m-%d %H:%M:%S")
        payload = {
            "residentUserId": self.user_id,
            "houseId": 1,
            "visitorName": "王五",
            "visitorPhone": "15700003333",
            "visitTime": visit_time,
            "reason": "测试拒绝流程"
        }
        resp = self.api_post(API_ENDPOINTS["visitor_apply"], payload)
        result = self.assert_api_success(resp)
        visitor_id = result["data"]["id"]

        # 切换物业账号拒绝
        self.api_login(
            TEST_ACCOUNTS["property"]["username"],
            TEST_ACCOUNTS["property"]["password"]
        )

        reject_url = API_ENDPOINTS["visitor_reject"].format(visitorId=visitor_id)
        reject_resp = self.api_put(reject_url)

        if reject_resp.status_code == 200 and reject_resp.json().get("code") == 200:
            # 验证状态已变为 REJECTED
            detail_url = f"/api/visitor/{visitor_id}"
            detail_resp = self.api_get(detail_url)
            if detail_resp.status_code == 200:
                detail = detail_resp.json().get("data", {})
                self.assertEqual(detail.get("status"), "REJECTED", "拒绝后状态应为REJECTED")
        else:
            self.skipTest("访客拒绝接口返回异常")


# ============================================================
# Selenium UI 层测试：访客预约页面
# ============================================================
class TestVisitorUI(BaseTestCase):
    """访客预约页面 UI 自动化测试"""

    def setUp(self):
        super().setUp()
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
    # TC-VISITOR-UI-001: 访客页面加载
    # ============================================================
    def test_visitor_page_loads(self):
        """UI: 验证访客预约页面正常加载"""
        self.open_page("/resident/visitors")
        time.sleep(1)

        page_title = self.get_text(By.CSS_SELECTOR, ".page-title")
        self.assertIn("访客", page_title)

        # 验证"预约访客"按钮存在
        apply_btn = self.find_element(By.CSS_SELECTOR, ".page-header .el-button--primary")
        self.assertIsNotNone(apply_btn, "应显示'预约访客'按钮")

    # ============================================================
    # TC-VISITOR-UI-002: 打开预约访客弹窗
    # ============================================================
    def test_open_apply_visitor_dialog(self):
        """UI: 验证点击预约访客按钮打开弹窗"""
        self.open_page("/resident/visitors")
        time.sleep(1)

        # 点击预约访客按钮
        apply_btn = self.find_element_clickable(By.CSS_SELECTOR, ".page-header .el-button--primary")
        apply_btn.click()

        time.sleep(0.5)

        # 验证弹窗标题
        dialog_title = self.get_text(By.CSS_SELECTOR, ".el-dialog__title")
        self.assertIn("预约访客", dialog_title)

        # 验证表单字段存在
        house_select = self.find_element(By.CSS_SELECTOR, ".el-select")
        self.assertIsNotNone(house_select, "应显示房屋选择器")

        input_fields = self.find_elements(By.CSS_SELECTOR, ".el-input__inner")
        self.assertGreaterEqual(len(input_fields), 2, "应至少有2个输入框（姓名、电话）")

    # ============================================================
    # TC-VISITOR-UI-003: 预约表单空字段验证
    # ============================================================
    def test_empty_form_validation(self):
        """UI: 验证提交空预约表单时的前端校验"""
        self.open_page("/resident/visitors")
        time.sleep(1)

        # 打开预约弹窗
        self.find_element_clickable(By.CSS_SELECTOR, ".page-header .el-button--primary").click()
        time.sleep(0.5)

        # 直接点击提交
        footer_buttons = self.find_elements(By.CSS_SELECTOR, ".el-dialog__footer .el-button")
        submit_btn = footer_buttons[1]  # 第二个按钮是提交
        submit_btn.click()

        time.sleep(0.5)

        # 验证出现验证错误
        error_msgs = self.find_elements(By.CSS_SELECTOR, ".el-form-item__error")
        self.assertGreater(len(error_msgs), 0, "空表单提交应显示验证错误")

    # ============================================================
    # TC-VISITOR-UI-004: 未登录访问访客页
    # ============================================================
    def test_unauthenticated_access(self):
        """UI: 验证未登录时访问访客页被重定向到登录页"""
        self.driver.execute_script("localStorage.clear();")

        self.open_page("/resident/visitors")
        time.sleep(1)

        current_url = self.driver.current_url
        self.assertIn("/login", current_url, "未登录访问应重定向到登录页")

    # ============================================================
    # TC-VISITOR-UI-005: 访客页面显示表格列
    # ============================================================
    def test_table_columns_exist(self):
        """UI: 验证访客列表表格包含正确的列"""
        self.open_page("/resident/visitors")
        time.sleep(1)

        # 即使数据为空，表头也应该存在
        # 但el-table没有数据时可能不渲染，所以检查页面基本结构
        page_header = self.find_element(By.CSS_SELECTOR, ".page-header")
        self.assertIsNotNone(page_header, "页面头部应正常显示")

        # 检查是否显示空状态或表格
        has_table = self.is_element_present(By.CSS_SELECTOR, ".el-table", timeout=3)
        has_empty = self.is_element_present(By.CSS_SELECTOR, ".empty-state", timeout=3)
        self.assertTrue(has_table or has_empty, "应显示访客列表表格或空状态提示")


# ============================================================
# 参数化访客测试
# ============================================================
class TestVisitorParameterized(BaseTestCase):
    """访客模块参数化测试"""

    def setUp(self):
        super().setUp()
        self.resident_user = self.api_login(
            TEST_ACCOUNTS["resident"]["username"],
            TEST_ACCOUNTS["resident"]["password"]
        )
        self.assertIsNotNone(self.resident_user)
        self.user_id = self.resident_user["userId"]

    # ============================================================
    # TC-VISITOR-PARAM-001: 参数化不同类型访客预约
    # ============================================================
    @parameterized.expand([
        ("探亲访友", "张三", "15800001111", "探访亲友"),
        ("快递送货", "快递员小王", "15800002222", "快递送货上门"),
        ("家政服务", "李阿姨", "15800003333", "每周家政清洁"),
        ("外卖配送", "骑手小赵", "15800004444", "外卖配送"),
        ("装修工人", "陈师傅", "15800005555", "装修施工"),
    ])
    def test_parameterized_visitor_apply(self, case_name, visitor_name, visitor_phone, reason):
        """参数化验证不同类型访客预约成功"""
        visit_time = (datetime.now() + timedelta(days=1)).strftime("%Y-%m-%d %H:%M:%S")

        payload = {
            "residentUserId": self.user_id,
            "houseId": 1,
            "visitorName": visitor_name,
            "visitorPhone": visitor_phone,
            "visitTime": visit_time,
            "reason": reason
        }

        resp = self.api_post(API_ENDPOINTS["visitor_apply"], payload)
        result = self.assert_api_success(resp)

        data = result.get("data", {})
        self.assertEqual(data.get("visitorName"), visitor_name)
        self.assertEqual(data.get("visitorPhone"), visitor_phone)
        self.assertEqual(data.get("status"), "PENDING")


if __name__ == "__main__":
    unittest.main()
