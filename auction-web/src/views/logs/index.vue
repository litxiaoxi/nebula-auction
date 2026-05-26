<template>
  <div class="logs-page">
    <div class="page-header">
      <div class="header-content">
        <el-icon :size="24" class="header-icon"><Notebook /></el-icon>
        <div>
          <h2 class="page-title">操作日志</h2>
          <p class="page-desc">查看您的操作记录</p>
        </div>
      </div>
    </div>

    <el-table :data="records" stripe v-loading="loading" class="log-table" empty-text="暂无操作记录">
      <el-table-column label="操作类型" width="140">
        <template #default="{ row }">
          <el-tag :type="getOpTagType(row.operation)" size="small" effect="dark">
            {{ row.operation }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作描述" min-width="240" show-overflow-tooltip>
        <template #default="{ row }">
          <span class="desc-text">{{ row.description || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="ipAddress" label="IP地址" width="150" />
      <el-table-column label="时间" width="170">
        <template #default="{ row }">
          <span class="time-text">{{ formatDateTime(row.createTime) }}</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="onPageSizeChange"
        @current-change="onPageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Notebook } from '@element-plus/icons-vue'
import { listOperationLogs, type OperationLogItem } from '@/api/user'

const records = ref<OperationLogItem[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formatDateTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').split('.')[0]
}

const getOpTagType = (op: string) => {
  if (op.includes('删除')) return 'danger'
  if (op.includes('添加') || op.includes('新增')) return 'success'
  if (op.includes('锁定') || op.includes('解锁')) return 'warning'
  if (op.includes('管理员')) return 'warning'
  if (op.includes('修改')) return 'primary'
  if (op.includes('充值') || op.includes('提现')) return 'warning'
  if (op.includes('支付')) return 'success'
  if (op.includes('竞拍')) return ''
  if (op.includes('发货')) return 'primary'
  return 'info'
}

const fetchLogs = async () => {
  loading.value = true
  try {
    const res: any = await listOperationLogs({
      page: currentPage.value,
      pageSize: pageSize.value
    })
    records.value = res?.data?.records || []
    total.value = res?.data?.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const onPageChange = (page: number) => {
  currentPage.value = page
  fetchLogs()
}

const onPageSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  fetchLogs()
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.logs-page {
  padding: 24px;
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: var(--radius-xl);
  color: #fff;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 14px;
}

.header-icon {
  opacity: 0.9;
}

.page-title {
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  line-height: 1.3;
}

.page-desc {
  margin: 2px 0 0;
  font-size: 13px;
  opacity: 0.8;
}

.log-table {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.desc-text {
  color: var(--text-regular);
  font-size: 13px;
}

.time-text {
  color: var(--text-secondary);
  font-size: 13px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

@media (max-width: 768px) {
  .logs-page {
    padding: 12px;
  }

  .page-header {
    padding: 16px 18px;
  }
}
</style>
