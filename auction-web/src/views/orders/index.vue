<template>
  <div class="orders-page">
    <div class="page-hero">
      <div class="hero-content">
        <div class="hero-icon">
          <el-icon :size="28"><Document /></el-icon>
        </div>
        <div class="hero-text">
          <h1 class="hero-title">我的订单</h1>
          <p class="hero-subtitle">管理您的竞拍订单，追踪物流信息</p>
        </div>
      </div>
      <div class="hero-stats">
        <div class="stat-card" v-for="stat in statusStats" :key="stat.key" :class="stat.key">
          <span class="stat-value">{{ stat.value }}</span>
          <span class="stat-label">{{ stat.label }}</span>
        </div>
      </div>
    </div>

    <div class="orders-container">
      <el-skeleton :loading="loading" animated :throttle="0">
        <template #template>
          <el-card shadow="never" class="content-card">
            <div class="skeleton-header">
              <el-skeleton-item variant="text" style="width: 200px; height: 32px" />
              <el-skeleton-item variant="text" style="width: 120px; height: 14px" />
            </div>
            <div v-for="i in 4" :key="i" class="skeleton-row">
              <el-skeleton-item variant="text" style="width: 100%; height: 56px" />
            </div>
          </el-card>
        </template>

        <template #default>
          <el-card shadow="never" class="content-card">
            <template #header>
              <div class="card-header">
                <div class="header-left">
                  <el-icon class="header-icon"><List /></el-icon>
                  <span class="header-title">订单列表</span>
                  <el-tag size="small" round effect="plain" type="info">{{ orders.length }} 条记录</el-tag>
                </div>
                <el-button :icon="Refresh" circle @click="fetchOrders" :loading="loading" />
              </div>
            </template>

            <div v-if="orders.length === 0" class="empty-state">
              <div class="empty-illustration">
                <el-icon :size="72"><Box /></el-icon>
              </div>
              <h3 class="empty-title">暂无订单</h3>
              <p class="empty-desc">您还没有任何竞拍订单，快去参与竞拍吧</p>
              <el-button type="primary" @click="$router.push('/')" round>
                <el-icon><Goods /></el-icon>
                去参与竞拍
              </el-button>
            </div>

            <div v-else class="table-wrapper">
              <el-table
                :data="orders"
                v-loading="loading"
                class="orders-table"
                :header-cell-style="tableHeaderStyle"
                :cell-style="tableCellStyle"
                row-class-name="order-row"
                stripe
              >
                <el-table-column prop="orderSn" label="订单号" min-width="185">
                  <template #default="{ row }">
                    <div class="order-sn-cell">
                      <el-icon :size="14" class="sn-icon"><Ticket /></el-icon>
                      <span>{{ row.orderSn }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="productName" label="商品名称" min-width="150" show-overflow-tooltip>
                  <template #default="{ row }">
                    <el-link type="primary" :underline="false" @click="goProduct(row.productId)" class="product-link">
                      {{ row.productName || '商品 #' + row.productId }}
                    </el-link>
                  </template>
                </el-table-column>
                <el-table-column label="成交价" width="120" align="right">
                  <template #default="{ row }">
                    <span class="price-cell">¥{{ formatMoney(row.payAmount) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="保证金" width="120" align="right">
                  <template #default="{ row }">
                    <span class="deposit-cell">¥{{ formatMoney(row.depositAmount) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="110" align="center">
                  <template #default="{ row }">
                    <el-tag
                      size="small"
                      :type="getStatusTagType(row.status)"
                      effect="light"
                      round
                      class="status-tag"
                    >
                      <el-icon v-if="getStatusIcon(row.status)" class="status-icon">
                        <component :is="getStatusIcon(row.status)" />
                      </el-icon>
                      {{ getStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="收货信息" min-width="220" show-overflow-tooltip>
                  <template #default="{ row }">
                    <div v-if="row.receiverAddress" class="address-cell">
                      <el-icon :size="13"><Location /></el-icon>
                      <div class="address-text">
                        <span class="address-name">{{ row.receiverName }}</span>
                        <span class="address-phone">{{ row.receiverPhone }}</span>
                        <span class="address-detail">{{ row.receiverAddress }}</span>
                      </div>
                    </div>
                    <div v-else class="address-empty">
                      <el-icon :size="13"><Warning /></el-icon>
                      <span>待填写</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="物流信息" min-width="200" show-overflow-tooltip>
                  <template #default="{ row }">
                    <div v-if="row.carrier" class="logistics-cell">
                      <div class="logistics-line">
                        <el-icon :size="13"><Van /></el-icon>
                        <span>{{ row.carrier }}</span>
                      </div>
                      <div class="logistics-line">
                        <el-icon :size="13"><Postcard /></el-icon>
                        <span class="tracking-no">{{ row.trackingNo }}</span>
                      </div>
                    </div>
                    <span v-else class="text-muted">-</span>
                  </template>
                </el-table-column>
                <el-table-column label="支付时间" width="170" align="center">
                  <template #default="{ row }">
                    <span v-if="row.payTime" class="time-cell">{{ formatTime(row.payTime) }}</span>
                    <span v-else class="text-muted">-</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="240" fixed="right" align="center">
                  <template #default="{ row }">
                    <div class="action-buttons">
                      <el-button
                        v-if="row.status === 0"
                        type="primary"
                        size="small"
                        :loading="payingId === row.id"
                        @click="handlePay(row.id)"
                        round
                      >
                        <el-icon><Wallet /></el-icon>
                        支付
                      </el-button>
                      <el-button
                        v-if="row.status === 1"
                        size="small"
                        type="warning"
                        @click="openAddressDialog(row)"
                        round
                      >
                        <el-icon><Edit /></el-icon>
                        {{ row.receiverAddress ? '修改地址' : '填写地址' }}
                      </el-button>
                      <el-button
                        v-if="row.status === 2"
                        size="small"
                        type="success"
                        :loading="confirmingId === row.id"
                        @click="handleConfirmReceipt(row.id)"
                        round
                      >
                        <el-icon><CircleCheck /></el-icon>
                        确认收货
                      </el-button>
                      <el-button
                        size="small"
                        plain
                        @click="openDetailDialog(row)"
                        round
                      >
                        详情
                      </el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-card>
        </template>
      </el-skeleton>
    </div>

    <el-dialog v-model="addressDialog" width="560px" :close-on-click-modal="false" class="address-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon :size="20" color="#e6a23c"><Aim /></el-icon>
          <span>选择收货地址</span>
        </div>
      </template>

      <el-empty v-if="addresses.length === 0 && !showAddressForm" description="暂无收货地址，请先新增" :image-size="80" />

      <div v-if="addresses.length > 0" class="address-list">
        <div
          v-for="addr in addresses"
          :key="addr.id"
          class="address-item"
          :class="{ selected: selectedAddressId === addr.id }"
          @click="selectedAddressId = addr.id"
        >
          <div class="address-radio">
            <el-icon :size="20" v-if="selectedAddressId === addr.id" color="#667eea"><CircleCheckFilled /></el-icon>
            <el-icon :size="20" v-else color="#c0c4cc"><CircleCheck /></el-icon>
          </div>
          <div class="address-body">
            <div class="address-line1">
              <span class="address-name">{{ addr.receiverName }}</span>
              <span class="address-phone">{{ addr.receiverPhone }}</span>
              <el-tag v-if="addr.isDefault === 1" size="small" type="warning" effect="plain">默认</el-tag>
            </div>
            <div class="address-line2">{{ addr.receiverAddress }}</div>
          </div>
        </div>
      </div>

      <el-collapse-transition>
        <div v-if="showAddressForm" class="address-form-wrap">
          <el-form label-position="top" class="address-form">
            <el-form-item label="收货人">
              <el-input
                v-model="newAddress.receiverName"
                placeholder="请输入收货人姓名"
                size="large"
                :prefix-icon="User"
              />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input
                v-model="newAddress.receiverPhone"
                placeholder="请输入手机号"
                size="large"
                :prefix-icon="Phone"
              />
            </el-form-item>
            <el-form-item label="所在地区">
              <el-cascader
                v-model="newRegion"
                :options="regionData"
                placeholder="请选择省 / 市 / 区"
                size="large"
                style="width: 100%"
                clearable
              />
            </el-form-item>
            <el-form-item label="详细地址">
              <el-input
                v-model="newDetailAddress"
                type="textarea"
                :rows="2"
                placeholder="街道 / 小区 / 楼栋 / 门牌号"
              />
            </el-form-item>
          </el-form>
          <div class="address-form-actions">
            <el-button @click="showAddressForm = false" round>取消</el-button>
            <el-button type="primary" :loading="savingNewAddress" @click="doAddAddress" round>
              保存到地址本
            </el-button>
          </div>
        </div>
      </el-collapse-transition>

      <el-button
        v-if="!showAddressForm"
        type="primary"
        plain
        @click="openNewAddressForm"
        class="add-address-btn"
        style="margin-top: 12px; width: 100%"
      >
        <el-icon><Plus /></el-icon>
        新增收货地址
      </el-button>

      <template #footer>
        <el-button @click="addressDialog = false" round>取消</el-button>
        <el-button type="primary" :loading="savingAddress" :disabled="!selectedAddressId" @click="confirmSelectAddress" round>
          <el-icon><CircleCheck /></el-icon>
          确认选择
        </el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="detailDialogVisible" width="560px" :close-on-click-modal="false" class="detail-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon :size="20" color="#667eea"><Document /></el-icon>
          <span>订单详情</span>
          <el-tag size="small" round :type="detailOrder ? getStatusTagType(detailOrder.status) : 'info'" effect="light">
            {{ detailOrder ? getStatusText(detailOrder.status) : '' }}
          </el-tag>
        </div>
      </template>
      <div v-if="detailOrder" class="detail-content">
        <div class="detail-section">
          <div class="detail-label">订单号</div>
          <div class="detail-value sn-value">
            <el-icon :size="14" color="#667eea"><Ticket /></el-icon>
            {{ detailOrder.orderSn }}
          </div>
        </div>
        <div class="detail-section">
          <div class="detail-label">商品名称</div>
          <div class="detail-value">
            <el-link type="primary" :underline="false" @click="goProduct(detailOrder.productId)">
              {{ detailOrder.productName || '商品 #' + detailOrder.productId }}
            </el-link>
          </div>
        </div>
        <div class="detail-row">
          <div class="detail-section half">
            <div class="detail-label">成交价</div>
            <div class="detail-value price">¥{{ formatMoney(detailOrder.payAmount) }}</div>
          </div>
          <div class="detail-section half">
            <div class="detail-label">保证金</div>
            <div class="detail-value">¥{{ formatMoney(detailOrder.depositAmount) }}</div>
          </div>
        </div>
        <div class="detail-row">
          <div class="detail-section half">
            <div class="detail-label">支付时间</div>
            <div class="detail-value">{{ formatTime(detailOrder.payTime) }}</div>
          </div>
          <div class="detail-section half">
            <div class="detail-label">发货时间</div>
            <div class="detail-value">{{ formatTime(detailOrder.shipTime) }}</div>
          </div>
        </div>
        <el-divider class="detail-divider" />
        <div class="detail-section">
          <div class="detail-label">收货信息</div>
          <div class="detail-value" v-if="detailOrder.receiverAddress">
            <div class="address-block">
              <span class="address-tag-name">{{ detailOrder.receiverName }}</span>
              <span class="address-tag-phone">{{ detailOrder.receiverPhone }}</span>
            </div>
            <div class="address-detail-text">{{ detailOrder.receiverAddress }}</div>
          </div>
          <div class="detail-value text-warning" v-else>
            <el-icon :size="14"><Warning /></el-icon>
            暂未填写收货地址
          </div>
        </div>
        <el-divider class="detail-divider" />
        <div class="detail-section">
          <div class="detail-label">物流信息</div>
          <div class="detail-value" v-if="detailOrder.carrier">
            <div class="logistics-block">
              <div class="logistics-item">
                <span class="logistics-label">快递公司</span>
                <el-tag size="small" effect="plain" type="primary">{{ detailOrder.carrier }}</el-tag>
              </div>
              <div class="logistics-item">
                <span class="logistics-label">快递单号</span>
                <span class="tracking-no">{{ detailOrder.trackingNo }}</span>
              </div>
            </div>
          </div>
          <div class="detail-value text-muted" v-else>-</div>
        </div>
      </div>
      <template #footer>
        <div class="detail-footer">
          <el-button @click="detailDialogVisible = false" round>关闭</el-button>
          <el-button
            v-if="detailOrder"
            type="primary"
            @click="goProduct(detailOrder.productId)"
            round
          >
            <el-icon><Goods /></el-icon>
            查看商品
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document,
  List,
  Refresh,
  Ticket,
  Location,
  Warning,
  Van,
  Postcard,
  Wallet,
  Edit,
  Box,
  Goods,
  CircleCheck,
  Clock,
  Close,
  Aim,
  User,
  Phone,
  CircleCheckFilled,
  Plus
} from '@element-plus/icons-vue'
import { listMyOrders, payOrder, updateOrderAddress, confirmReceipt, type OrderItem } from '@/api/order'
import { listAddresses, addAddress as addAddressApi, type AddressItem } from '@/api/user'
import { regionData, codeToText } from 'element-china-area-data'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orders = ref<OrderItem[]>([])
const payingId = ref<number | null>(null)
const confirmingId = ref<number | null>(null)
const addressDialog = ref(false)
const savingAddress = ref(false)
const savingNewAddress = ref(false)
const showAddressForm = ref(false)
const selectedAddressId = ref<number>()
const addresses = ref<AddressItem[]>([])
const currentOrderId = ref<number | null>(null)
const newAddress = reactive({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: ''
})
const newRegion = ref<string[]>([])
const newDetailAddress = ref('')

const statusStats = computed(() => [
  { key: 'pending', label: '待支付', value: orders.value.filter(o => o.status === 0).length },
  { key: 'paid', label: '已支付', value: orders.value.filter(o => o.status === 1).length },
  { key: 'shipped', label: '已发货', value: orders.value.filter(o => o.status === 2).length },
  { key: 'done', label: '已完成', value: orders.value.filter(o => o.status === 3).length }
])

const tableHeaderStyle = {
  background: '#fafbfc',
  color: '#606266',
  fontWeight: 600,
  fontSize: '13px',
  borderBottom: '2px solid #ebeef5'
}

const tableCellStyle = {
  padding: '14px 12px'
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res: any = await listMyOrders()
    orders.value = res.data || []
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const handlePay = async (id: number) => {
  payingId.value = id
  try {
    await payOrder(id)
    ElMessage.success('支付成功')
    await fetchOrders()
    await userStore.getBalance()
    const paidOrder = orders.value.find(o => o.id === id)
    if (paidOrder) {
      openAddressDialog(paidOrder)
    }
  } catch (e) {
  } finally {
    payingId.value = null
  }
}

const handleConfirmReceipt = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确认收货后订单将标记为已完成，请确保已收到商品。',
      '确认收货',
      { confirmButtonText: '确认收货', cancelButtonText: '取消', type: 'success' }
    )
  } catch {
    return
  }
  confirmingId.value = id
  try {
    await confirmReceipt(id)
    ElMessage.success('确认收货成功')
    await fetchOrders()
  } catch (e) {
  } finally {
    confirmingId.value = null
  }
}

const fetchAddresses = async () => {
  try {
    const res: any = await listAddresses()
    addresses.value = res.data || []
  } catch (e) {
  }
}

const openAddressDialog = (order: OrderItem) => {
  currentOrderId.value = order.id
  selectedAddressId.value = undefined
  showAddressForm.value = false
  fetchAddresses()
  addressDialog.value = true
}

const openNewAddressForm = () => {
  newAddress.receiverName = ''
  newAddress.receiverPhone = ''
  newAddress.receiverAddress = ''
  newRegion.value = []
  newDetailAddress.value = ''
  showAddressForm.value = true
}

const doAddAddress = async () => {
  if (!newAddress.receiverName || !newAddress.receiverPhone) {
    ElMessage.warning('请填写收货人和手机号')
    return
  }
  if (!newRegion.value || newRegion.value.length === 0) {
    ElMessage.warning('请选择所在地区')
    return
  }
  if (!newDetailAddress.value.trim()) {
    ElMessage.warning('请填写详细地址')
    return
  }
  newAddress.receiverAddress = newRegion.value.map(c => codeToText[c] || c).join(' ') + ' ' + newDetailAddress.value.trim()
  savingNewAddress.value = true
  try {
    await addAddressApi({ ...newAddress })
    ElMessage.success('地址已保存到地址本')
    showAddressForm.value = false
    await fetchAddresses()
  } catch (e) {
  } finally {
    savingNewAddress.value = false
  }
}

const confirmSelectAddress = async () => {
  if (!selectedAddressId.value || !currentOrderId.value) return
  const addr = addresses.value.find(a => a.id === selectedAddressId.value)
  if (!addr) {
    ElMessage.warning('请选择收货地址')
    return
  }
  savingAddress.value = true
  try {
    await updateOrderAddress(currentOrderId.value, {
      receiverName: addr.receiverName,
      receiverPhone: addr.receiverPhone,
      receiverAddress: addr.receiverAddress
    })
    ElMessage.success('收货地址已保存')
    addressDialog.value = false
    await fetchOrders()
  } catch (e) {
  } finally {
    savingAddress.value = false
  }
}

const detailDialogVisible = ref(false)
const detailOrder = ref<OrderItem | null>(null)

const openDetailDialog = (order: OrderItem) => {
  detailOrder.value = order
  detailDialogVisible.value = true
}

const goProduct = (productId: number) => {
  router.push(`/product/${productId}`)
}

const formatMoney = (value: any) => {
  const n = Number(value || 0)
  return n.toFixed(2)
}

const formatTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').split('.')[0]
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '待支付'
    case 1: return '已支付'
    case 2: return '已发货'
    case 3: return '已完成'
    case 4: return '已关闭'
    default: return '未知'
  }
}

const getStatusTagType = (status: number) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return ''
    case 2: return 'primary'
    case 3: return 'success'
    case 4: return 'danger'
    default: return 'info'
  }
}

const getStatusIcon = (status: number) => {
  switch (status) {
    case 0: return Clock
    case 1: return Wallet
    case 4: return Close
    default: return null
  }
}

onMounted(fetchOrders)
</script>

<style scoped>
.orders-page {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 24px;
  padding: 28px 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: var(--radius-xl);
  box-shadow: 0 4px 24px rgba(102, 126, 234, 0.25);
}

.hero-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.hero-icon {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  backdrop-filter: blur(4px);
}

.hero-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.hero-title {
  font-size: var(--font-2xl);
  font-weight: 700;
  color: #fff;
  margin: 0;
  letter-spacing: 1px;
}

.hero-subtitle {
  font-size: var(--font-sm);
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.hero-stats {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 20px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(4px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  min-width: 72px;
  transition: var(--transition-fast);
}

.stat-card:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

.stat-value {
  font-size: var(--font-xl);
  font-weight: 700;
  color: #fff;
  line-height: 1;
}

.stat-label {
  font-size: var(--font-xs);
  color: rgba(255, 255, 255, 0.75);
}

.orders-container {
  position: relative;
}

.content-card {
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-lighter);
  overflow: hidden;
}

.content-card :deep(.el-card__header) {
  padding: 18px 24px;
  border-bottom: 1px solid var(--border-lighter);
  background: #fafbfc;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-icon {
  color: var(--primary-color);
}

.header-title {
  font-weight: 600;
  font-size: var(--font-md);
  color: var(--text-primary);
}

.header-left .el-tag {
  font-weight: 500;
}

.content-card :deep(.el-card__body) {
  padding: 0;
}

.table-wrapper {
  overflow-x: auto;
}

.orders-table {
  width: 100%;
}

.orders-table :deep(.order-row) {
  transition: background 0.15s ease;
}

.orders-table :deep(.order-row:hover > td) {
  background: #f5f7ff !important;
}

.order-sn-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sn-icon {
  color: var(--primary-color);
  flex-shrink: 0;
}

.product-link {
  font-weight: 500;
}

.price-cell {
  font-weight: 700;
  color: #e6a23c;
  font-size: var(--font-md);
}

.deposit-cell {
  font-weight: 600;
  color: var(--text-regular);
  font-size: var(--font-base);
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.status-icon {
  font-size: 13px;
}

.address-cell {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  color: var(--text-regular);
}

.address-cell > .el-icon {
  margin-top: 2px;
  flex-shrink: 0;
  color: var(--primary-color);
}

.address-text {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.address-name {
  font-weight: 600;
  color: var(--text-primary);
}

.address-phone {
  color: var(--text-secondary);
}

.address-detail {
  color: var(--text-regular);
}

.address-empty {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--warning-color);
  font-size: var(--font-sm);
}

.logistics-cell {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.logistics-line {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-sm);
  color: var(--text-regular);
}

.logistics-line .el-icon {
  color: var(--primary-color);
  flex-shrink: 0;
}

.tracking-no {
  font-family: 'SF Mono', 'Menlo', monospace;
  font-size: var(--font-xs);
  color: var(--text-secondary);
}

.time-cell {
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.text-muted {
  color: var(--text-placeholder);
  font-size: var(--font-sm);
}

.action-buttons {
  display: flex;
  gap: 6px;
  justify-content: center;
  flex-wrap: wrap;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 72px 24px;
}

.empty-illustration {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f0f3ff 0%, #e8ecf8 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c8e0;
  margin-bottom: 24px;
}

.empty-title {
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px;
}

.empty-desc {
  font-size: var(--font-base);
  color: var(--text-secondary);
  margin: 0 0 24px;
}

.skeleton-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 24px;
  border-bottom: 1px solid var(--border-lighter);
}

.skeleton-row {
  padding: 8px 24px;
}

.address-dialog :deep(.el-dialog__header) {
  padding: 20px 24px 16px;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--font-lg);
  font-weight: 600;
  color: var(--text-primary);
}

.address-form {
  padding: 0 4px;
}

.address-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--text-regular);
  padding-bottom: 6px;
}

.detail-dialog :deep(.el-dialog__header) {
  padding: 20px 24px 16px;
}

.detail-content {
  padding: 0 4px;
}

.detail-section {
  margin-bottom: 16px;
}

.detail-section.half {
  flex: 1;
  min-width: 0;
}

.detail-label {
  font-size: var(--font-xs);
  color: var(--text-secondary);
  margin-bottom: 6px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.detail-value {
  font-size: var(--font-base);
  color: var(--text-primary);
}

.detail-value.sn-value {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: 'SF Mono', 'Menlo', monospace;
  font-size: var(--font-sm);
}

.detail-value.price {
  font-weight: 700;
  color: #e6a23c;
  font-size: var(--font-md);
}

.detail-value.text-warning {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--warning-color);
  font-size: var(--font-sm);
}

.detail-row {
  display: flex;
  gap: 24px;
}

.detail-divider {
  margin: 16px 0;
}

.address-block {
  display: flex;
  gap: 12px;
  margin-bottom: 6px;
}

.address-tag-name {
  font-weight: 600;
  color: var(--text-primary);
}

.address-tag-phone {
  color: var(--text-secondary);
}

.address-detail-text {
  color: var(--text-regular);
  font-size: var(--font-sm);
  line-height: 1.5;
}

.logistics-block {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.logistics-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logistics-label {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  min-width: 64px;
}

.tracking-no {
  font-family: 'SF Mono', 'Menlo', monospace;
  font-size: var(--font-sm);
  color: var(--text-primary);
}

.detail-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 768px) {
  .orders-page {
    padding: 12px;
  }

  .page-hero {
    padding: 20px;
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-stats {
    width: 100%;
    justify-content: space-between;
  }

  .stat-card {
    flex: 1;
    min-width: 0;
    padding: 8px 12px;
  }

  .stat-value {
    font-size: var(--font-lg);
  }

  .action-buttons {
    flex-direction: column;
    align-items: stretch;
  }

  .content-card :deep(.el-card__header) {
    padding: 14px 16px;
  }
}

.address-list {
  max-height: 360px;
  overflow-y: auto;
}

.address-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  border: 2px solid var(--border-lighter);
  border-radius: 12px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.address-item:hover {
  border-color: var(--primary-light);
  background: rgba(102, 126, 234, 0.03);
}

.address-item.selected {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.06);
}

.address-radio {
  flex-shrink: 0;
  padding-top: 2px;
}

.address-body {
  flex: 1;
  min-width: 0;
}

.address-line1 {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.address-name {
  font-size: var(--font-base);
  font-weight: 600;
  color: var(--text-primary);
}

.address-phone {
  font-size: var(--font-sm);
  color: var(--text-secondary);
}

.address-line2 {
  font-size: var(--font-sm);
  color: var(--text-secondary);
  line-height: 1.5;
  word-break: break-all;
}

.address-form-wrap {
  margin-top: 16px;
  padding: 16px;
  border: 1px solid var(--border-lighter);
  border-radius: 12px;
  background: #fafbfc;
}

.address-form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;
}
</style>
