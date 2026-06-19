<template>
  <div class="visitors-page">
    <div class="page-header">
      <h2 class="page-title">访客预约</h2>
      <el-button type="primary" @click="showApplyModal = true">
        预约访客
      </el-button>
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
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusLabel(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间">
        <template #default="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
    </el-table>

    <div v-else class="empty-state">
      <span class="empty-emoji">👥</span>
      <p>暂无访客预约记录</p>
    </div>

    <el-dialog title="预约访客" v-model="showApplyModal" width="500px">
      <el-form :model="visitorForm" :rules="visitorRules" ref="visitorFormRef">
        <el-form-item prop="houseId" label="选择房屋">
          <div v-if="houses.length === 0" class="no-house-hint">
            <span>暂无绑定房屋，请先</span>
            <el-link type="primary" @click="showApplyModal = false; router.push('/resident/houses')">
              绑定房屋
            </el-link>
          </div>
          <el-select v-else v-model="visitorForm.houseId" placeholder="请选择房屋">
            <el-option
              v-for="house in houses"
              :key="house.id"
              :label="`${house.building}栋${house.unit}单元${house.roomNumber}室`"
              :value="house.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item prop="visitorName" label="访客姓名">
          <el-input v-model="visitorForm.visitorName" placeholder="请输入访客姓名" />
        </el-form-item>
        <el-form-item prop="visitorPhone" label="访客电话">
          <el-input v-model="visitorForm.visitorPhone" placeholder="请输入访客电话" />
        </el-form-item>
        <el-form-item prop="visitTime" label="访问时间">
          <el-date-picker
            v-model="visitorForm.visitTime"
            type="datetime"
            placeholder="选择访问时间"
            format="yyyy-MM-dd HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApplyModal = false">取消</el-button>
        <el-button type="primary" @click="handleApply">提交</el-button>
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
import { getVisitorList, applyVisitor } from '../../api/visitor'

const authStore = useAuthStore()
const router = useRouter()

const visitors = ref([])
const houses = ref([])
const showApplyModal = ref(false)
const visitorFormRef = ref(null)

const visitorForm = reactive({
  houseId: '',
  visitorName: '',
  visitorPhone: '',
  visitTime: ''
})

const visitorRules = {
  houseId: [{ required: true, message: '请选择房屋', trigger: 'change' }],
  visitorName: [{ required: true, message: '请输入访客姓名', trigger: 'blur' }],
  visitorPhone: [{ required: true, message: '请输入访客电话', trigger: 'blur' }],
  visitTime: [{ required: true, message: '请选择访问时间', trigger: 'change' }]
}

const statusMap = {
  PENDING: { label: '待审核', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' }
}

const getStatusLabel = (status) => statusMap[status]?.label || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

// 手动格式化日期为 yyyy-MM-dd HH:mm:ss，避免依赖el-date-picker的value-format
const formatDateTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

const fetchData = async () => {
  if (!authStore.user?.id) return

  // 独立加载房屋列表
  try {
    const housesRes = await getHouseList(authStore.user.id)
    houses.value = housesRes.data || []
  } catch (error) {
    console.error("加载房屋列表失败:", error)
    houses.value = []
  }

  // 独立加载访客列表
  try {
    const visitorsRes = await getVisitorList(authStore.user.id)
    visitors.value = visitorsRes.data || []
  } catch (error) {
    console.error("加载访客列表失败:", error)
    visitors.value = []
    ElMessage.error("访客记录加载失败，请确认后端服务已启动")
  }
}

const refreshVisitors = async () => {
  if (!authStore.user?.id) return
  try {
    const res = await getVisitorList(authStore.user.id)
    visitors.value = res.data || []
  } catch (error) {
    ElMessage.error('刷新访客记录失败，请稍后重试')
  }
}

const handleApply = async () => {
  if (!authStore.user?.id) return

  if (!visitorFormRef.value) return
  try {
    await visitorFormRef.value.validate()
  } catch {
    return
  }

  try {
    const applyRes = await applyVisitor({
      residentUserId: authStore.user.id,
      houseId: Number(visitorForm.houseId),
      visitorName: visitorForm.visitorName,
      visitorPhone: visitorForm.visitorPhone,
      visitTime: formatDateTime(visitorForm.visitTime)
    })

    if (applyRes.code !== 200) {
      ElMessage.error(applyRes.message || '预约失败，请重试')
      return
    }

    showApplyModal.value = false
    visitorForm.houseId = ''
    visitorForm.visitorName = ''
    visitorForm.visitorPhone = ''
    visitorForm.visitTime = ''

    if (applyRes.data) {
      visitors.value = [applyRes.data, ...visitors.value]
    }
    ElMessage.success('预约成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '预约失败，请重试')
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