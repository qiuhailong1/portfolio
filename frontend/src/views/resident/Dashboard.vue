<template>
  <div class="dashboard">
    <h2 class="page-title">欢迎回来，{{ authStore.user?.realName }}</h2>
    
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon bg-blue">
            <span>🏠</span>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.houses }}</p>
            <p class="stat-label">我的房屋</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon bg-orange">
            <span>🔧</span>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.pendingRepairs }}</p>
            <p class="stat-label">待处理报修</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon bg-green">
            <span>👥</span>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.pendingVisitors }}</p>
            <p class="stat-label">待审核访客</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon bg-purple">
            <span>📢</span>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.announcements }}</p>
            <p class="stat-label">最新公告</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="quick-actions" style="margin-top: 20px;">
      <h3>快捷操作</h3>
      <div class="action-grid">
        <el-button type="primary" @click="$router.push('/resident/houses')">
          绑定房屋
        </el-button>
        <el-button type="primary" @click="$router.push('/resident/repairs')">
          提交报修
        </el-button>
        <el-button type="primary" @click="$router.push('/resident/visitors')">
          访客预约
        </el-button>
        <el-button type="primary" @click="$router.push('/resident/announcements')">
          查看公告
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getHouseList } from '../../api/house'
import { getRepairList } from '../../api/repair'
import { getVisitorList } from '../../api/visitor'
import { getAnnouncementList } from '../../api/announcement'

const authStore = useAuthStore()

const stats = reactive({
  houses: 0,
  pendingRepairs: 0,
  pendingVisitors: 0,
  announcements: 0
})

const loading = ref(true)

const fetchDashboardData = async () => {
  if (!authStore.user?.id) return
  
  try {
    loading.value = true
    
    const [housesRes, repairsRes, visitorsRes, announcementsRes] = await Promise.all([
      getHouseList(authStore.user.id),
      getRepairList(authStore.user.id),
      getVisitorList(authStore.user.id),
      getAnnouncementList()
    ])

    stats.houses = (housesRes.data || []).length
    stats.pendingRepairs = (repairsRes.data || []).filter(r => r.status !== 'COMPLETED').length
    stats.pendingVisitors = (visitorsRes.data || []).filter(v => v.status === 'PENDING').length
    stats.announcements = (announcementsRes.data || []).slice(0, 3).length
  } catch (error) {
    ElMessage.error('加载数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDashboardData()
})
</script>

<style scoped>
.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.bg-blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.bg-orange {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.bg-green {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-icon.bg-purple {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin: 0;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin: 4px 0 0 0;
}

.quick-actions {
  padding: 20px;
}

.quick-actions h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.action-grid :deep(.el-button) {
  justify-content: center;
}
</style>