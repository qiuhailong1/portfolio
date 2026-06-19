# tests/test_login.py
# 登录模块自动化测试
# 测试范围：
#   1. 页面加载 - 验证登录页正常加载
#   2. 表单验证 - 验证空用户名/密码的表单校验
#   3. 正常登录 - 居民账号登录
#   4. 正常登录 - 物业账号登录
#   5. 异常登录 - 错误密码
#   6. 异常登录 - 不存在用户
#   7. 参数化测试 - 多组账号数据驱动

import unittest
import time
from parameterized import parameterized
from selenium.webdriver.common.by import By
from tests.base_test import BaseTestCase
from tests.test_config import TEST_ACCOUNTS


class TestLoginPage(BaseTestCase):
    """登录页面基础测试"""

    @classmethod
    def setUpClass(cls):
        super().setUpClass()

    def setUp(self):
        super().setUp()
        self.open_page("/login")

    # ============================================================
    # TC-LOGIN-001: 登录页面加载验证
    # ============================================================
    def test_page_loads_correctly(self):
        """验证登录页面正常加载，包含关键元素"""
        title_el = self.find_element(By.TAG_NAME, "h1")
        self.assertIn("社区生活服务平台", title_el.text)

        username_input = self.find_element(By.CSS_SELECTOR, "input[placeholder*='用户名']")
        self.assertIsNotNone(username_input)

        password_input = self.find_element(By.CSS_SELECTOR, "input[placeholder*='密码']")
        self.assertIsNotNone(password_input)

        login_btn = self.find_element(By.CSS_SELECTOR, "button")
        self.assertIsNotNone(login_btn)

        footer_text = self.get_text(By.CLASS_NAME, "login-footer")
        self.assertIn("测试账号", footer_text)

    # ============================================================
    # TC-LOGIN-002: 表单验证 - 空表单提交
    # ============================================================
    def test_empty_form_validation(self):
        """验证空表单提交时的前端校验"""
        login_btn = self.find_element_clickable(By.CSS_SELECTOR, ".login-button")
        login_btn.click()

        time.sleep(0.5)

        error_msgs = self.find_elements(By.CSS_SELECTOR, ".el-form-item__error")
        self.assertGreater(len(error_msgs), 0, "应该显示表单验证错误信息")

    # ============================================================
    # TC-LOGIN-003: 表单验证 - 仅输入用户名
    # ============================================================
    def test_username_only_validation(self):
        """验证只输入用户名不输入密码时的校验"""
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", "resident1")

        login_btn = self.find_element_clickable(By.CSS_SELECTOR, ".login-button")
        login_btn.click()

        time.sleep(0.5)

        error_msgs = self.find_elements(By.CSS_SELECTOR, ".el-form-item__error")
        password_errors = [msg for msg in error_msgs if "密码" in msg.text]
        self.assertGreater(len(password_errors), 0, "应该显示密码必填提示")


class TestLoginResident(BaseTestCase):
    """居民登录成功测试"""

    def setUp(self):
        super().setUp()
        self.open_page("/login")

    def tearDown(self):
        self.driver.execute_script("localStorage.clear();")
        super().tearDown()

    # ============================================================
    # TC-LOGIN-004: 居民账号登录成功
    # ============================================================
    def test_resident_login_success(self):
        """验证居民账号登录成功后跳转到居民首页"""
        account = TEST_ACCOUNTS["resident"]
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", account["username"])
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", account["password"])
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        self.wait_for_url_contains("/resident", timeout=15)

        current_url = self.driver.current_url
        self.assertIn("/resident", current_url, f"登录后应跳转到居民首页, 实际URL: {current_url}")

        self.assertTrue(
            self.is_element_present(By.CSS_SELECTOR, ".el-menu", timeout=5),
            "登录后应显示侧边导航菜单"
        )

    # ============================================================
    # TC-LOGIN-005: 登录后可以访问报修页面
    # ============================================================
    def test_navigate_to_repairs_after_login(self):
        """验证登录后可以正常导航到报修页面"""
        account = TEST_ACCOUNTS["resident"]
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", account["username"])
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", account["password"])
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        self.wait_for_url_contains("/resident", timeout=15)

        self.open_page("/resident/repairs")
        time.sleep(1)

        page_title = self.get_text(By.CSS_SELECTOR, ".page-title")
        self.assertIn("报修", page_title)

    # ============================================================
    # TC-LOGIN-006: 登录后可以访问访客页面
    # ============================================================
    def test_navigate_to_visitors_after_login(self):
        """验证登录后可以正常导航到访客预约页面"""
        account = TEST_ACCOUNTS["resident"]
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", account["username"])
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", account["password"])
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        self.wait_for_url_contains("/resident", timeout=15)

        self.open_page("/resident/visitors")
        time.sleep(1)

        page_title = self.get_text(By.CSS_SELECTOR, ".page-title")
        self.assertIn("访客", page_title)


class TestLoginProperty(BaseTestCase):
    """物业账号登录测试"""

    def setUp(self):
        super().setUp()
        self.open_page("/login")

    def tearDown(self):
        self.driver.execute_script("localStorage.clear();")
        super().tearDown()

    # ============================================================
    # TC-LOGIN-007: 物业管理员账号登录成功
    # ============================================================
    def test_property_admin_login_success(self):
        """验证物业管理员账号登录成功后跳转到物业首页"""
        account = TEST_ACCOUNTS["property"]
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", account["username"])
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", account["password"])
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        self.wait_for_url_contains("/property", timeout=15)

        current_url = self.driver.current_url
        self.assertIn("/property", current_url, f"物业账号应跳转到物业首页, 实际URL: {current_url}")


class TestLoginFailure(BaseTestCase):
    """登录异常场景测试"""

    def setUp(self):
        super().setUp()
        self.open_page("/login")

    # ============================================================
    # TC-LOGIN-008: 密码错误
    # ============================================================
    def test_wrong_password(self):
        """验证密码错误时显示错误提示"""
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", "resident1")
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", "wrongpassword")
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        time.sleep(1.5)

        error_alert = self.is_element_present(By.CSS_SELECTOR, ".el-alert--error", timeout=5)
        self.assertTrue(error_alert, "密码错误时应显示错误提示")

        current_url = self.driver.current_url
        self.assertIn("/login", current_url, "密码错误时不应跳转")

    # ============================================================
    # TC-LOGIN-009: 不存在的用户
    # ============================================================
    def test_nonexistent_user(self):
        """验证不存在的用户登录失败"""
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", "nonexistent")
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", "somepass123")
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        time.sleep(1.5)

        error_alert = self.is_element_present(By.CSS_SELECTOR, ".el-alert--error", timeout=5)
        self.assertTrue(error_alert, "不存在用户应显示错误提示")


class TestLoginParameterized(BaseTestCase):
    """
    参数化登录测试 —— 多组数据驱动
    使用 parameterized 库实现数据驱动测试
    """

    def setUp(self):
        super().setUp()
        self.open_page("/login")

    def tearDown(self):
        self.driver.execute_script("localStorage.clear();")
        super().tearDown()

    # ============================================================
    # TC-LOGIN-010: 参数化 - 多账号登录成功
    # ============================================================
    @parameterized.expand([
        ("居民resident1", "resident1", "resident123", "/resident"),
        ("居民resident2", "resident2", "resident123", "/resident"),
        ("物业admin", "admin", "admin123", "/property"),
        ("维修工repairman1", "repairman1", "repair123", "/property"),
    ])
    def test_parameterized_login_success(self, name, username, password, expected_path):
        """参数化验证多个账号登录成功"""
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", username)
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", password)
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        self.wait_for_url_contains(expected_path, timeout=15)
        current_url = self.driver.current_url
        self.assertIn(expected_path, current_url,
                      f"{name}: 登录后应跳转到 {expected_path}, 实际: {current_url}")

        self.driver.execute_script("localStorage.clear();")
        self.open_page("/login")

    # ============================================================
    # TC-LOGIN-011: 参数化 - 多组错误密码
    # ============================================================
    @parameterized.expand([
        ("错误密码_空字符串", "resident1", ""),
        ("错误密码_纯数字", "resident1", "123456"),
        ("错误密码_特殊字符", "admin", "!@#$%^"),
        ("错误密码_超长", "resident1", "a" * 100),
    ])
    def test_parameterized_login_failure(self, name, username, password):
        """参数化验证多组错误密码登录失败"""
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='用户名']", username)
        self.type_text(By.CSS_SELECTOR, "input[placeholder*='密码']", password)
        self.find_element_clickable(By.CSS_SELECTOR, ".login-button").click()

        time.sleep(1.5)

        current_url = self.driver.current_url

        error_or_still_login = (
            self.is_element_present(By.CSS_SELECTOR, ".el-alert--error", timeout=3) or
            "/login" in current_url
        )
        self.assertTrue(error_or_still_login,
                        f"{name}: 错误密码应登录失败, 实际URL: {current_url}")

        self.driver.execute_script("localStorage.clear();")
        self.open_page("/login")


if __name__ == "__main__":
    unittest.main()
