<template>
  <div class="home-page">
    <!-- 页面头部 -->
    <div class="page-hero">
      <div class="hero-content">
        <h1 class="hero-title">
          <span class="text-gradient">发现精彩</span>
          拍卖珍品
        </h1>
        <p class="hero-subtitle">全球优质商品，实时竞拍体验</p>
      </div>
      <div class="hero-decoration">
        <div class="decoration-circle"></div>
        <div class="decoration-circle"></div>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-section">
      <div class="filter-header">
        <div class="filter-title">
          <el-icon><Filter /></el-icon>
          <span>筛选条件</span>
        </div>
      </div>
      <div class="filter-controls">
        <el-input
          v-model="keyword"
          placeholder="搜索商品名称..."
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="query.categoryId"
          placeholder="选择分类"
          clearable
          class="category-select"
          @change="handleSearch"
        >
          <template #prefix>
            <el-icon><Folder /></el-icon>
          </template>
          <el-option
            v-for="c in categories"
            :key="c.id"
            :label="c.name"
            :value="c.id"
          />
        </el-select>
        <el-select
          v-model="query.status"
          placeholder="商品状态"
          clearable
          class="status-select"
          @change="handleSearch"
        >
          <template #prefix>
            <el-icon><List /></el-icon>
          </template>
          <el-option label="全部" :value="undefined" />
          <el-option label="待开始" :value="0" />
          <el-option label="竞拍中" :value="1" />
          <el-option label="已成交" :value="2" />
          <el-option label="已流拍" :value="3" />
        </el-select>
        <el-select
          v-model="sortField"
          placeholder="排序方式"
          clearable
          class="sort-select"
          @change="handleSearch"
        >
          <template #prefix>
            <el-icon><Sort /></el-icon>
          </template>
          <el-option label="创建时间" value="createTime" />
          <el-option label="浏览量" value="viewCount" />
          <el-option label="收藏数" value="favoriteCount" />
        </el-select>
        <el-button
          :icon="sortOrder === 'asc' ? SortUp : SortDown"
          class="sort-order-btn"
          @click="toggleSortOrder"
        >
          {{ sortOrder === 'asc' ? '升序' : '降序' }}
        </el-button>
      </div>
    </div>

    <!-- 商品列表 -->
    <el-skeleton :loading="loading" animated>
      <template #template>
        <el-row :gutter="24" class="product-grid">
          <el-col v-for="i in 8" :key="i" :xs="24" :sm="12" :md="8" :lg="6">
            <el-card class="product-card skeleton-card" shadow="hover">
              <el-skeleton-item variant="image" class="card-image" />
              <div class="card-content">
                <el-skeleton-item variant="text" style="width: 70%" />
                <el-skeleton-item variant="text" style="width: 50%; margin-top: 12px" />
                <el-skeleton-item variant="text" style="width: 60%; margin-top: 12px" />
              </div>
            </el-card>
          </el-col>
        </el-row>
      </template>

      <template #default>
        <el-empty v-if="products.length === 0" class="empty-state">
          <template #image>
            <el-icon class="empty-icon"><Box /></el-icon>
          </template>
          <template #description>
            <p class="empty-text">暂无拍卖商品</p>
            <p class="empty-hint">稍后再来看看，或许会有惊喜</p>
          </template>
        </el-empty>

        <template v-else>
          <el-row :gutter="24" class="product-grid">
            <el-col
              v-for="item in products"
              :key="item.id"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
              class="product-col"
            >
              <el-card
                class="product-card card-hover"
                shadow="hover"
                @click="goDetail(item.id)"
              >
                <div class="card-image-wrapper">
                  <img
                    class="card-image"
                    :src="getCover(item.images)"
                    alt=""
                    loading="lazy"
                  />
                  <el-tag
                    class="status-tag"
                    size="small"
                    :type="getStatusTagType(item.status)"
                    effect="dark"
                  >
                    {{ getStatusText(item.status) }}
                  </el-tag>
                  <div class="countdown-overlay" v-if="getCountdownText(item)">
                    <el-icon><Timer /></el-icon>
                    <span>{{ getCountdownText(item) }}</span>
                  </div>
                </div>
                <div class="card-content">
                  <h3 class="product-name">{{ item.name }}</h3>
                  <div class="price-section">
                    <div class="current-price">
                      <span class="price-label">当前价</span>
                      <span class="price-value">¥{{ formatMoney(item.currentPrice) }}</span>
                    </div>
                  </div>
                  <el-divider class="card-divider" />
                  <div class="meta-info">
                    <div class="meta-item">
                      <el-icon><Money /></el-icon>
                      <span>起拍价 ¥{{ formatMoney(item.startPrice) }}</span>
                    </div>
                    <div class="meta-bottom">
                      <div class="meta-item">
                        <el-icon><Coin /></el-icon>
                        <span>保证金 ¥{{ formatMoney(item.deposit) }}</span>
                      </div>
                      <div class="meta-favorite">
                        <el-icon><Star /></el-icon>
                        <span>{{ item.favoriteCount || 0 }} 人收藏</span>
                      </div>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <div class="pagination-wrap" v-if="pagination.total > 0">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.pageSize"
              :total="pagination.total"
              :page-sizes="[12, 24, 36]"
              layout="total, sizes, prev, pager, next, jumper"
              background
              @current-change="handlePageChange"
              @size-change="handleSizeChange"
            />
          </div>
        </template>
      </template>
    </el-skeleton>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Filter,
  Folder,
  Box,
  Timer,
  Money,
  Coin,
  Search,
  List,
  Star,
  Sort,
  SortUp,
  SortDown
} from '@element-plus/icons-vue'
import { listCategories, type CategoryItem } from '@/api/category'
import { listProducts, type ProductItem } from '@/api/product'

const router = useRouter()

const PLACEHOLDER_IMAGE =
  'data:image/svg+xml;utf8,' +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" width="800" height="450">
      <rect width="100%" height="100%" fill="#f8f9fa"/>
      <circle cx="400" cy="200" r="80" fill="#e9ecef"/>
      <text x="50%" y="55%" dominant-baseline="middle" text-anchor="middle" fill="#adb5bd" font-size="24" font-family="Arial, sans-serif">
        星云拍场
      </text>
    </svg>`
  )

const loading = ref(false)
const categories = ref<CategoryItem[]>([])
const products = ref<ProductItem[]>([])
const keyword = ref('')

const query = reactive<{ categoryId?: number; status?: number }>({})
const sortField = ref<string>('createTime')
const sortOrder = ref<string>('desc')
const pagination = reactive({
  page: 1,
  pageSize: 12,
  total: 0
})

const nowTs = ref<number>(Date.now())
let timer: number | undefined

const fetchCategories = async () => {
  try {
    const res: any = await listCategories()
    categories.value = res.data || []
  } catch (e) {
    console.error('获取分类失败', e)
  }
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    if (query.categoryId) params.categoryId = query.categoryId
    if (query.status !== undefined) params.status = query.status
    if (keyword.value) params.name = keyword.value
    if (sortField.value) params.sortField = sortField.value
    params.sortOrder = sortOrder.value
    const res: any = await listProducts(params)
    const data = res.data
    products.value = data?.records || []
    pagination.total = data?.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchProducts()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchProducts()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchProducts()
}

const toggleSortOrder = () => {
  sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  handleSearch()
}

const goDetail = (id: number) => {
  router.push(`/product/${id}`)
}

const parseImages = (images?: string): string[] => {
  if (!images) return []
  const text = images.trim()
  if (!text) return []
  if (text.startsWith('[')) {
    try {
      const arr = JSON.parse(text)
      if (Array.isArray(arr)) return arr.filter(Boolean)
    } catch (e) {}
  }
  return text.split(',').map(s => s.trim()).filter(Boolean)
}

const getCover = (images?: string) => {
  const list = parseImages(images)
  return list[0] || PLACEHOLDER_IMAGE
}

const formatMoney = (value: any) => {
  const n = Number(value || 0)
  return n.toFixed(2)
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0:
      return '待开始'
    case 1:
      return '竞拍中'
    case 2:
      return '已成交'
    case 3:
      return '已流拍'
    default:
      return '未知'
  }
}

const getStatusTagType = (status: number) => {
  switch (status) {
    case 0:
      return 'info'
    case 1:
      return 'success'
    case 2:
      return 'warning'
    case 3:
      return 'danger'
    default:
      return 'info'
  }
}

const formatDuration = (ms: number) => {
  const totalSeconds = Math.max(0, Math.floor(ms / 1000))
  const days = Math.floor(totalSeconds / 86400)
  const hours = Math.floor((totalSeconds % 86400) / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = totalSeconds % 60

  const hh = String(hours).padStart(2, '0')
  const mm = String(minutes).padStart(2, '0')
  const ss = String(seconds).padStart(2, '0')
  if (days > 0) return `${days}天 ${hh}:${mm}:${ss}`
  return `${hh}:${mm}:${ss}`
}

const getCountdownText = (item: ProductItem) => {
  const now = nowTs.value
  const start = new Date(item.startTime).getTime()
  const end = new Date(item.endTime).getTime()

  if (item.status === 0) {
    const ms = start - now
    if (ms <= 0) return '即将开始'
    return `距开始：${formatDuration(ms)}`
  }
  if (item.status === 1) {
    const ms = end - now
    if (ms <= 0) return '即将结束'
    return `距结束：${formatDuration(ms)}`
  }
  return ''
}

onMounted(async () => {
  await fetchCategories()
  await fetchProducts()
  timer = window.setInterval(() => {
    nowTs.value = Date.now()
  }, 1000)
})

onBeforeUnmount(() => {
  if (timer) window.clearInterval(timer)
})
</script>

<style scoped>
.home-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

/* 英雄区域 */
.page-hero {
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 48px 40px;
  margin-bottom: 32px;
  overflow: hidden;
  color: white;
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 12px;
  line-height: 1.3;
}

.hero-subtitle {
  font-size: 16px;
  opacity: 0.9;
}

.hero-decoration {
  position: absolute;
  top: 0;
  right: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.decoration-circle:first-child {
  width: 200px;
  height: 200px;
  top: -80px;
  right: -40px;
}

.decoration-circle:last-child {
  width: 120px;
  height: 120px;
  bottom: -40px;
  right: 120px;
}

/* 筛选区域 */
.filter-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.filter-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  padding-bottom: 14px;
  border-bottom: 1px solid #f0f0f0;
}

.filter-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.filter-title .el-icon {
  color: #667eea;
}

.filter-controls {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.search-input {
  width: 260px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: none;
  background: #f5f7fa;
  transition: all 0.25s;
}

.search-input :deep(.el-input__wrapper:hover) {
  background: #eef0f4;
}

.search-input :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 1px #667eea inset;
}

.category-select {
  width: 180px;
}

.category-select :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: none;
  background: #f5f7fa;
}

.category-select :deep(.el-input__wrapper:hover) {
  background: #eef0f4;
}

.status-select {
  width: 150px;
}

.status-select :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: none;
  background: #f5f7fa;
}

.status-select :deep(.el-input__wrapper:hover) {
  background: #eef0f4;
}

.sort-select {
  width: 150px;
}

.sort-select :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: none;
  background: #f5f7fa;
}

.sort-select :deep(.el-input__wrapper:hover) {
  background: #eef0f4;
}

.sort-order-btn {
  border-radius: 10px;
  height: 40px;
  padding: 0 16px;
}

/* 产品网格 */
.product-grid {
  margin-bottom: 24px;
}

.product-col {
  margin-bottom: 24px;
}

/* 产品卡片 */
.product-card {
  border-radius: 16px;
  overflow: hidden;
  border: none;
  transition: var(--transition-normal);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-8px);
}

.skeleton-card {
  height: 380px;
}

/* 图片区域 */
.card-image-wrapper {
  position: relative;
  overflow: hidden;
  border-radius: 12px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
}

.card-image {
  display: block;
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: var(--transition-slow);
}

.product-card:hover .card-image {
  transform: scale(1.08);
}

.status-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  border-radius: 8px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.countdown-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.8), transparent);
  color: white;
  padding: 24px 12px 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
  opacity: 0;
  transform: translateY(10px);
  transition: var(--transition-fast);
}

.product-card:hover .countdown-overlay {
  opacity: 1;
  transform: translateY(0);
}

/* 内容区域 */
.card-content {
  padding: 16px 4px 4px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.price-section {
  margin-bottom: 12px;
}

.current-price {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.price-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.price-value {
  font-size: 22px;
  font-weight: 800;
  color: var(--danger-color);
  line-height: 1;
}

.card-divider {
  margin: 12px 0;
  border-color: var(--border-lighter);
}

.meta-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-regular);
}

.meta-item .el-icon {
  color: var(--text-secondary);
}

.meta-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.meta-favorite {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #7c3aed;
}

.meta-favorite .el-icon {
  font-size: 13px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 32px 0 8px;
}

/* 空状态 */
.empty-state {
  padding: 80px 40px;
}

.empty-icon {
  font-size: 80px;
  color: var(--border-color);
}

.empty-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.empty-hint {
  color: var(--text-secondary);
}

/* 响应式 */
@media (max-width: 768px) {
  .home-page {
    padding: 16px;
  }

  .page-hero {
    padding: 32px 24px;
    border-radius: 16px;
  }

  .hero-title {
    font-size: 28px;
  }

  .filter-section {
    padding: 16px;
    border-radius: 12px;
  }

  .filter-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-controls {
    width: 100%;
  }

  .category-select {
    width: 100%;
  }

  .search-input {
    width: 100%;
  }

  .status-select {
    width: 100%;
  }

  .sort-select {
    width: 100%;
  }

  .sort-order-btn {
    width: 100%;
  }

  .card-image {
    height: 180px;
  }

  .product-card {
    border-radius: 12px;
  }
}
</style>
