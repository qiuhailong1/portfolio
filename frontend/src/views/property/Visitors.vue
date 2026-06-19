<template>
  <div class="visitors-page">
    <div class="page-header">
      <h2 class="page-title">访客预约管理</h2>
    </div>

    <el-table
      v-if="visitors.length > 0"
      :data="visitors"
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
      <el-table-column prop="accessCode" label="通行码">
        <template #default="scope">
          <el-tag v-if="scope.row.accessCode && scope.row.status === 'APPROVED'" type="success">
            {{ scope.row.accessCode }}
          </el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间">
        <template #default="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusLabel(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <template v-if="scope.row.status === 'PENDING'">
            <el-button type="success" size="small" @click="handleApprove(scope.row.id)">
              通过
            </el-button>
            <el-button type="danger" size="small" @click="handleReject(scope.row.id)">
              拒绝
            </el-button>
          </template>
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>

    <div v-else class="empty-state">
      <span class="empty-emoji">📋</span>
      <p>暂无访客预约记录</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingVisitors, approveVisitor, rejectVisitor } from '../../api/visitor'

const visitors = ref([])

const statusMap = {
  PENDING: { label: '待审核', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' }
}

const getStatusLabel = (status) => statusMap[status]?.label || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

const fetchVisitors = async () => {
  try {
    const res = await getPendingVisitors()
    visitors.value = res.data || []
  } catch (error) {
    ElMessage.error('加载访客数据失败，请稍后重试')
  }
}

const handleApprove = async (visitorId) => {
  try {
    await ElMessageBox.confirm('确认通过该访客预约？', '审核确认', {
      confirmButtonText: '确认通过',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch {
    return
  }

  try {
    await approveVisitor(visitorId)
    const item = visitors.value.find(v => v.id === visitorId)
    if (item) item.status = 'APPROVED'
    ElMessage.success('已通过')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '操作失败，请重试')
  }
}

const handleReject = async (visitorId) => {
  try {
    await ElMessageBox.confirm('确认拒绝该访客预约？', '审核确认', {
      confirmButtonText: '确认拒绝',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    await rejectVisitor(visitorId)
    const item = visitors.value.find(v => v.id === visitorId)
    if (item) item.status = 'REJECTED'
    ElMessage.success('已拒绝')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '操作失败，请重试')
  }
}

onMounted(() => {
  fetchVisitors()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin: 0;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 12px;
}

.empty-emoji {
  font-size: 64px;
  margin-bottom: 16px;
  display: block;
}

.empty-state p {
  color: #909399;
  margin: 0;
}
</style>
