<template>
  <div class="app-container">
    <el-container>
      <el-aside width="200px" class="sidebar">
        <div class="logo">
          <h1>社区服务平台</h1>
          <p>{{ isResident ? "住户端" : "物业端" }}</p>
        </div>
        <el-menu :default-active="activeMenu" mode="vertical" router class="sidebar-menu">
          <template v-if="isResident">
            <el-menu-item index="/resident"><span>首页</span></el-menu-item>
            <el-menu-item index="/resident/houses"><span>我的房屋</span></el-menu-item>
            <el-menu-item index="/resident/repairs"><span>报修服务</span></el-menu-item>
            <el-menu-item index="/resident/visitors"><span>访客预约</span></el-menu-item>
            <el-menu-item index="/resident/announcements"><span>小区公告</span></el-menu-item>
            <el-menu-item index="/resident/ai"><span>🤖 AI助手</span></el-menu-item>
          </template>
          <template v-else>
            <el-menu-item index="/property"><span>首页</span></el-menu-item>
            <el-menu-item index="/property/repairs"><span>工单管理</span></el-menu-item>
            <el-menu-item index="/property/announcements"><span>公告管理</span></el-menu-item>
            <el-menu-item index="/property/visitors"><span>访客预约</span></el-menu-item>
            <el-menu-item index="/property/ai"><span>🤖 AI助手</span></el-menu-item>
          </template>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="header">
          <div class="header-left">
            <span>欢迎，{{ authStore.user?.realName || authStore.user?.username }}</span>
            <el-tag type="primary" size="small">{{ isResident ? "住户" : "物业人员" }}</el-tag>
          </div>
          <el-button @click="handleLogout" type="text">退出登录</el-button>
        </el-header>
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from "vue"
import { useRouter } from "vue-router"
import { useAuthStore } from "../stores/auth"

const authStore = useAuthStore()
const router = useRouter()
const isResident = computed(() => authStore.user?.role === "RESIDENT")
const activeMenu = computed(() => router.currentRoute.value.path)

const handleLogout = () => {
  authStore.logout()
  router.push("/login")
}
</script>

<style scoped>
.app-container { height: 100vh; }
.sidebar { background-color: #2f4050; color: #fff; }
.logo { padding: 20px; text-align: center; border-bottom: 1px solid #3d5165; }
.logo h1 { font-size: 18px; margin: 0 0 5px 0; }
.logo p { font-size: 12px; color: #a0aec0; margin: 0; }
.sidebar-menu { border-right: none; background-color: transparent; }
.sidebar-menu :deep(.el-menu-item) { color: #a0aec0; }
.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-menu-item.is-active) { background-color: #1f2d3d; color: #fff; }
.header { background-color: #fff; border-bottom: 1px solid #e8e8e8; display: flex; justify-content: space-between; align-items: center; padding: 0 20px; }
.header-left { display: flex; align-items: center; gap: 12px; }
.main-content { background-color: #f3f3f4; }
</style>