<template>
  <div class="security-page">
    <div class="page-hero">
      <div class="hero-content">
        <div class="hero-icon">
          <el-icon :size="28"><Lock /></el-icon>
        </div>
        <div class="hero-text">
          <h1 class="hero-title">安全中心</h1>
          <p class="hero-subtitle">管理您的账户密码和绑定邮箱</p>
        </div>
      </div>
    </div>

    <el-row :gutter="20" class="equal-height-row">
      <el-col :xs="24" :md="12">
        <div class="section-card">
          <div class="section-header">
            <div class="section-icon icon-lock">
              <el-icon :size="18"><Lock /></el-icon>
            </div>
            <span class="section-title">修改密码</span>
          </div>
          <el-form label-width="80px" class="section-form">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password autocomplete="off" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password autocomplete="new-password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changingPwd" @click="doChangePassword" class="save-btn">
                <el-icon><Check /></el-icon>
                修改密码
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <el-col :xs="24" :md="12">
        <div class="section-card">
          <div class="section-header">
            <div class="section-icon icon-email">
              <el-icon :size="18"><Message /></el-icon>
            </div>
            <span class="section-title">修改邮箱</span>
          </div>
          <el-form label-width="80px" class="section-form">
            <el-form-item label="当前邮箱">
              <el-input :model-value="userStore.userInfo?.email" disabled class="readonly-input" />
            </el-form-item>
            <el-form-item label="新邮箱">
              <el-input v-model="emailForm.newEmail" placeholder="请输入新邮箱地址" autocomplete="off" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="emailForm.password" type="password" placeholder="请输入密码以确认身份" show-password autocomplete="off" />
            </el-form-item>
            <el-form-item label="验证码">
              <div class="verify-row">
                <el-input v-model="emailForm.code" placeholder="请输入验证码" maxlength="6" />
                <el-button :loading="sendingCode" :disabled="countdown > 0" @click="sendEmailCode" class="code-btn">
                  {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changingEmail" @click="doChangeEmail" class="save-btn">
                <el-icon><Check /></el-icon>
                修改邮箱
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <div class="section-card">
          <div class="section-header">
            <div class="section-icon icon-log">
              <el-icon :size="18"><Monitor /></el-icon>
            </div>
            <span class="section-title">登录记录</span>
          </div>
          <el-table :data="loginRecords" stripe v-loading="loadingRecords" class="login-table" empty-text="暂无登录记录">
            <el-table-column label="登录时间" min-width="170">
              <template #default="{ row }">
                <div class="time-cell">
                  <el-icon><Calendar /></el-icon>
                  {{ formatDateTime(row.loginTime) }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="ipAddress" label="IP地址" width="160" />
            <el-table-column label="设备信息" min-width="260" show-overflow-tooltip>
              <template #default="{ row }">
                <el-tooltip :content="row.deviceInfo" placement="top" :show-after="300">
                  <span class="device-text">{{ parseDeviceInfo(row.deviceInfo) }}</span>
                </el-tooltip>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[5, 10, 20, 50]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              background
              small
              @size-change="onPageSizeChange"
              @current-change="onPageChange"
            />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock, Message, Check, Monitor, Calendar } from '@element-plus/icons-vue'
import { getCode, changePassword, changeEmail } from '@/api/auth'
import { listLoginRecords, type LoginRecordItem } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const pwdForm = reactive({
  oldPassword: '',
  newPassword: ''
})
const changingPwd = ref(false)

const emailForm = reactive({
  newEmail: '',
  password: '',
  code: ''
})
const changingEmail = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
let countdownTimer: number | undefined

const loginRecords = ref<LoginRecordItem[]>([])
const loadingRecords = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formatDateTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').split('.')[0]
}

const parseDeviceInfo = (ua?: string) => {
  if (!ua) return '-'
  if (ua.includes('Edg/')) return 'Edge 浏览器'
  if (ua.includes('Chrome/') && !ua.includes('Edg/')) return 'Chrome 浏览器'
  if (ua.includes('Firefox/')) return 'Firefox 浏览器'
  if (ua.includes('Safari/') && !ua.includes('Chrome/')) return 'Safari 浏览器'
  if (ua.includes('MicroMessenger/')) return '微信内置浏览器'
  return ua.split(' ').slice(0, 4).join(' ')
}

const fetchLoginRecords = async () => {
  loadingRecords.value = true
  try {
    const res: any = await listLoginRecords(currentPage.value, pageSize.value)
    loginRecords.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
  } finally {
    loadingRecords.value = false
  }
}

const onPageChange = (page: number) => {
  currentPage.value = page
  fetchLoginRecords()
}

const onPageSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  fetchLoginRecords()
}

const doChangePassword = async () => {
  if (!pwdForm.oldPassword) {
    ElMessage.warning('请输入原密码')
    return
  }
  if (!pwdForm.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  changingPwd.value = true
  try {
    await changePassword(pwdForm.oldPassword, pwdForm.newPassword)
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } catch (e: any) {
  } finally {
    changingPwd.value = false
  }
}

const sendEmailCode = async () => {
  if (!emailForm.newEmail) {
    ElMessage.warning('请先输入新邮箱地址')
    return
  }
  sendingCode.value = true
  try {
    await getCode(emailForm.newEmail)
    ElMessage.success('验证码已发送')
    countdown.value = 60
    countdownTimer = window.setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
      }
    }, 1000)
  } catch (e: any) {
  } finally {
    sendingCode.value = false
  }
}

const doChangeEmail = async () => {
  if (!emailForm.newEmail) {
    ElMessage.warning('请输入新邮箱地址')
    return
  }
  if (!emailForm.password) {
    ElMessage.warning('请输入密码确认身份')
    return
  }
  if (!emailForm.code) {
    ElMessage.warning('请输入验证码')
    return
  }
  changingEmail.value = true
  try {
    await changeEmail(emailForm.password, emailForm.newEmail, emailForm.code)
    ElMessage.success('邮箱修改成功，请重新登录')
    await userStore.logout()
    window.location.href = '/login'
  } catch (e: any) {
  } finally {
    changingEmail.value = false
  }
}

onBeforeUnmount(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})

onMounted(() => {
  fetchLoginRecords()
})
</script>

<style scoped>
.security-page {
  padding: 24px;
  max-width: 900px;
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
  color: #fff;
}

.hero-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.hero-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(4px);
}

.hero-title {
  font-size: 22px;
  font-weight: 700;
  margin: 0;
  line-height: 1.3;
}

.hero-subtitle {
  margin: 4px 0 0;
  font-size: var(--font-sm);
  opacity: 0.8;
}

/* ===== 分区卡片 ===== */
.section-card {
  background: #fff;
  border-radius: 16px;
  padding: 28px 32px;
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
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.section-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
}

.section-icon.icon-lock {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.section-icon.icon-email {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
}

.section-icon.icon-log {
  background: linear-gradient(135deg, #43e97b, #38f9d7);
}

.section-title {
  font-size: 17px;
  font-weight: 700;
  color: #303133;
}

.section-form {
  padding: 0 4px;
}

.section-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

.readonly-input :deep(.el-input__wrapper) {
  background-color: #f5f7fa;
  box-shadow: none !important;
}

.save-btn {
  min-width: 120px;
  border-radius: 8px;
  font-weight: 500;
}

.verify-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.verify-row .el-input {
  flex: 1;
}

.code-btn {
  flex-shrink: 0;
  min-width: 110px;
  border-radius: 8px;
}

.login-table {
  border-radius: 12px;
  overflow: hidden;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-regular);
}

.device-text {
  color: var(--text-secondary);
  font-size: 13px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.equal-height-row :deep(.el-col) {
  display: flex;
}

.equal-height-row .section-card {
  flex: 1;
}

@media (max-width: 768px) {
  .security-page {
    padding: 12px;
  }

  .page-hero {
    padding: 20px 18px;
  }

  .section-card {
    padding: 20px 16px;
  }

  .section-form :deep(.el-form-item__label) {
    width: 64px !important;
  }
}
</style>
