<template>
  <div class="repairs-page">
    <div class="page-header">
      <h2 class="page-title">工单管理</h2>
      <el-select v-model="filterStatus" class="filter-select">
        <el-option label="全部" value="ALL" />
        <el-option label="待处理" value="PENDING" />
        <el-option label="处理中" value="PROCESSING" />
        <el-option label="已完成" value="COMPLETED" />
      </el-select>
    </div>

    <el-table
      v-if="repairs.length > 0"
      :data="filteredRepairs"
      border
      style="width: 100%;"
    >
      <el-table-column prop="id" label="工单ID" />
      <el-table-column prop="title" label="工单标题" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="userId" label="用户ID" />
      <el-table-column prop="houseId" label="房屋ID" />
      <el-table-column prop="repairmanName" label="维修员">
        <template #default="scope">
          {{ scope.row.repairmanName || '-' }}
        </template>
      </el-table-column>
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
      <el-table-column label="操作">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 'PENDING'"
            type="primary"
            size="small"
            @click="handleAccept(scope.row.id)"
          >
            接单
          </el-button>
          <el-button
            v-else-if="scope.row.status === 'PROCESSING'"
            type="success"
            size="small"
            @click="handleComplete(scope.row.id)"
          >
            完成
          </el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>

    <div v-else class="empty-state">
      <span class="empty-emoji">📋</span>
      <p>暂无工单</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllRepairOrders, acceptRepair, completeRepair } from '../../api/repair'

const repairs = ref([])
const filterStatus = ref('ALL')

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

const filteredRepairs = computed(() => {
  if (filterStatus.value === 'ALL') {
    return repairs.value
  }
  return repairs.value.filter(r => r.status === filterStatus.value)
})

const fetchRepairs = async () => {
  try {
    const response = await getAllRepairOrders()
    repairs.value = response.data || []
  } catch (error) {
    ElMessage.error('加载工单列表失败，请稍后重试')
  }
}

const handleAccept = async (orderId) => {
  try {
    await acceptRepair(orderId)
    fetchRepairs()
    ElMessage.success('接单成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '接单失败，请重试')
  }
}

const handleComplete = async (orderId) => {
  try {
    await completeRepair(orderId)
    fetchRepairs()
    ElMessage.success('完成成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '完成失败，请重试')
  }
}

onMounted(() => {
  fetchRepairs()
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

.filter-select {
  width: 150px;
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