<template>
  <div class="history-page">
    <div class="page-header">
      <div class="header-content">
        <el-icon :size="24" class="header-icon"><Timer /></el-icon>
        <div>
          <h2 class="page-title">历史浏览</h2>
          <p class="page-desc">您最近浏览过的拍卖商品</p>
        </div>
      </div>
      <el-button v-if="records.length > 0" text @click="doClear" class="clear-btn">
        <el-icon><Delete /></el-icon> 清空记录
      </el-button>
    </div>

    <el-empty v-if="!loading && records.length === 0" description="暂无浏览记录" />

    <el-row v-else :gutter="16">
      <el-col v-for="item in records" :key="item.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="history-card" shadow="hover" @click="goDetail(item.productId)">
          <div class="history-image">
            <img v-if="item.productImage" :src="item.productImage" alt="" />
            <div v-else class="img-placeholder">
              <el-icon :size="36"><Picture /></el-icon>
            </div>
            <el-tag
              size="small"
              :type="statusTagType(item.productStatus)"
              effect="dark"
              class="status-tag"
            >
              {{ statusText(item.productStatus) }}
            </el-tag>
          </div>
          <div class="history-body">
            <h3 class="history-name">{{ item.productName }}</h3>
            <div class="history-meta">
              <span class="history-price">¥{{ formatMoney(item.productPrice) }}</span>
              <span class="history-time">{{ formatTime(item.createTime) }}</span>
            </div>
            <div class="history-actions" @click.stop>
              <el-button size="small" type="primary" plain @click="goDetail(item.productId)">
                查看详情
              </el-button>
              <el-button size="small" type="danger" plain @click="doRemove(item)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[8, 16, 24]"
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer, Picture, Delete } from '@element-plus/icons-vue'
import { listBrowseHistory, deleteBrowseHistory, clearBrowseHistory, type BrowseHistoryItem } from '@/api/user'

const router = useRouter()

const records = ref<BrowseHistoryItem[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(8)
const total = ref(0)

const formatMoney = (value: any) => {
  return Number(value || 0).toFixed(2)
}

const formatTime = (value?: string) => {
  if (!value) return ''
  return value.replace('T', ' ').split('.')[0]
}

const statusText = (status?: number) => {
  const map: Record<number, string> = { 0: '待开始', 1: '竞拍中', 2: '已成交', 3: '已流拍', 4: '已下架' }
  return map[status ?? -1] || '未知'
}

const statusTagType = (status?: number) => {
  const map: Record<number, string> = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger', 4: 'info' }
  return (map[status ?? -1] || 'info') as 'info' | 'success' | 'warning' | 'danger'
}

const fetchList = async () => {
  loading.value = true
  try {
    const res: any = await listBrowseHistory(currentPage.value, pageSize.value)
    records.value = res?.data?.records || []
    total.value = res?.data?.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const goDetail = (productId: number) => {
  router.push(`/product/${productId}`)
}

const doRemove = async (item: BrowseHistoryItem) => {
  try {
    await deleteBrowseHistory(item.id)
    ElMessage.success('已删除')
    fetchList()
  } catch (e) {
  }
}

const doClear = async () => {
  try {
    await ElMessageBox.confirm('确定要清空全部浏览记录吗？此操作不可恢复。', '清空确认', {
      type: 'warning'
    })
    await clearBrowseHistory()
    ElMessage.success('已清空浏览记录')
    currentPage.value = 1
    fetchList()
  } catch (e) {
  }
}

const onPageChange = (page: number) => {
  currentPage.value = page
  fetchList()
}

const onPageSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  fetchList()
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.history-page {
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #667eea, #764ba2);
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

.clear-btn {
  color: #fff;
  border-color: rgba(255,255,255,0.35);
}

.clear-btn:hover {
  border-color: #fff;
  color: #fff;
  background: rgba(255,255,255,0.12);
}

.history-card {
  margin-bottom: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.history-card:hover {
  transform: translateY(-4px);
}

.history-image {
  width: 100%;
  height: 160px;
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.history-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-placeholder {
  color: #c0c4cc;
}

.status-tag {
  position: absolute;
  top: 8px;
  right: 8px;
}

.history-body {
  padding: 12px 0 0;
}

.history-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.history-price {
  font-size: 18px;
  font-weight: 700;
  color: #667eea;
}

.history-time {
  font-size: 12px;
  color: #909399;
}

.history-actions {
  display: flex;
  gap: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

@media (max-width: 768px) {
  .history-page {
    padding: 12px;
  }

  .page-header {
    padding: 16px 18px;
  }
}
</style>
