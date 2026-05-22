<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <div class="title">订单发货</div>
          <div class="actions">
            <el-select v-model="filters.status" clearable placeholder="订单状态" style="width: 160px" @change="fetchOrders">
              <el-option label="待支付" :value="0" />
              <el-option label="已支付" :value="1" />
              <el-option label="已发货" :value="2" />
              <el-option label="已完成" :value="3" />
              <el-option label="已关闭" :value="4" />
            </el-select>
            <el-switch v-model="filters.onlyEditable" active-text="仅可编辑物流" @change="fetchOrders" />
            <el-button @click="fetchOrders">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table :data="orders" stripe v-loading="loading" class="table">
        <el-table-column prop="orderSn" label="订单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="buyerId" label="买家ID" width="90" />
        <el-table-column label="应付金额" width="120">
          <template #default="{ row }">
            {{ toMoney(row.payAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="收货信息" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="addr-line">{{ row.receiverName || '-' }} {{ row.receiverPhone || '' }}</div>
            <div class="addr-line">{{ row.receiverAddress || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="物流信息" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="addr-line">{{ row.carrier || '-' }}</div>
            <div class="addr-line">{{ row.trackingNo || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="支付时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.payTime) }}
          </template>
        </el-table-column>
        <el-table-column label="发货时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.shipTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              text
              size="small"
              type="primary"
              :disabled="!canEditLogistics(row)"
              @click="openEditLogistics(row)"
            >
              {{ row.status === 1 ? '发货' : '修改物流' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="shipDialogVisible" :title="shipDialogTitle" width="520px">
      <el-form label-width="90px">
        <el-form-item label="订单号">
          <el-input :model-value="shipForm.orderSn" disabled />
        </el-form-item>
        <el-form-item label="快递公司">
          <el-input v-model="shipForm.carrier" placeholder="请输入快递公司" />
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="shipping" @click="submitShip">{{ shipDialogButtonText }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminListAllOrders, adminShipOrder, type OrderItem } from '@/api/order'

const loading = ref(false)
const shipping = ref(false)
const orders = ref<OrderItem[]>([])

const filters = reactive<{ status?: number; onlyEditable: boolean }>({
  onlyEditable: true
})

const formatDateTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').split('.')[0]
}

const toMoney = (v: any) => {
  const n = Number(v)
  if (!Number.isFinite(n)) return '-'
  return n.toFixed(2)
}

const statusText = (status: number) => {
  if (status === 0) return '待支付'
  if (status === 1) return '已支付'
  if (status === 2) return '已发货'
  if (status === 3) return '已完成'
  if (status === 4) return '已关闭'
  return '未知'
}

const statusTagType = (status: number) => {
  if (status === 0) return 'info'
  if (status === 1) return 'warning'
  if (status === 2) return 'primary'
  if (status === 3) return 'success'
  if (status === 4) return 'danger'
  return 'info'
}

const canEditLogistics = (row: OrderItem) => {
  if (!row.receiverAddress) return false
  return row.status === 1 || row.status === 2
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res: any = await adminListAllOrders()
    const list: OrderItem[] = res.data || []
    const filtered = list.filter((o) => {
      if (filters.status !== undefined && o.status !== filters.status) return false
      if (filters.onlyEditable && !canEditLogistics(o)) return false
      return true
    })
    orders.value = filtered
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const shipDialogVisible = ref(false)
const shipDialogTitle = ref('填写物流信息')
const shipDialogButtonText = ref('确认发货')

const shipForm = reactive<{ id: number | null; orderSn: string; carrier: string; trackingNo: string; isUpdate: boolean }>({
  id: null,
  orderSn: '',
  carrier: '',
  isUpdate: false,
  trackingNo: ''
})

const openEditLogistics = (row: OrderItem) => {
  shipForm.id = row.id
  shipForm.orderSn = row.orderSn
  shipForm.carrier = row.carrier || ''
  shipForm.trackingNo = row.trackingNo || ''
  shipForm.isUpdate = row.status === 2
  shipDialogTitle.value = row.status === 2 ? '修改物流信息' : '填写物流信息'
  shipDialogButtonText.value = row.status === 2 ? '确认修改' : '确认发货'
  shipDialogVisible.value = true
}

const submitShip = async () => {
  if (!shipForm.id) return
  if (!shipForm.carrier || !shipForm.carrier.trim()) return ElMessage.warning('请输入快递公司')
  if (!shipForm.trackingNo || !shipForm.trackingNo.trim()) return ElMessage.warning('请输入快递单号')
  shipping.value = true
  try {
    await adminShipOrder(shipForm.id, shipForm.carrier.trim(), shipForm.trackingNo.trim())
    ElMessage.success(shipForm.isUpdate ? '修改成功' : '发货成功')
    shipDialogVisible.value = false
    await fetchOrders()
  } catch (e) {
  } finally {
    shipping.value = false
  }
}

onMounted(fetchOrders)
</script>

<style scoped>
.page {
  padding: 16px;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.title {
  font-weight: 700;
}
.actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.table {
  width: 100%;
}
.addr-line {
  line-height: 1.3;
}
</style>
