<template>
  <div class="announcements-page">
    <div class="page-header">
      <h2 class="page-title">公告管理</h2>
      <el-button type="primary" @click="showPublishModal = true">
        发布公告
      </el-button>
    </div>

    <el-table
      v-if="announcements.length > 0"
      :data="announcements"
      border
      style="width: 100%;"
    >
      <el-table-column prop="id" label="ID" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="content" label="内容" :show-overflow-tooltip="true" />
      <el-table-column prop="publisherName" label="发布人" />
      <el-table-column prop="isTop" label="置顶">
        <template #default="scope">
          <el-tag v-if="scope.row.isTop === 1" type="danger">是</el-tag>
          <span v-else>否</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间">
        <template #default="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button
            type="danger"
            size="small"
            @click="handleDelete(scope.row.id)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-else class="empty-state">
      <span class="empty-emoji">📢</span>
      <p>暂无公告</p>
    </div>

    <el-dialog title="发布公告" v-model="showPublishModal" width="600px">
      <el-form :model="announcementForm" :rules="announcementRules" ref="announcementFormRef">
        <el-form-item prop="title" label="公告标题">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item prop="content" label="公告内容">
          <el-input
            v-model="announcementForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="announcementForm.isTop">置顶公告</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPublishModal = false">取消</el-button>
        <el-button type="primary" @click="handlePublish">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { getAnnouncementList, publishAnnouncement, deleteAnnouncement } from '../../api/announcement'

const authStore = useAuthStore()

const announcements = ref([])
const showPublishModal = ref(false)
const announcementFormRef = ref(null)

const announcementForm = reactive({
  title: '',
  content: '',
  isTop: false
})

const announcementRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

const fetchAnnouncements = async () => {
  try {
    const response = await getAnnouncementList()
    announcements.value = response.data || []
  } catch (error) {
    ElMessage.error('加载公告列表失败，请稍后重试')
  }
}

const handlePublish = async () => {
  if (!authStore.user?.id) return

  if (!announcementFormRef.value) return
  try {
    await announcementFormRef.value.validate()
  } catch {
    return
  }

  try {
    await publishAnnouncement({
      title: announcementForm.title,
      content: announcementForm.content,
      publisherId: authStore.user.id,
      publisherName: authStore.user.realName || authStore.user.username,
      isTop: announcementForm.isTop ? 1 : 0
    })
    showPublishModal.value = false
    announcementForm.title = ''
    announcementForm.content = ''
    announcementForm.isTop = false
    fetchAnnouncements()
    ElMessage.success('发布成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '发布失败，请重试')
  }
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该公告吗？')) return

  try {
    await deleteAnnouncement(id)
    fetchAnnouncements()
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '删除失败，请重试')
  }
}

onMounted(() => {
  fetchAnnouncements()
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