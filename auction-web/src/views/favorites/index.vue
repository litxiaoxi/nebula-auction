<template>
  <div class="fav-page">
    <div class="page-header">
      <div class="header-content">
        <el-icon :size="24" class="header-icon"><StarFilled /></el-icon>
        <div>
          <h2 class="page-title">商品收藏</h2>
          <p class="page-desc">管理您收藏的拍卖商品</p>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && records.length === 0" description="暂无收藏商品" />

    <el-row v-else :gutter="16">
      <el-col v-for="item in records" :key="item.id" :xs="24" :sm="12" :md="8" :lg="6">
        <el-card class="fav-card" shadow="hover" @click="goDetail(item.productId)">
          <div class="fav-image">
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
          <div class="fav-body">
            <h3 class="fav-name">{{ item.productName }}</h3>
            <div class="fav-price">¥{{ formatMoney(item.productPrice) }}</div>
            <div class="fav-actions" @click.stop>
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
import { StarFilled, Picture, Delete } from '@element-plus/icons-vue'
import { listFavorites, removeFavorite, type FavoriteItem } from '@/api/user'

const router = useRouter()

const records = ref<FavoriteItem[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(8)
const total = ref(0)

const formatMoney = (value: any) => {
  return Number(value || 0).toFixed(2)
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
    const res: any = await listFavorites(currentPage.value, pageSize.value)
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

const doRemove = async (item: FavoriteItem) => {
  try {
    await ElMessageBox.confirm(`确定取消收藏「${item.productName}」吗？`, '提示', {
      type: 'warning'
    })
    await removeFavorite(item.productId)
    ElMessage.success('已取消收藏')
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
.fav-page {
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f5af19, #f12711);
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

.fav-card {
  margin-bottom: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.fav-card:hover {
  transform: translateY(-4px);
}

.fav-image {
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

.fav-image img {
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

.fav-body {
  padding: 12px 0 0;
}

.fav-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.fav-price {
  font-size: 18px;
  font-weight: 700;
  color: #f12711;
  margin-bottom: 12px;
}

.fav-actions {
  display: flex;
  gap: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

@media (max-width: 768px) {
  .fav-page {
    padding: 12px;
  }

  .page-header {
    padding: 16px 18px;
  }
}
</style>
