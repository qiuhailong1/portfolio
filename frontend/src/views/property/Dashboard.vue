<template>
  <div class="dashboard">
    <h2 class="page-title">物业工作台</h2>
    
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon bg-yellow">
            <span>⏳</span>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.pending }}</p>
            <p class="stat-label">待处理工单</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon bg-blue">
            <span>📋</span>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.processing }}</p>
            <p class="stat-label">处理中工单</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon bg-green">
            <span>✅</span>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ stats.completed }}</p>
            <p class="stat-label">已完成工单</p>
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
            <p class="stat-label">公告数量</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <h3>最近工单</h3>
      <el-table
        v-if="recentRepairs.length > 0"
        :data="recentRepairs"
        border
        style="width: 100%;"
      >
        <el-table-column prop="title" label="工单标题" />
        <el-table-column prop="userId" label="用户ID" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
      <p v-else class="text-center text-gray-500 py-4">暂无工单</p>
    </el-card>

    <el-card style="margin-top: 20px;">
      <h3>待审核访客预约</h3>
      <el-table
        v-if="pendingVisitors.length > 0"
        :data="pendingVisitors"
        border
        style="width: 100%;"
      >
        <el-table-column prop="visitorName" label="访客姓名" />
        <el-table-column prop="visitorPhone" label="访客电话" />
        <el-table-column prop="visitTime" label="访问时间">
          <template #default="scope">
            {{ formatDate(scope.row.visitTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="success" size="small" @click="handleApproveVisitor(scope.row.id)">
              通过
            </el-button>
            <el-button type="danger" size="small" @click="handleRejectVisitor(scope.row.id)">
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <p v-else class="text-center text-gray-500 py-4">暂无待审核访客</p>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllRepairOrders } from '../../api/repair'
import { getAnnouncementList } from '../../api/announcement'
import { getPendingVisitors, approveVisitor, rejectVisitor } from '../../api/visitor'

const stats = reactive({
  pending: 0,
  processing: 0,
  completed: 0,
  announcements: 0,
  pendingVisitors: 0
})

const recentRepairs = ref([])
const pendingVisitors = ref([])

const statusMap = {
  PENDING: { label: '待处理', type: 'warning' },
  PROCESSING: { label: '处理中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' }
}

const getStatusLabel = (status) => statusMap[status]?.label || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

const fetchDashboardData = async () => {
  try {
    const [repairsRes, announcementsRes, visitorsRes] = await Promise.all([
      getAllRepairOrders(),
      getAnnouncementList(),
      getPendingVisitors()
    ])

    const repairs = repairsRes.data || []
    const allVisitors = visitorsRes.data || []
    
    stats.pending = repairs.filter(r => r.status === 'PENDING').length
    stats.processing = repairs.filter(r => r.status === 'PROCESSING').length
    stats.completed = repairs.filter(r => r.status === 'COMPLETED').length
    stats.announcements = (announcementsRes.data || []).length
    stats.pendingVisitors = allVisitors.filter(v => v.status === 'PENDING').length
    
    recentRepairs.value = repairs.slice(0, 5)
    pendingVisitors.value = allVisitors.filter(v => v.status === 'PENDING').slice(0, 5)
  } catch (error) {
    ElMessage.error('加载数据失败，请稍后重试')
  }
}

const handleApproveVisitor = async (visitorId) => {
  try {
    await approveVisitor(visitorId)
    const item = pendingVisitors.value.find(v => v.id === visitorId)
    if (item) item.status = 'APPROVED'
    stats.pendingVisitors--
    ElMessage.success('已通过')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '操作失败')
  }
}

const handleRejectVisitor = async (visitorId) => {
  try {
    await rejectVisitor(visitorId)
    const item = pendingVisitors.value.find(v => v.id === visitorId)
    if (item) item.status = 'REJECTED'
    stats.pendingVisitors--
    ElMessage.success('已拒绝')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '操作失败')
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

.stat-icon.bg-yellow {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-icon.bg-blue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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

.stat-icon.bg-orange {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}
</style>