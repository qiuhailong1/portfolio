<template>
  <div class="houses-page">
    <div class="page-header">
      <h2 class="page-title">我的房屋</h2>
      <el-button type="primary" @click="showBindModal = true">
        绑定房屋
      </el-button>
    </div>

    <el-table
      v-if="houses.length > 0"
      :data="houses"
      border
      style="width: 100%;"
    >
      <el-table-column prop="building" label="楼栋" />
      <el-table-column prop="unit" label="单元" />
      <el-table-column prop="roomNumber" label="房间号" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
            {{ scope.row.status === 1 ? '已认证' : '待认证' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="绑定时间">
        <template #default="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button
            type="danger"
            size="small"
            @click="handleUnbind(scope.row.id)"
          >
            解绑
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-else class="empty-state">
      <span class="empty-emoji">🏠</span>
      <p>暂无绑定房屋，请点击右上角按钮绑定</p>
    </div>

    <el-dialog title="绑定房屋" v-model="showBindModal">
      <el-form :model="bindForm" :rules="bindRules" ref="bindFormRef">
        <el-form-item prop="building" label="楼栋">
          <el-input v-model="bindForm.building" placeholder="例如：1" />
        </el-form-item>
        <el-form-item prop="unit" label="单元">
          <el-input v-model="bindForm.unit" placeholder="例如：1" />
        </el-form-item>
        <el-form-item prop="roomNumber" label="房间号">
          <el-input v-model="bindForm.roomNumber" placeholder="例如：101" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBindModal = false">取消</el-button>
        <el-button type="primary" @click="handleBind">确认绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getHouseList, bindHouse, unbindHouse } from '../../api/house'

const authStore = useAuthStore()

const houses = ref([])
const showBindModal = ref(false)
const bindFormRef = ref(null)

const bindForm = reactive({
  building: '',
  unit: '',
  roomNumber: ''
})

const bindRules = {
  building: [{ required: true, message: '请输入楼栋', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单元', trigger: 'blur' }],
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }]
}

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleDateString()
}

const fetchHouses = async () => {
  if (!authStore.user?.id) return

  try {
    const response = await getHouseList(authStore.user.id)
    houses.value = response.data || []
  } catch (error) {
    ElMessage.error('加载房屋列表失败，请稍后重试')
  }
}

const handleBind = async () => {
  if (!authStore.user?.id) return

  if (!bindFormRef.value) return
  try {
    await bindFormRef.value.validate()
  } catch {
    return
  }

  try {
    await bindHouse({
      userId: authStore.user.id,
      ...bindForm
    })
    showBindModal.value = false
    bindForm.building = ''
    bindForm.unit = ''
    bindForm.roomNumber = ''
    fetchHouses()
    ElMessage.success('绑定成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '绑定失败，请重试')
  }
}

const handleUnbind = async (houseId) => {
  if (!confirm('确定要解绑该房屋吗？')) return

  try {
    await unbindHouse(houseId)
    fetchHouses()
    ElMessage.success('解绑成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '解绑失败，请重试')
  }
}

onMounted(() => {
  fetchHouses()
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