<template>
  <div class="repairs-page">
    <div class="page-header">
      <h2 class="page-title">报修服务</h2>
      <el-button type="primary" @click="showSubmitModal = true">
        提交报修
      </el-button>
    </div>

    <el-table
      v-if="repairs.length > 0"
      :data="repairs"
      border
      style="width: 100%;"
    >
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusLabel(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="repairmanName" label="维修员">
        <template #default="scope">
          {{ scope.row.repairmanName || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间">
        <template #default="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
    </el-table>

    <div v-else class="empty-state">
      <span class="empty-emoji">🔧</span>
      <p>暂无报修记录</p>
    </div>

    <el-dialog title="提交报修" v-model="showSubmitModal" width="500px">
      <el-form :model="repairForm" :rules="repairRules" ref="repairFormRef">
        <el-form-item prop="houseId" label="选择房屋">
          <div v-if="houses.length === 0" class="no-house-hint">
            <span>暂无绑定房屋，请先</span>
            <el-link type="primary" @click="showSubmitModal = false; router.push('/resident/houses')">
              绑定房屋
            </el-link>
          </div>
          <el-select v-else v-model="repairForm.houseId" placeholder="请选择房屋">
            <el-option
              v-for="house in houses"
              :key="house.id"
              :label="`${house.building}栋${house.unit}单元${house.roomNumber}室`"
              :value="house.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item prop="title" label="报修标题">
          <el-input v-model="repairForm.title" placeholder="简要描述问题" />
        </el-form-item>
        <el-form-item prop="description" label="详细描述">
          <el-input
            v-model="repairForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述问题情况"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSubmitModal = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getHouseList } from '../../api/house'
import { getRepairList, submitRepair } from '../../api/repair'

const authStore = useAuthStore()
const router = useRouter()

const repairs = ref([])
const houses = ref([])
const showSubmitModal = ref(false)
const repairFormRef = ref(null)

const repairForm = reactive({
  houseId: '',
  title: '',
  description: ''
})

const repairRules = {
  houseId: [{ required: true, message: '请选择房屋', trigger: 'change' }],
  title: [{ required: true, message: '请输入报修标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入详细描述', trigger: 'blur' }]
}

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

const fetchData = async () => {
  if (!authStore.user?.id) return

  try {
    const [housesRes, repairsRes] = await Promise.all([
      getHouseList(authStore.user.id),
      getRepairList(authStore.user.id)
    ])
    houses.value = housesRes.data || []
    repairs.value = repairsRes.data || []
  } catch (error) {
    ElMessage.error('加载数据失败，请稍后重试')
  }
}

const handleSubmit = async () => {
  if (!authStore.user?.id) return

  if (!repairFormRef.value) return
  try {
    await repairFormRef.value.validate()
  } catch {
    return
  }

  try {
    await submitRepair({
      userId: authStore.user.id,
      houseId: repairForm.houseId,
      title: repairForm.title,
      description: repairForm.description
    })
    showSubmitModal.value = false
    repairForm.houseId = ''
    repairForm.title = ''
    repairForm.description = ''
    fetchData()
    ElMessage.success('提交成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '提交失败，请重试')
  }
}

onMounted(() => {
  fetchData()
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

.no-house-hint {
  padding: 8px 12px;
  background: #fdf6ec;
  border: 1px solid #faecd8;
  border-radius: 4px;
  color: #e6a23c;
  font-size: 13px;
}
</style>