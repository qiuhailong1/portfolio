# tests/run_tests.py
# 自动化测试运行入口
#
# 用法（在项目根目录 C:\Users\27398\Desktop\社区生活服务平台 执行）：
#
#   python -m tests.run_tests                    # 运行所有测试
#   python -m tests.run_tests --module login     # 只运行登录模块
#   python -m tests.run_tests --module repair    # 只运行报修模块
#   python -m tests.run_tests --module visitor   # 只运行访客模块
#   python -m tests.run_tests --api-only         # 只运行API测试
#   python -m tests.run_tests --ui-only          # 只运行UI测试
#   python -m tests.run_tests --summary          # 显示测试概览

import unittest
import sys
import os

# 确保项目根目录在 sys.path 中
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))


def discover_and_run(pattern="test_*.py", verbosity=2):
    """自动发现并运行测试"""
    loader = unittest.TestLoader()
    start_dir = os.path.dirname(os.path.abspath(__file__))
    suite = loader.discover(start_dir, pattern=pattern)

    runner = unittest.TextTestRunner(verbosity=verbosity)
    result = runner.run(suite)

    print("\n" + "=" * 60)
    print("测试汇总")
    print("=" * 60)
    passed = result.testsRun - len(result.failures) - len(result.errors)
    print(f"  运行测试数: {result.testsRun}")
    print(f"  成功: {passed}")
    print(f"  失败: {len(result.failures)}")
    print(f"  错误: {len(result.errors)}")
    print("=" * 60)

    return result.wasSuccessful()


def run_module(module_name, verbosity=2):
    """运行指定模块的测试"""
    pattern = f"test_{module_name}.py"
    print(f"\n>>> 运行模块: {module_name}")
    return discover_and_run(pattern=pattern, verbosity=verbosity)


def run_api_only(verbosity=2):
    """运行所有 API 测试类"""
    loader = unittest.TestLoader()
    start_dir = os.path.dirname(os.path.abspath(__file__))

    suite = unittest.TestSuite()
    for pattern in ["test_repair.py", "test_visitor.py"]:
        discovered = loader.discover(start_dir, pattern=pattern)
        for s in discovered:
            for test in s:
                if hasattr(test, "_testMethodName"):
                    cls_name = test.__class__.__name__
                    if "API" in cls_name or "Parameterized" in cls_name:
                        suite.addTest(test)

    runner = unittest.TextTestRunner(verbosity=verbosity)
    result = runner.run(suite)

    passed = result.testsRun - len(result.failures) - len(result.errors)
    print(f"\nAPI测试: {result.testsRun} 运行, {passed} 成功, "
          f"{len(result.failures)} 失败, {len(result.errors)} 错误")
    return result.wasSuccessful()


def run_ui_only(verbosity=2):
    """运行所有 UI/Selenium 测试类"""
    loader = unittest.TestLoader()
    start_dir = os.path.dirname(os.path.abspath(__file__))

    suite = unittest.TestSuite()
    for pattern in ["test_login.py", "test_repair.py", "test_visitor.py"]:
        discovered = loader.discover(start_dir, pattern=pattern)
        for s in discovered:
            for test in s:
                if hasattr(test, "_testMethodName"):
                    cls_name = test.__class__.__name__
                    if "UI" in cls_name or "Login" in cls_name:
                        suite.addTest(test)

    runner = unittest.TextTestRunner(verbosity=verbosity)
    result = runner.run(suite)

    passed = result.testsRun - len(result.failures) - len(result.errors)
    print(f"\nUI测试: {result.testsRun} 运行, {passed} 成功, "
          f"{len(result.failures)} 失败, {len(result.errors)} 错误")
    return result.wasSuccessful()


def print_module_summary():
    """打印测试模块概览"""
    print("""
============================================================
社区生活服务平台 - 自动化测试模块概览
============================================================

  模块一：登录认证 (test_login.py)
    ├── TestLoginPage         - 登录页面加载与表单验证
    ├── TestLoginResident     - 居民登录成功及导航
    ├── TestLoginProperty     - 物业账号登录成功
    ├── TestLoginFailure      - 登录异常场景
    └── TestLoginParameterized - 参数化多账号登录测试

  模块二：报修服务 (test_repair.py)
    ├── TestRepairAPI         - 报修接口测试（提交/查询/生命周期）
    ├── TestRepairUI          - 报修页面UI测试
    └── TestRepairParameterized - 参数化多类型报修测试

  模块三：访客预约 (test_visitor.py)
    ├── TestVisitorAPI        - 访客接口测试（预约/审批/拒绝）
    ├── TestVisitorUI         - 访客页面UI测试
    └── TestVisitorParameterized - 参数化多类型访客测试

运行前提：
  1. 启动后端服务（Eureka + Gateway + 各微服务）
  2. 启动前端 Vite 开发服务器（默认 localhost:5173）
  3. 安装依赖：pip install selenium parameterized requests
  4. Chrome 浏览器 + chromedriver（或 Edge/Firefox）
============================================================
""")


if __name__ == "__main__":
    print_module_summary()

    args = sys.argv[1:]

    if "--module" in args:
        idx = args.index("--module")
        if idx + 1 < len(args):
            module = args[idx + 1]
            success = run_module(module)
        else:
            print("错误: --module 需要指定模块名 (login/repair/visitor)")
            sys.exit(1)
    elif "--api-only" in args:
        success = run_api_only()
    elif "--ui-only" in args:
        success = run_ui_only()
    elif "--summary" in args:
        sys.exit(0)
    else:
        print(">>> 运行所有测试...")
        success = discover_and_run()

    sys.exit(0 if success else 1)
