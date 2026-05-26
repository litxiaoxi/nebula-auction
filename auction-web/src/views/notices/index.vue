<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <div class="title">站内信</div>
          <el-button text @click="fetchNotices">刷新</el-button>
        </div>
      </template>

      <el-empty v-if="notices.length === 0 && !loading" description="暂无通知" />

      <el-table v-else :data="notices" stripe v-loading="loading" class="table">
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isRead === 1 ? 'info' : 'warning'">
              {{ row.isRead === 1 ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
        <el-table-column label="时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button text size="small" :disabled="row.isRead === 1" @click="handleRead(row.id)">已读</el-button>
            <el-button text size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteNotice, listNotices, readNotice, type NotificationItem } from '@/api/notice'

const loading = ref(false)
const notices = ref<NotificationItem[]>([])

const formatDateTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').split('.')[0]
}

const fetchNotices = async () => {
  loading.value = true
  try {
    const res: any = await listNotices()
    notices.value = res.data || []
    window.dispatchEvent(new Event('notices:refresh'))
  } catch (e) {
    // 获取通知失败不弹窗提示
  } finally {
    loading.value = false
  }
}

const handleRead = async (id: number) => {
  await readNotice(id)
  const target = notices.value.find(n => n.id === id)
  if (target) target.isRead = 1
  window.dispatchEvent(new Event('notices:refresh'))
}

const handleDelete = async (id: number) => {
  await deleteNotice(id)
  notices.value = notices.value.filter(n => n.id !== id)
  window.dispatchEvent(new Event('notices:refresh'))
}

onMounted(fetchNotices)
</script>

<style scoped>
.page {
  padding: 16px;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title {
  font-weight: 700;
}
.table {
  width: 100%;
}
</style>
