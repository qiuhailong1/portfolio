# tests/base_test.py
# 测试基类 - 提供 Selenium WebDriver 初始化和通用工具方法

import unittest
import time
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import TimeoutException, NoSuchElementException
from .test_config import (
    BASE_URL, API_BASE_URL, BROWSER, HEADLESS,
    IMPLICIT_WAIT, PAGE_LOAD_TIMEOUT, API_ENDPOINTS
)
import requests


class BaseTestCase(unittest.TestCase):
    """Selenium 自动化测试基类"""

    driver = None
    api_session = None
    auth_token = None

    @classmethod
    def setUpClass(cls):
        """测试类级别初始化：创建 WebDriver 实例"""
        cls._init_driver()

    @classmethod
    def tearDownClass(cls):
        """测试类级别清理：关闭浏览器"""
        if cls.driver:
            cls.driver.quit()
            cls.driver = None

    @classmethod
    def _init_driver(cls):
        """初始化 WebDriver"""
        options = None

        if BROWSER == "chrome":
            options = webdriver.ChromeOptions()
            if HEADLESS:
                options.add_argument("--headless")
            options.add_argument("--no-sandbox")
            options.add_argument("--disable-dev-shm-usage")
            options.add_argument("--disable-gpu")
            options.add_experimental_option("excludeSwitches", ["enable-logging"])
            cls.driver = webdriver.Chrome(options=options)

        elif BROWSER == "edge":
            options = webdriver.EdgeOptions()
            if HEADLESS:
                options.add_argument("--headless")
            cls.driver = webdriver.Edge(options=options)

        elif BROWSER == "firefox":
            options = webdriver.FirefoxOptions()
            if HEADLESS:
                options.add_argument("--headless")
            cls.driver = webdriver.Firefox(options=options)

        else:
            cls.driver = webdriver.Chrome()

        cls.driver.maximize_window()
        cls.driver.implicitly_wait(IMPLICIT_WAIT)
        cls.driver.set_page_load_timeout(PAGE_LOAD_TIMEOUT)

    def setUp(self):
        """每个测试方法运行前的初始化"""
        self.api_session = requests.Session()

    def tearDown(self):
        """每个测试方法运行后的清理"""
        if self.api_session:
            self.api_session.close()

    # ============================================================
    # Selenium 辅助方法
    # ============================================================

    def open_page(self, path=""):
        """打开指定页面"""
        url = f"{BASE_URL}{path}"
        self.driver.get(url)

    def find_element(self, by, value, timeout=None):
        """显式等待查找单个元素"""
        if timeout is None:
            timeout = IMPLICIT_WAIT
        return WebDriverWait(self.driver, timeout).until(
            EC.presence_of_element_located((by, value))
        )

    def find_element_clickable(self, by, value, timeout=None):
        """显式等待查找可点击元素"""
        if timeout is None:
            timeout = IMPLICIT_WAIT
        return WebDriverWait(self.driver, timeout).until(
            EC.element_to_be_clickable((by, value))
        )

    def find_elements(self, by, value):
        """查找多个元素"""
        return self.driver.find_elements(by, value)

    def click_element(self, by, value):
        """查找并点击元素"""
        el = self.find_element_clickable(by, value)
        el.click()

    def type_text(self, by, value, text):
        """查找元素并输入文本"""
        el = self.find_element(by, value)
        el.clear()
        el.send_keys(text)

    def get_text(self, by, value):
        """获取元素文本"""
        el = self.find_element(by, value)
        return el.text

    def is_element_present(self, by, value, timeout=3):
        """判断元素是否存在于页面"""
        try:
            WebDriverWait(self.driver, timeout).until(
                EC.presence_of_element_located((by, value))
            )
            return True
        except TimeoutException:
            return False

    def wait_for_url_contains(self, text, timeout=None):
        """等待 URL 包含指定文本"""
        if timeout is None:
            timeout = PAGE_LOAD_TIMEOUT
        WebDriverWait(self.driver, timeout).until(
            EC.url_contains(text)
        )

    def take_screenshot(self, name):
        """截图保存（调试用）"""
        self.driver.save_screenshot(f"screenshot_{name}.png")

    # ============================================================
    # API 辅助方法
    # ============================================================

    def api_post(self, path, data, headers=None):
        """发送 POST 请求"""
        url = f"{API_BASE_URL}{path}"
        hdrs = {"Content-Type": "application/json"}
        if headers:
            hdrs.update(headers)
        if self.auth_token:
            hdrs["Authorization"] = f"Bearer {self.auth_token}"
        return requests.post(url, json=data, headers=hdrs, timeout=30)

    def api_get(self, path, headers=None):
        """发送 GET 请求"""
        url = f"{API_BASE_URL}{path}"
        hdrs = {}
        if headers:
            hdrs.update(headers)
        if self.auth_token:
            hdrs["Authorization"] = f"Bearer {self.auth_token}"
        return requests.get(url, headers=hdrs, timeout=30)

    def api_put(self, path, data=None, headers=None):
        """发送 PUT 请求"""
        url = f"{API_BASE_URL}{path}"
        hdrs = {"Content-Type": "application/json"}
        if headers:
            hdrs.update(headers)
        if self.auth_token:
            hdrs["Authorization"] = f"Bearer {self.auth_token}"
        return requests.put(url, json=data, headers=hdrs, timeout=30)

    def api_delete(self, path, headers=None):
        """发送 DELETE 请求"""
        url = f"{API_BASE_URL}{path}"
        hdrs = {}
        if headers:
            hdrs.update(headers)
        if self.auth_token:
            hdrs["Authorization"] = f"Bearer {self.auth_token}"
        return requests.delete(url, headers=hdrs, timeout=30)

    def api_login(self, username, password):
        """API登录，获取 token"""
        resp = self.api_post(
            API_ENDPOINTS["login"],
            {"username": username, "password": password}
        )
        if resp.status_code == 200:
            result = resp.json()
            if result.get("code") == 200 and result.get("data"):
                self.auth_token = result["data"].get("token")
                return result["data"]
        return None

    def assert_api_success(self, response):
        """断言 API 调用成功 (HTTP 200 + code=200)"""
        self.assertEqual(response.status_code, 200, f"HTTP status error: {response.text}")
        result = response.json()
        self.assertEqual(result.get("code"), 200, f"API error: {result.get('message', 'unknown')}")
        return result

    def assert_api_fail(self, response, expected_code=None):
        """断言 API 调用失败"""
        result = response.json()
        if expected_code is not None:
            self.assertEqual(result.get("code"), expected_code)
        else:
            self.assertNotEqual(result.get("code"), 200)
        return result
