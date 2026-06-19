<template>
  <div class="announcements-page">
    <h2 class="page-title">小区公告</h2>

    <div v-if="announcements.length > 0" class="announcement-list">
      <el-card
        v-for="item in announcements"
        :key="item.id"
        class="announcement-card"
      >
        <div class="card-header">
          <div class="title-row">
            <h3>{{ item.title }}</h3>
            <el-tag v-if="item.isTop === 1" type="danger">置顶</el-tag>
          </div>
          <div class="meta">
            <span>发布人：{{ item.publisherName }}</span>
            <span>{{ formatDate(item.createTime) }}</span>
          </div>
        </div>
        <div class="card-content">
          {{ item.content }}
        </div>
      </el-card>
    </div>

    <div v-else class="empty-state">
      <span class="empty-emoji">📢</span>
      <p>暂无公告</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAnnouncementList } from '../../api/announcement'

const announcements = ref([])

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

const fetchAnnouncements = async () => {
  try {
    const response = await getAnnouncementList()
    announcements.value = response.data || []
  } catch (error) {
    console.error('Failed to fetch announcements:', error)
  }
}

onMounted(() => {
  fetchAnnouncements()
})
</script>

<style scoped>
.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
}

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.announcement-card {
  padding: 20px;
}

.card-header {
  margin-bottom: 12px;
}

.title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.title-row h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.meta {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #909399;
}

.card-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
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