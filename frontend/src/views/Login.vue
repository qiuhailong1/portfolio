<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>社区生活服务平台</h1>
        <p>请登录您的账户</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-button"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-footer">
        <p>测试账户：</p>
        <p>住户：resident1 / resident123</p>
        <p>物业：admin / admin123</p>
      </div>
      <el-alert
        v-if="error"
        type="error"
        :message="error"
        show-icon
        class="error-alert"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { login } from '../api/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const loading = ref(false)
const error = ref('')

const extractError = (err, response) => {
  // 200响应但业务失败（code !== 200）
  if (response && response.code !== 200 && response.message) {
    return response.message
  }
  // 服务器返回了结构化错误（如Result.fail或Spring默认错误）
  if (err?.response?.data) {
    const data = err.response.data
    return data.message || data.error || '登录失败'
  }
  // 网络连接失败
  if (err?.code === 'ERR_NETWORK' || err?.code === 'ECONNREFUSED' || !err?.response) {
    return '无法连接到服务器，请确认后端服务已启动（端口8080）'
  }
  // 请求超时
  if (err?.code === 'ECONNABORTED') {
    return '请求超时，请稍后重试'
  }
  // HTTP状态码错误
  if (err?.response?.status === 401) {
    return '用户名或密码错误'
  }
  if (err?.response?.status === 403) {
    return '账号已被禁用，请联系管理员'
  }
  if (err?.response?.status >= 500) {
    return '服务器异常，请稍后重试'
  }
  return '登录失败，请检查用户名和密码'
}

const formRef = ref(null)

const handleLogin = async () => {
  // 先验证表单
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return // 验证失败，不提交
  }

  loading.value = true
  error.value = ''

  try {
    const response = await login(form)

    if (response.code === 200 && response.data) {
      authStore.setAuth(response.data.token, {
        id: response.data.userId,
        username: response.data.username,
        realName: response.data.realName,
        role: response.data.role
      })

      router.push(response.data.role === 'RESIDENT' ? '/resident' : '/property')
    } else {
      error.value = response.message || '登录失败'
    }
  } catch (err) {
    error.value = extractError(err, null)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-icon {
  color: #409eff;
  margin-bottom: 12px;
}

.login-header h1 {
  font-size: 24px;
  margin: 0 0 8px 0;
  color: #303133;
}

.login-header p {
  color: #909399;
  margin: 0;
}

.login-form {
  margin-bottom: 20px;
}

.login-button {
  width: 100%;
}

.login-footer {
  text-align: center;
  color: #909399;
  font-size: 12px;
}

.login-footer p {
  margin: 4px 0;
}

.error-alert {
  margin-top: 16px;
}
</style>