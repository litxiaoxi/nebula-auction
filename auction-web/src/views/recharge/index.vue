<template>
  <div class="recharge-page">
    <!-- 余额头部 -->
    <div class="balance-hero">
      <div class="balance-hero-bg">
        <div class="bg-circle c1"></div>
        <div class="bg-circle c2"></div>
        <div class="bg-circle c3"></div>
      </div>
      <div class="balance-hero-content">
        <div class="balance-info-row">
          <div class="balance-left">
            <div class="balance-label-row">
              <el-icon :size="16"><Coin /></el-icon>
              <span>我的余额</span>
            </div>
            <div class="balance-number">
              <span class="balance-currency">¥</span>
              <span class="balance-amount">{{ balanceText }}</span>
            </div>
          </div>
          <div class="balance-actions">
            <el-button type="warning" round @click="openWithdrawDialog">
              <el-icon><Money /></el-icon>
              提现
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 充值 + 流水 -->
    <el-row :gutter="20" class="recharge-row">
      <el-col :xs="24" :md="12">
        <div class="section-card section-card-fill">
          <div class="section-header">
            <div class="section-icon">
              <el-icon :size="14"><Wallet /></el-icon>
            </div>
            <span class="section-title">充值中心</span>
          </div>

          <div class="quick-amounts">
            <button
              v-for="amt in quickAmounts"
              :key="amt"
              class="quick-btn"
              :class="{ active: rechargeAmount === amt }"
              @click="rechargeAmount = amt"
            >
              ¥{{ amt }}
            </button>
          </div>

          <el-form label-width="80px" class="section-form">
            <el-form-item label="充值金额">
              <el-input-number
                v-model="rechargeAmount"
                :min="1"
                :max="999999"
                :step="10"
                :precision="2"
                style="width: 100%"
                class="amount-input"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="recharging" @click="doRecharge" class="recharge-btn" size="large">
                <el-icon><Coin /></el-icon>
                立即充值
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <el-col :xs="24" :md="12">
        <div class="section-card section-card-fill">
          <div class="section-header">
            <div class="section-icon icon-flow">
              <el-icon :size="14"><List /></el-icon>
            </div>
            <span class="section-title">充值记录</span>
          </div>

          <el-empty v-if="recentFlows.length === 0 && !flowLoading" description="暂无充值记录" :image-size="80" />

          <div v-else class="flow-list">
            <div
              v-for="item in recentFlows"
              :key="item.id"
              class="flow-item"
              :class="{ 'flow-in': Number(item.changeAmount) >= 0, 'flow-out': Number(item.changeAmount) < 0 }"
            >
              <div class="flow-left">
                <div class="flow-icon-wrap">
                  <el-icon :size="14">
                    <Top v-if="Number(item.changeAmount) >= 0" />
                    <Bottom v-else />
                  </el-icon>
                </div>
                <div class="flow-info">
                  <div class="flow-remark">{{ item.remark || sceneText(item.scene) }}</div>
                  <div class="flow-time">{{ formatDateTime(item.createTime) }}</div>
                </div>
              </div>
              <div class="flow-right">
                <span class="flow-amount" :class="Number(item.changeAmount) >= 0 ? 'amount-in' : 'amount-out'">
                  {{ Number(item.changeAmount) >= 0 ? '+' : '' }}{{ money(item.changeAmount) }}
                </span>
                <span class="flow-after">余额 ¥{{ money(item.balanceAfter) }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 全部流水 -->
    <div class="section-card flow-table-card">
      <div class="section-header">
        <div class="section-icon icon-all">
          <el-icon :size="14"><Tickets /></el-icon>
        </div>
        <span class="section-title">全部流水</span>
        <el-button text class="refresh-btn" @click="fetchFlows()">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>

      <el-empty v-if="flows.length === 0 && !flowLoading" description="暂无流水" :image-size="80" />
      <template v-else>
        <el-table :data="flows" stripe v-loading="flowLoading" class="flow-table" :header-cell-style="{ background: '#fafafa', fontWeight: 600 }">
          <el-table-column label="时间" min-width="170">
            <template #default="{ row }">
              <span class="cell-time">{{ formatDateTime(row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="110">
            <template #default="{ row }">
              <el-tag size="small" :type="sceneTagType(row.scene)" effect="light">
                {{ sceneText(row.scene) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="变动金额" width="130" align="right">
            <template #default="{ row }">
              <span :class="Number(row.changeAmount) >= 0 ? 'inc' : 'dec'">{{ money(row.changeAmount) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="变动前" width="120" align="right">
            <template #default="{ row }">
              {{ money(row.balanceBefore) }}
            </template>
          </el-table-column>
          <el-table-column label="变动后" width="120" align="right">
            <template #default="{ row }">
              {{ money(row.balanceAfter) }}
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        </el-table>
        <div class="pagination-wrap" v-if="flowTotal > 0">
          <el-pagination
            v-model:current-page="flowPage"
            v-model:page-size="flowPageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="flowTotal"
            layout="total, sizes, prev, pager, next"
            small
            @current-change="fetchFlows()"
            @size-change="fetchFlows()"
          />
        </div>
      </template>
    </div>
  </div>

  <el-dialog
    v-model="withdrawDialog"
    title="提现"
    width="480px"
    :close-on-click-modal="false"
    class="withdraw-dialog"
  >
    <el-alert
      type="warning"
      :closable="false"
      show-icon
      title="提现将从您的账户余额中扣除相应金额。"
    />

    <el-form label-position="top" style="margin-top: 20px">
      <el-form-item label="当前余额">
        <div class="withdraw-balance">
          ¥{{ balanceText }}
        </div>
      </el-form-item>

      <el-form-item label="提现金额">
        <el-input-number
          v-model="withdrawAmount"
          :min="1"
          :max="999999"
          :step="10"
          :precision="2"
          style="width: 100%"
          size="large"
          class="amount-input"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="withdrawDialog = false" round>取消</el-button>
      <el-button type="warning" :loading="withdrawing" @click="doWithdraw" round>
        <el-icon><Money /></el-icon>
        确认提现
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listBalanceFlows, recharge, withdraw, type BalanceFlowItem } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const recharging = ref(false)
const rechargeAmount = ref<number>(100)
const flowLoading = ref(false)
const flows = ref<BalanceFlowItem[]>([])
const recentFlows = ref<BalanceFlowItem[]>([])
const flowPage = ref(1)
const flowPageSize = ref(5)
const flowTotal = ref(0)

const quickAmounts = [10, 50, 100, 500, 1000, 5000]

const withdrawDialog = ref(false)
const withdrawing = ref(false)
const withdrawAmount = ref<number>(100)

const balanceText = computed(() => {
  if (userStore.balance === null || userStore.balance === undefined) return '--'
  return Number(userStore.balance).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
})

const formatDateTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').split('.')[0]
}

const money = (v: any) => {
  const n = Number(v)
  if (!Number.isFinite(n)) return '-'
  return n.toFixed(2)
}

const sceneText = (scene: number) => {
  if (scene === 0) return '充值'
  if (scene === 1) return '支出'
  if (scene === 2) return '收入'
  if (scene === 3) return '提现'
  return '其他'
}

const sceneTagType = (scene: number) => {
  if (scene === 0) return 'success'
  if (scene === 1) return 'danger'
  if (scene === 2) return 'primary'
  if (scene === 3) return 'warning'
  return 'info'
}

const doRecharge = async () => {
  const amount = Number(rechargeAmount.value || 0)
  if (!Number.isFinite(amount) || amount <= 0) {
    ElMessage.warning('请输入正确的充值金额')
    return
  }
  recharging.value = true
  try {
    await recharge(amount)
    await userStore.getBalance()
    await Promise.all([fetchRecentFlows(), fetchFlows()])
    ElMessage.success(`充值 ¥${amount.toFixed(2)} 成功`)
  } catch (e) {
  } finally {
    recharging.value = false
  }
}

const openWithdrawDialog = () => {
  if (userStore.balance === null || userStore.balance === undefined) {
    ElMessage.warning('余额信息加载中，请稍后再试')
    return
  }
  if (Number(userStore.balance) <= 0) {
    ElMessage.warning('当前余额不足，无法提现')
    return
  }
  withdrawDialog.value = true
}

const doWithdraw = async () => {
  const amount = Number(withdrawAmount.value || 0)
  if (!Number.isFinite(amount) || amount <= 0) {
    ElMessage.warning('请输入正确的提现金额')
    return
  }
  if (amount > Number(userStore.balance)) {
    ElMessage.warning('提现金额不能超过账户余额')
    return
  }
  withdrawing.value = true
  try {
    await withdraw(amount)
    await userStore.getBalance()
    await Promise.all([fetchRecentFlows(), fetchFlows()])
    ElMessage.success(`提现 ¥${amount.toFixed(2)} 成功`)
    withdrawDialog.value = false
  } catch (e) {
  } finally {
    withdrawing.value = false
  }
}

const fetchRecentFlows = async () => {
  try {
    const res: any = await listBalanceFlows(1, 8, 0)
    if (res && res.data) {
      recentFlows.value = res.data.records || []
    }
  } catch (e) {
  }
}

const fetchFlows = async (page?: number, pageSize?: number) => {
  if (page !== undefined) flowPage.value = page
  if (pageSize !== undefined) flowPageSize.value = pageSize
  flowLoading.value = true
  try {
    const res: any = await listBalanceFlows(flowPage.value, flowPageSize.value)
    if (res && res.data) {
      flows.value = res.data.records || []
      flowTotal.value = res.data.total || 0
      flowPage.value = res.data.page || 1
      flowPageSize.value = res.data.pageSize || 10
    }
  } catch (e) {
  } finally {
    flowLoading.value = false
  }
}

onMounted(async () => {
  if (userStore.balance === null) {
    await userStore.getBalance()
  }
  await Promise.all([fetchRecentFlows(), fetchFlows()])
})
</script>

<style scoped>
.recharge-page {
  padding: 24px;
  max-width: 1100px;
  margin: 0 auto;
}

/* ===== 余额头部 ===== */
.balance-hero {
  position: relative;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  border-radius: 20px;
  padding: 28px 36px;
  margin-bottom: 24px;
  overflow: hidden;
  color: #fff;
}

.balance-hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.bg-circle.c1 {
  width: 200px;
  height: 200px;
  top: -80px;
  right: -40px;
}

.bg-circle.c2 {
  width: 120px;
  height: 120px;
  bottom: -40px;
  right: 160px;
}

.bg-circle.c3 {
  width: 60px;
  height: 60px;
  top: 50%;
  right: 100px;
}

.balance-hero-content {
  position: relative;
  z-index: 1;
}

.balance-info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.balance-left {
  flex: 1;
}

.balance-actions {
  flex-shrink: 0;
  margin-left: 24px;
}

.balance-label-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  opacity: 0.9;
  margin-bottom: 12px;
}

.balance-number {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.balance-currency {
  font-size: 28px;
  font-weight: 300;
  opacity: 0.8;
}

.balance-amount {
  font-size: 48px;
  font-weight: 800;
  letter-spacing: -1px;
}

/* ===== 分区卡片 ===== */
.section-card {
  background: #fff;
  border-radius: 14px;
  padding: 16px 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;
}

.section-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.section-icon {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  background: linear-gradient(135deg, #11998e, #38ef7d);
  color: #fff;
}

.section-icon.icon-flow {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.section-icon.icon-all {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.section-title {
  font-size: 14px;
  font-weight: 700;
  color: #303133;
}

.refresh-btn {
  margin-left: auto;
}

.section-form {
  padding: 0 4px;
}

.section-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

/* ===== 快捷金额 ===== */
.quick-amounts {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 10px;
}

.quick-btn {
  padding: 5px 12px;
  border: 1.5px solid #e4e7ed;
  border-radius: 8px;
  background: #fff;
  color: #606266;
  font-size: 11px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.25s;
}

.quick-btn:hover {
  border-color: #11998e;
  color: #11998e;
  background: #f0faf7;
}

.quick-btn.active {
  border-color: #11998e;
  background: linear-gradient(135deg, #11998e, #38ef7d);
  color: #fff;
  box-shadow: 0 2px 8px rgba(17, 153, 142, 0.3);
}

/* ===== 等高铁丝 ===== */
.recharge-row {
  align-items: stretch;
}

.recharge-row > .el-col {
  display: flex;
}

.section-card-fill {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.section-card-fill .flow-list {
  flex: 1;
  overflow-y: auto;
  max-height: 210px;
}

/* ===== 充值按钮 ===== */
.recharge-btn {
  width: 100%;
  height: 36px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  background: linear-gradient(135deg, #11998e, #38ef7d);
  border: none;
}

.recharge-btn:hover {
  background: linear-gradient(135deg, #0d8a80, #2ee06f);
  box-shadow: 0 4px 16px rgba(17, 153, 142, 0.4);
  transform: translateY(-1px);
}

/* ===== 流水列表 ===== */
.flow-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.flow-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  border-radius: 10px;
  transition: background 0.2s;
}

.flow-item:hover {
  background: #fafafa;
}

.flow-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.flow-icon-wrap {
  width: 26px;
  height: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  flex-shrink: 0;
}

.flow-in .flow-icon-wrap {
  background: #e8f8f5;
  color: #11998e;
}

.flow-out .flow-icon-wrap {
  background: #fef0f0;
  color: #f56c6c;
}

.flow-info {
  min-width: 0;
}

.flow-remark {
  font-size: 12px;
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.flow-time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.flow-right {
  text-align: right;
  flex-shrink: 0;
  margin-left: 16px;
}

.flow-amount {
  display: block;
  font-size: 13px;
  font-weight: 600;
}

.amount-in {
  color: #11998e;
}

.amount-out {
  color: #f56c6c;
}

.flow-after {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

/* ===== 全部流水表格 ===== */
.flow-table-card {
  margin-top: 4px;
}

.flow-table {
  border-radius: 8px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.cell-time {
  color: #606266;
  font-size: 13px;
}

.inc {
  color: #67c23a;
  font-weight: 700;
}

.dec {
  color: #f56c6c;
  font-weight: 700;
}

.withdraw-balance {
  font-size: 22px;
  font-weight: 700;
  color: #11998e;
}

@media (max-width: 768px) {
  .recharge-page {
    padding: 12px;
  }

  .balance-hero {
    padding: 22px 20px;
  }

  .balance-amount {
    font-size: 32px;
  }

  .section-card {
    padding: 16px 12px;
  }

  .quick-amounts {
    gap: 6px;
  }

  .quick-btn {
    padding: 5px 10px;
    font-size: 11px;
  }
}
</style>
