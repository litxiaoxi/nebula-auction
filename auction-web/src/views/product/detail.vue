<template>
  <div class="detail-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item to="/home">首页</el-breadcrumb-item>
      <el-breadcrumb-item>商品详情</el-breadcrumb-item>
    </el-breadcrumb>

    <el-skeleton :loading="loading" animated>
      <template #template>
        <el-card class="product-card skeleton">
          <el-row :gutter="32">
            <el-col :xs="24" :md="12">
              <el-skeleton-item variant="image" class="image-skeleton" />
            </el-col>
            <el-col :xs="24" :md="12">
              <div style="padding: 20px 0">
                <el-skeleton-item variant="text" style="width: 60%; height: 32px" />
                <el-skeleton-item variant="text" style="width: 40%; margin-top: 16px; height: 24px" />
                <el-skeleton-item variant="text" style="width: 80%; margin-top: 24px" />
                <el-skeleton-item variant="text" style="width: 70%; margin-top: 12px" />
                <el-skeleton-item variant="text" style="width: 50%; margin-top: 12px" />
              </div>
            </el-col>
          </el-row>
        </el-card>
      </template>

      <template #default>
        <el-card class="product-card">
          <el-row :gutter="32">
            <!-- 左侧图片 -->
            <el-col :xs="24" :md="12">
              <div class="image-section">
                <el-carousel ref="carouselRef" height="420px" indicator-position="outside" v-if="imageList.length > 1">
                  <el-carousel-item v-for="(img, idx) in imageList" :key="idx">
                    <img class="carousel-img" :src="img" alt="" />
                  </el-carousel-item>
                </el-carousel>
                <div v-else class="single-image">
                  <img class="carousel-img" :src="imageList[0] || placeholder" alt="" />
                </div>

                <!-- 图片缩略图 -->
                <div class="thumbnail-list" v-if="imageList.length > 1">
                  <div
                    v-for="(img, idx) in imageList"
                    :key="idx"
                    class="thumbnail-item"
                    :class="{ active: currentImageIndex === idx }"
                    @click="switchImage(idx)"
                  >
                    <img :src="img" alt="" />
                  </div>
                </div>
              </div>
            </el-col>

            <!-- 右侧信息 -->
            <el-col :xs="24" :md="12">
              <div class="info-section">
                <!-- 标题和状态 -->
                <div class="header-row">
                  <h1 class="product-title">{{ product?.name }}</h1>
                  <el-tag
                    size="large"
                    :type="statusTagType"
                    effect="dark"
                    class="status-badge"
                  >
                    {{ statusText }}
                  </el-tag>
                </div>

                <!-- 价格信息 -->
                <div class="price-section">
                  <div class="price-box">
                    <div class="price-item">
                      <span class="price-label">当前价</span>
                      <span class="price-value highlight">¥{{ formatMoney(product?.currentPrice) }}</span>
                    </div>
                    <div class="price-divider"></div>
                    <div class="price-item">
                      <span class="price-label">起拍价</span>
                      <span class="price-value">¥{{ formatMoney(product?.startPrice) }}</span>
                    </div>
                    <div class="price-divider"></div>
                    <div class="price-item">
                      <span class="price-label">加价幅度</span>
                      <span class="price-value">¥{{ formatMoney(product?.bidIncrement) }}</span>
                    </div>
                    <div class="price-divider"></div>
                    <div class="price-item">
                      <span class="price-label">保证金</span>
                      <span class="price-value">¥{{ formatMoney(product?.deposit) }}</span>
                    </div>
                  </div>
                </div>

                <!-- 倒计时 -->
                <div class="countdown-section" v-if="countdownText">
                  <div class="countdown-box" :class="{ urgent: isUrgent }">
                    <el-icon class="countdown-icon"><Timer /></el-icon>
                    <span class="countdown-text">{{ countdownText }}</span>
                  </div>
                </div>

                <!-- 统计信息 -->
                <div class="stats-row">
                  <div class="stat-item">
                    <el-icon><User /></el-icon>
                    <span class="stat-value">{{ product?.bidderCount || 0 }}</span>
                    <span class="stat-label">竞拍</span>
                  </div>
                  <div class="stat-item">
                    <el-icon><TrendCharts /></el-icon>
                    <span class="stat-value">{{ product?.bidCount || 0 }}</span>
                    <span class="stat-label">出价</span>
                  </div>
                  <div class="stat-item">
                    <el-icon><View /></el-icon>
                    <span class="stat-value">{{ product?.viewCount || 0 }}</span>
                    <span class="stat-label">浏览</span>
                  </div>
                  <div class="stat-item">
                    <el-icon><Star /></el-icon>
                    <span class="stat-value">{{ product?.favoriteCount || 0 }}</span>
                    <span class="stat-label">收藏</span>
                  </div>
                </div>

                <!-- 详细信息 -->
                <el-descriptions :column="1" border class="detail-descriptions">
                  <el-descriptions-item label="开始时间">
                    <el-icon class="label-icon"><Calendar /></el-icon>
                    {{ formatDateTime(product?.startTime) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="结束时间">
                    <el-icon class="label-icon"><Clock /></el-icon>
                    {{ formatDateTime(product?.endTime) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="延迟周期">
                    <el-icon class="label-icon"><Timer /></el-icon>
                    {{ (product?.delaySeconds || 120) }} 秒（结束前出价将自动延后）
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 操作按钮 -->
                <div class="action-buttons">
                  <el-button
                    type="primary"
                    size="large"
                    :disabled="product?.status !== 1"
                    @click="openBidDialog"
                    class="bid-button"
                  >
                    <el-icon><TrendCharts /></el-icon>
                    去出价
                  </el-button>
                  <el-button
                    size="large"
                    :type="isFavorited ? 'warning' : 'default'"
                    @click="doToggleFavorite"
                    class="fav-button"
                  >
                    <el-icon><StarFilled v-if="isFavorited" /><Star v-else /></el-icon>
                    {{ isFavorited ? '已收藏' : '收藏' }}
                  </el-button>
                  <el-button size="large" @click="router.back()" class="back-button">
                    <el-icon><Back /></el-icon>
                    返回
                  </el-button>
                </div>
              </div>
            </el-col>
          </el-row>

          <el-divider class="section-divider">
            <span class="divider-text">商品详情</span>
          </el-divider>

          <!-- 出价记录 -->
          <div class="records-section">
            <div class="section-header">
              <h2 class="section-title">
                <el-icon><List /></el-icon>
                出价记录
              </h2>
              <span class="record-count" v-if="bidRecords.length > 0">
                共 {{ bidRecords.length }} 条记录
              </span>
            </div>

            <el-empty v-if="bidRecords.length === 0" description="暂无出价记录" />

            <el-table
              v-else
              :data="bidRecords"
              stripe
              class="bid-table"
              :row-class-name="tableRowClassName"
            >
              <el-table-column label="排名" width="80" align="center">
                <template #default="{ $index }">
                  <el-tag
                    :type="getRankTagType($index)"
                    effect="dark"
                    class="rank-tag"
                  >
                    {{ $index + 1 }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="出价时间" min-width="180">
                <template #default="{ row }">
                  <div class="time-cell">
                    <el-icon><Clock /></el-icon>
                    {{ formatDateTime(row.bidTime) }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="userId" label="用户昵称" width="140" align="center">
                <template #default="{ row }">
                  <span class="user-id">{{ row.nickname || formatUserId(row.userId) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="bidPrice" label="出价金额" min-width="140" align="center">
                <template #default="{ row }">
                  <span class="price-cell">¥{{ formatMoney(row.bidPrice) }}</span>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 商品描述 -->
          <div class="description-section">
            <h2 class="section-title">
              <el-icon><Document /></el-icon>
              商品描述
            </h2>
            <div class="description-content">
              {{ product?.description || '暂无详细描述' }}
            </div>
          </div>
        </el-card>
      </template>
    </el-skeleton>

    <!-- 出价对话框 -->
    <el-dialog
      v-model="bidDialog"
      title="出价"
      width="500px"
      class="bid-dialog"
      :close-on-click-modal="false"
    >
      <el-alert
        v-if="product"
        type="warning"
        :closable="false"
        :title="`首次对该商品出价会扣除保证金：${formatMoney(product.deposit)}，请确保余额充足。`"
        class="bid-alert"
        show-icon
      />

      <el-form label-position="top" class="bid-form">
        <el-form-item label="当前价">
          <div class="dialog-price">
            <span class="dialog-price-value">¥{{ formatMoney(product?.currentPrice) }}</span>
          </div>
        </el-form-item>

        <el-form-item label="最低出价">
          <div class="dialog-price">
            <span class="dialog-min-price">¥{{ formatMoney((Number(product?.currentPrice || 0) + Number(product?.bidIncrement || 0))) }}（当前价 + 加价幅度）</span>
          </div>
        </el-form-item>

        <el-form-item label="我的出价">
          <el-input-number
            v-model="bidPrice"
            :min="0"
            :max="MAX_BID_PRICE"
            :step="1"
            :precision="2"
            :controls="true"
            size="large"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="我的余额">
          <div class="balance-display">
            <el-icon><Wallet /></el-icon>
            <span class="balance-value">
              {{ userStore.balance === null ? '-' : `¥${Number(userStore.balance).toFixed(2)}` }}
            </span>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="bidDialog = false" size="large">取消</el-button>
          <el-button type="primary" :loading="bidSubmitting" @click="submitBid" size="large">
            确认出价
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Timer,
  Calendar,
  Clock,
  TrendCharts,
  Back,
  List,
  Document,
  Wallet,
  Star,
  StarFilled,
  User,
  View
} from '@element-plus/icons-vue'
import { getProductDetail, type ProductItem } from '@/api/product'
import { doBid, listBidRecords, type BidRecordItem } from '@/api/bid'
import { checkFavorite, toggleFavorite, recordBrowse } from '@/api/user'
import { useUserStore } from '@/store/user'
import { connectWebSocket, disconnectWebSocket } from '@/utils/websocket'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const product = ref<ProductItem | null>(null)
const currentImageIndex = ref(0)
const carouselRef = ref()

const MAX_BID_PRICE = 99999999.99

const placeholder =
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

const nowTs = ref<number>(Date.now())
let timer: number | undefined
let refreshTimer: number | undefined
const refreshing = ref(false)

const userStore = useUserStore()

const bidDialog = ref(false)
const bidSubmitting = ref(false)
const bidPrice = ref<number | null>(null)
const isFavorited = ref(false)
const favToggling = ref(false)
const bidRecords = ref<BidRecordItem[]>([])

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

const imageList = computed(() => parseImages(product.value?.images))

const formatMoney = (value: any) => {
  const n = Number(value || 0)
  return n.toFixed(2)
}

const formatDateTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').split('.')[0]
}

const formatUserId = (userId: number) => {
  const str = String(userId)
  return '用户' + str.substring(str.length - 4)
}

const switchImage = (index: number) => {
  currentImageIndex.value = index
  if (carouselRef.value) {
    carouselRef.value.setActiveItem(index)
  }
}

const statusText = computed(() => {
  switch (product.value?.status) {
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
})

const statusTagType = computed(() => {
  switch (product.value?.status) {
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
})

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

const countdownText = computed(() => {
  if (!product.value) return ''
  const now = nowTs.value
  const start = new Date(product.value.startTime).getTime()
  const end = new Date(product.value.endTime).getTime()

  if (product.value.status === 0) {
    const ms = start - now
    if (ms <= 0) return '即将开始'
    return `距开始：${formatDuration(ms)}`
  }
  if (product.value.status === 1) {
    const ms = end - now
    if (ms <= 0) return '即将结束'
    return `距结束：${formatDuration(ms)}`
  }
  return ''
})

const isUrgent = computed(() => {
  if (!product.value || product.value.status !== 1) return false
  const end = new Date(product.value.endTime).getTime()
  return end - nowTs.value < 300000 // 小于5分钟
})

const fetchDetail = async (options?: { silent?: boolean }) => {
  const id = Number(route.params.id)
  if (!id) return
  if (!options?.silent) {
    loading.value = true
  }
  try {
    const res: any = await getProductDetail(id)
    product.value = res.data
    if (product.value) {
      if (!bidDialog.value) {
        const base = Number(product.value.currentPrice || 0)
        const inc = Number(product.value.bidIncrement || 0)
        bidPrice.value = Number((base + inc).toFixed(2))
      }
      if (!options?.silent) {
        checkFavStatus()
        recordBrowseProduct()
      }
    }
  } catch (e) {
    // 获取商品详情失败不弹窗提示
  } finally {
    if (!options?.silent) {
      loading.value = false
    }
  }
}

const fetchBidRecords = async () => {
  const id = Number(route.params.id)
  if (!id) return
  try {
    const res: any = await listBidRecords(id)
    bidRecords.value = res.data || []
  } catch (e) {
  }
}

const refreshLiveData = async () => {
  if (document.hidden) return
  if (!product.value) return
  if (refreshing.value) return

  refreshing.value = true
  try {
    await Promise.all([fetchDetail({ silent: true }), fetchBidRecords()])
  } catch (e) {
  } finally {
    refreshing.value = false
  }
}

const handleWsBidUpdate = (data: any) => {
  if (!product.value) return

  if (data.currentPrice != null) {
    product.value.currentPrice = data.currentPrice
  }
  if (data.bidCount != null) {
    product.value.bidCount = data.bidCount
  }
  if (data.bidderCount != null) {
    product.value.bidderCount = data.bidderCount
  }
  if (data.newEndTime) {
    product.value.endTime = data.newEndTime
  }

  if (data.bidId && data.userId && data.bidPrice && data.bidTime) {
    const newRecord: BidRecordItem = {
      id: data.bidId,
      productId: product.value.id,
      userId: data.userId,
      bidPrice: data.bidPrice,
      bidTime: data.bidTime,
      nickname: '用户' + String(data.userId).slice(-4)
    }
    bidRecords.value.unshift(newRecord)
  }

  if (!bidDialog.value) {
    const base = Number(data.currentPrice || product.value.currentPrice || 0)
    const inc = Number(product.value.bidIncrement || 0)
    bidPrice.value = Number((base + inc).toFixed(2))
  }
}

const handleWsAuctionEnd = (data: any) => {
  if (!product.value) return
  if (data.status != null) {
    product.value.status = data.status
  }
  if (data.finalPrice != null) {
    product.value.currentPrice = data.finalPrice
  }
}

const handleWsProductStats = (data: any) => {
  if (!product.value) return
  if (data.bidCount != null) product.value.bidCount = data.bidCount
  if (data.bidderCount != null) product.value.bidderCount = data.bidderCount
  if (data.viewCount != null) product.value.viewCount = data.viewCount
  if (data.favoriteCount != null) product.value.favoriteCount = data.favoriteCount
  if (data.currentPrice != null) product.value.currentPrice = data.currentPrice
  if (data.endTime != null) product.value.endTime = data.endTime
}

const handleWsProductUpdate = (data: any) => {
  if (!product.value) return
  if (data.action === 'DELETE') {
    router.replace('/')
    return
  }
  if (data.name != null) product.value.name = data.name
  if (data.categoryId != null) product.value.categoryId = data.categoryId
  if (data.description !== undefined) product.value.description = data.description
  if (data.images !== undefined) product.value.images = data.images
  if (data.startPrice != null) product.value.startPrice = data.startPrice
  if (data.currentPrice != null) product.value.currentPrice = data.currentPrice
  if (data.deposit != null) product.value.deposit = data.deposit
  if (data.bidIncrement != null) product.value.bidIncrement = data.bidIncrement
  if (data.delaySeconds != null) product.value.delaySeconds = data.delaySeconds
  if (data.startTime != null) product.value.startTime = data.startTime
  if (data.endTime != null) product.value.endTime = data.endTime
  if (data.status != null) product.value.status = data.status
}

const openBidDialog = async () => {
  if (!product.value) return
  if (!userStore.token && !localStorage.getItem('token')) {
    router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  bidDialog.value = true
  const base = Number(product.value.currentPrice || 0)
  const inc = Number(product.value.bidIncrement || 0)
  bidPrice.value = Number((base + inc).toFixed(2))
  if (userStore.balance === null) {
    try {
      await userStore.getBalance()
    } catch (e) {}
  }
}

const checkFavStatus = async () => {
  if (!userStore.token && !localStorage.getItem('token')) return
  if (!product.value) return
  try {
    const res: any = await checkFavorite(product.value.id)
    isFavorited.value = res?.data?.favorited ?? false
  } catch (e) {}
}

const doToggleFavorite = async () => {
  if (!userStore.token && !localStorage.getItem('token')) {
    router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  if (!product.value || favToggling.value) return
  favToggling.value = true
  try {
    const p = product.value
    const res: any = await toggleFavorite(
      p.id, p.name, parseImages(p.images)[0] || '',
      Number(p.currentPrice || 0), p.status
    )
    isFavorited.value = res?.data?.favorited ?? false
    ElMessage.success(isFavorited.value ? '已收藏' : '已取消收藏')
  } catch (e) {
  } finally {
    favToggling.value = false
  }
}

const recordBrowseProduct = () => {
  if (!userStore.token && !localStorage.getItem('token')) return
  if (!product.value) return
  const p = product.value
  recordBrowse(p.id, p.name, parseImages(p.images)[0] || '', Number(p.currentPrice || 0), p.status).catch(() => {})
}

const submitBid = async () => {
  if (!product.value) return
  const id = Number(product.value.id)
  const price = Number(bidPrice.value)
  const current = Number(product.value.currentPrice || 0)
  const increment = Number(product.value.bidIncrement || 0)
  const minPrice = current + increment
  if (!Number.isFinite(price)) {
    ElMessage.warning('请输入正确的出价金额')
    return
  }
  if (price < minPrice) {
    ElMessage.warning(`出价不得低于当前价 + 加价幅度（¥${minPrice.toFixed(2)}）`)
    return
  }
  if (price > MAX_BID_PRICE) {
    ElMessage.warning(`出价过高，单次出价上限为 ${MAX_BID_PRICE}`)
    return
  }
  bidSubmitting.value = true
  try {
    await doBid({ productId: id, bidPrice: price })
    ElMessage.success('出价成功')
    await fetchDetail()
    await fetchBidRecords()
    await userStore.getBalance()
    bidDialog.value = false
  } catch (e) {
  } finally {
    bidSubmitting.value = false
  }
}

const getRankTagType = (index: number) => {
  switch (index) {
    case 0:
      return 'warning' // 金色
    case 1:
      return 'info' // 银色
    case 2:
      return 'danger' // 铜色
    default:
      return ''
  }
}

const tableRowClassName = ({ rowIndex }: { rowIndex: number }) => {
  if (rowIndex === 0) return 'highlight-row'
  return ''
}

onMounted(async () => {
  await fetchDetail()
  await fetchBidRecords()
  timer = window.setInterval(() => {
    nowTs.value = Date.now()
  }, 1000)
  refreshTimer = window.setInterval(() => {
    refreshLiveData()
  }, 30000)

  const id = Number(route.params.id)
  if (id) {
    connectWebSocket({
      productId: id,
      onBidUpdate: handleWsBidUpdate,
      onAuctionEnd: handleWsAuctionEnd,
      onProductStats: handleWsProductStats,
      onProductUpdate: handleWsProductUpdate
    })
  }
})

onBeforeUnmount(() => {
  if (timer) window.clearInterval(timer)
  if (refreshTimer) window.clearInterval(refreshTimer)
  disconnectWebSocket()
})
</script>

<style scoped>
.detail-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 24px;
}

.product-card {
  border-radius: 20px;
  overflow: hidden;
}

/* 图片区域 */
.image-section {
  position: sticky;
  top: 24px;
}

.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
}

.single-image {
  border-radius: 16px;
  overflow: hidden;
}

.thumbnail-list {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.thumbnail-item {
  flex-shrink: 0;
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: var(--transition-fast);
}

.thumbnail-item:hover {
  border-color: var(--primary-light);
}

.thumbnail-item.active {
  border-color: var(--primary-color);
}

.thumbnail-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 信息区域 */
.info-section {
  padding: 20px 0;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 24px;
}

.product-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.4;
  flex: 1;
}

.status-badge {
  flex-shrink: 0;
  border-radius: 10px;
  padding: 8px 16px;
  font-weight: 600;
}

/* 价格区域 */
.price-section {
  margin-bottom: 24px;
}

.price-box {
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  justify-content: space-around;
  gap: 16px;
}

.price-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  text-align: center;
}

.price-label {
  font-size: 13px;
  color: var(--text-secondary);
}

.price-value {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.price-value.highlight {
  font-size: 28px;
  font-weight: 800;
  color: var(--danger-color);
}

.price-divider {
  width: 1px;
  height: 40px;
  background: var(--border-color);
}

/* 倒计时 */
.countdown-section {
  margin-bottom: 24px;
}

.countdown-box {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 16px 24px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.countdown-box.urgent {
  background: linear-gradient(135deg, #f56c6c 0%, #e64a4a 100%);
  animation: pulse 1.5s ease-in-out infinite;
}

.countdown-icon {
  font-size: 24px;
}

.countdown-text {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 1px;
}

.stats-row {
  display: flex;
  justify-content: space-around;
  padding: 16px 8px;
  background: var(--el-fill-color-light);
  border-radius: 12px;
  margin-top: 12px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-item .el-icon {
  font-size: 16px;
  color: var(--el-text-color-secondary);
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

/* 描述列表 */
.detail-descriptions {
  margin-bottom: 24px;
}

.detail-descriptions :deep(.el-descriptions__label) {
  font-weight: 500;
  background: var(--bg-page);
}

.label-icon {
  margin-right: 6px;
  color: var(--primary-color);
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 16px;
}

.bid-button {
  flex: 1;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: var(--transition-fast);
}

.bid-button:not(:disabled):hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.back-button {
  height: 48px;
  font-size: 16px;
  border-radius: 12px;
}

.fav-button {
  height: 48px;
  font-size: 15px;
  font-weight: 500;
  border-radius: 12px;
}

/* 分割线 */
.section-divider {
  margin: 32px 0;
}

.divider-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-secondary);
}

/* 出价记录 */
.records-section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.record-count {
  color: var(--text-secondary);
  font-size: 14px;
}

.bid-table {
  border-radius: 12px;
  overflow: hidden;
}

.rank-tag {
  font-weight: 700;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-regular);
}

.user-id {
  font-weight: 500;
  color: var(--text-regular);
}

.price-cell {
  font-weight: 700;
  color: var(--danger-color);
  font-size: 16px;
}

:deep(.highlight-row) {
  background-color: #fef0f0 !important;
}

/* 商品描述 */
.description-section {
  margin-top: 32px;
}

.description-content {
  background: var(--bg-page);
  padding: 24px;
  border-radius: 12px;
  color: var(--text-regular);
  line-height: 1.8;
  white-space: pre-wrap;
  font-size: 15px;
}

/* 出价对话框 */
.bid-dialog :deep(.el-dialog) {
  border-radius: 20px;
}

.bid-alert {
  margin-bottom: 20px;
  border-radius: 12px;
}

.bid-form {
  padding: 0 8px;
}

.dialog-price {
  display: flex;
  align-items: center;
}

.dialog-price-value {
  font-size: 24px;
  font-weight: 800;
  color: var(--danger-color);
}

.dialog-min-price {
  font-size: 15px;
  font-weight: 600;
  color: var(--primary-color);
}

.balance-display {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: var(--text-primary);
}

.balance-value {
  font-weight: 600;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.dialog-footer .el-button {
  border-radius: 10px;
  padding: 12px 24px;
}

/* 响应式 */
@media (max-width: 768px) {
  .detail-page {
    padding: 16px;
  }

  .image-section {
    position: static;
  }

  .header-row {
    flex-direction: column;
  }

  .product-title {
    font-size: 22px;
  }

  .price-box {
    flex-direction: column;
    gap: 16px;
  }

  .price-divider {
    width: 100%;
    height: 1px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .bid-button,
  .fav-button,
  .back-button {
    width: 100%;
  }
}
</style>
