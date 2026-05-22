<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="login-container">
      <el-card class="login-card" :class="{ 'is-loading': loading }">
        <template #header>
          <div class="card-header">
            <img class="brand-logo" src="/logo-wide.jpg" alt="星云拍场" />
            <div class="title-wrapper">
              <span class="subtitle">{{ isRegister ? '创建您的账户' : '欢迎回来' }}</span>
            </div>
          </div>
        </template>

        <el-form
          :model="form"
          ref="formRef"
          :rules="rules"
          label-position="top"
          class="login-form"
        >
          <el-form-item prop="email">
            <template #label>
              <span class="form-label">
                <el-icon><Message /></el-icon>
                邮箱地址
              </span>
            </template>
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱地址"
              size="large"
              :prefix-icon="Message"
            />
          </el-form-item>

          <el-form-item prop="password">
            <template #label>
              <span class="form-label">
                <el-icon><Lock /></el-icon>
                密码
              </span>
            </template>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <transition name="slide-up">
            <div v-if="isRegister" class="register-fields">
              <el-form-item prop="nickname">
                <template #label>
                  <span class="form-label">
                    <el-icon><User /></el-icon>
                    昵称
                  </span>
                </template>
                <el-input
                  v-model="form.nickname"
                  placeholder="请输入昵称"
                  size="large"
                  :prefix-icon="User"
                />
              </el-form-item>

              <el-form-item prop="code">
                <template #label>
                  <span class="form-label">
                    <el-icon><CircleCheck /></el-icon>
                    验证码
                  </span>
                </template>
                <div class="code-input-wrapper">
                  <el-input
                    v-model="form.code"
                    placeholder="请输入验证码"
                    size="large"
                    :prefix-icon="Key"
                  />
                  <el-button
                    class="code-button"
                    :disabled="countdown > 0"
                    @click="handleGetCode"
                    size="large"
                  >
                    <template v-if="countdown > 0">
                      <span class="countdown-text">{{ countdown }}s</span>
                    </template>
                    <template v-else>
                      <el-icon><Timer /></el-icon>
                      获取验证码
                    </template>
                  </el-button>
                </div>
              </el-form-item>
            </div>
          </transition>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              @click="handleSubmit"
              class="submit-button"
              size="large"
            >
              <template v-if="!loading">
                <span>{{ isRegister ? '立即注册' : '登 录' }}</span>
                <el-icon class="submit-icon"><ArrowRight /></el-icon>
              </template>
              <template v-else>
                <span>请稍候...</span>
              </template>
            </el-button>
          </el-form-item>

          <div class="toggle-mode">
            <span class="toggle-text">{{ isRegister ? '已有账号？' : '没有账号？' }}</span>
            <el-link type="primary" @click="toggleMode" class="toggle-link">
              {{ isRegister ? '立即登录' : '立即注册' }}
            </el-link>
          </div>

          <div v-if="!isRegister" class="forgot-password">
            <el-link type="primary" @click="openResetDialog" :underline="false">忘记密码？</el-link>
          </div>
        </el-form>
      </el-card>

      <div class="features">
        <div class="feature-item">
          <el-icon class="feature-icon"><Monitor /></el-icon>
          <span>安全可靠</span>
        </div>
        <div class="feature-item">
          <el-icon class="feature-icon"><Lightning /></el-icon>
          <span>快速便捷</span>
        </div>
        <div class="feature-item">
          <el-icon class="feature-icon"><Star /></el-icon>
          <span>优质商品</span>
        </div>
      </div>

      <div class="powered-by">
        <a href="https://litx.cn" target="_blank" rel="noopener">Powered By Litx</a>
      </div>
    </div>

    <el-dialog v-model="resetDialogVisible" title="重置密码" width="460px" :close-on-click-modal="false">
      <el-form :model="resetForm" ref="resetFormRef" :rules="resetRules" label-position="top">
        <el-form-item prop="email" label="邮箱地址">
          <el-input v-model="resetForm.email" placeholder="请输入注册邮箱" size="large" />
        </el-form-item>
        <el-form-item prop="code" label="验证码">
          <div class="code-input-wrapper">
            <el-input v-model="resetForm.code" placeholder="请输入验证码" size="large" />
            <el-button
              class="code-button"
              :disabled="resetCountdown > 0"
              @click="handleResetGetCode"
              size="large"
            >
              <template v-if="resetCountdown > 0">
                <span class="countdown-text">{{ resetCountdown }}s</span>
              </template>
              <template v-else>
                获取验证码
              </template>
            </el-button>
          </div>
        </el-form-item>
        <el-form-item prop="newPassword" label="新密码">
          <el-input v-model="resetForm.newPassword" type="password" placeholder="请输入新密码（不少于6位）" size="large" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="resetting" @click="handleResetSubmit">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import {
  Message,
  Lock,
  User,
  CircleCheck,
  Key,
  Timer,
  ArrowRight,
  Monitor,
  Lightning,
  Star
} from '@element-plus/icons-vue'
import { getCode, register, resetPassword } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isRegister = ref(false)
const loading = ref(false)
const countdown = ref(0)
const formRef = ref<FormInstance>()

const form = reactive({
  email: '',
  password: '',
  nickname: '',
  code: ''
})

const rules: FormRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码不能少于6位', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

const toggleMode = () => {
  isRegister.value = !isRegister.value
  formRef.value?.resetFields()
}

const handleGetCode = async () => {
  if (!form.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }

  try {
    await getCode(form.email)
    ElMessage.success('验证码已发送至邮箱，请查收')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    // 错误已在拦截器处理
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }

  loading.value = true

  try {
    if (isRegister.value) {
      await register(form)
      ElMessage.success('注册成功！请登录')
      isRegister.value = false
    } else {
      await userStore.login({
        email: form.email,
        password: form.password
      })
      ElMessage.success('登录成功')
      const redirect = route.query.redirect as string
      if (redirect && redirect !== '/login') {
        router.push(redirect)
      } else if (userStore.userInfo?.role === 1) {
        router.push('/admin/products')
      } else {
        router.push('/')
      }
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetDialogVisible = ref(false)
const resetting = ref(false)
const resetCountdown = ref(0)
const resetFormRef = ref<FormInstance>()
const resetForm = reactive({
  email: '',
  code: '',
  newPassword: ''
})

const resetRules: FormRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码不能少于6位', trigger: 'blur' }
  ]
}

const openResetDialog = () => {
  resetForm.email = ''
  resetForm.code = ''
  resetForm.newPassword = ''
  resetCountdown.value = 0
  resetFormRef.value?.resetFields()
  resetDialogVisible.value = true
}

const handleResetGetCode = async () => {
  if (!resetForm.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }

  try {
    await getCode(resetForm.email)
    ElMessage.success('验证码已发送至邮箱，请查收')
    resetCountdown.value = 60
    const timer = setInterval(() => {
      resetCountdown.value--
      if (resetCountdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    // 错误已在拦截器处理
  }
}

const handleResetSubmit = async () => {
  if (!resetFormRef.value) return

  try {
    await resetFormRef.value.validate()
  } catch (error) {
    return
  }

  resetting.value = true
  try {
    await resetPassword(resetForm.email, resetForm.code, resetForm.newPassword)
    ElMessage.success('密码重置成功，请使用新密码登录')
    resetDialogVisible.value = false
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    resetting.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.bg-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
  animation-delay: 2s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  left: 20%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
  }
}

.login-container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 480px;
  padding: 20px;
}

.login-card {
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.95);
  overflow: hidden;
  transition: var(--transition-normal);
}

.login-card.is-loading {
  pointer-events: none;
  opacity: 0.8;
}

.card-header {
  text-align: center;
  padding: 20px 20px 15px;
}

.brand-logo {
  width: 100%;
  max-width: 320px;
  height: auto;
  margin-bottom: 8px;
  transition: var(--transition-normal);
}

.title-wrapper {
  margin-top: 8px;
}

.subtitle {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-regular);
  letter-spacing: 1px;
}

.login-form {
  padding: 0 30px 20px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: var(--text-primary);
  font-size: 14px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 15px;
}

.login-form :deep(.el-input__wrapper) {
  padding: 4px 15px;
  border-radius: 10px;
}

.login-form :deep(.el-input__inner) {
  height: 44px;
}

.login-form :deep(.el-form-item__label) {
  padding-bottom: 8px;
}

.code-input-wrapper {
  display: flex;
  gap: 12px;
}

.code-input-wrapper .el-input {
  flex: 1;
}

.code-button {
  min-width: 140px;
  height: 44px;
  border-radius: 10px;
  font-weight: 500;
  transition: var(--transition-fast);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
}

.code-button:not(:disabled):hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.code-button:disabled {
  background: #c0c4cc;
  opacity: 0.8;
}

.countdown-text {
  font-size: 14px;
  font-weight: 600;
}

.submit-button {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  margin-top: 10px;
  transition: var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.submit-button:not(:disabled):hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.submit-icon {
  transition: var(--transition-fast);
}

.submit-button:hover .submit-icon {
  transform: translateX(4px);
}

.toggle-mode {
  text-align: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--border-lighter);
}

.toggle-text {
  color: var(--text-secondary);
  font-size: 14px;
}

.toggle-link {
  font-weight: 600;
  margin-left: 4px;
}

.toggle-link:hover {
  text-decoration: underline;
}

.forgot-password {
  text-align: center;
  margin-top: 6px;
}

.forgot-password .el-link {
  font-size: 13px;
}

/* 过渡动画 */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.4s ease;
  overflow: hidden;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-20px);
  max-height: 0;
}

.slide-up-enter-to,
.slide-up-leave-from {
  opacity: 1;
  transform: translateY(0);
  max-height: 300px;
}

/* 底部特性 */
.features {
  display: flex;
  justify-content: center;
  gap: 32px;
  margin-top: 30px;
  color: white;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  opacity: 0.9;
  transition: var(--transition-fast);
}

.feature-item:hover {
  opacity: 1;
  transform: translateY(-2px);
}

.feature-icon {
  font-size: 18px;
}

.powered-by {
  text-align: center;
  margin-top: 20px;
}

.powered-by a {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  text-decoration: none;
  letter-spacing: 1px;
  transition: color 0.3s ease;
}

.powered-by a:hover {
  color: rgba(255, 255, 255, 0.95);
}

/* 响应式 */
@media (max-width: 480px) {
  .login-container {
    padding: 10px;
  }

  .login-card {
    border-radius: 16px;
  }

  .card-header {
    padding: 20px 15px 15px;
  }

  .brand-logo {
    max-width: 280px;
  }

  .login-form {
    padding: 0 20px 20px;
  }

  .code-button {
    min-width: 120px;
  }

  .features {
    gap: 20px;
    flex-wrap: wrap;
  }

  .feature-item span {
    display: none;
  }
}
</style>
