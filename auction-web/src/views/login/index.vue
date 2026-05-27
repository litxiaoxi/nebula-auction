<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
      <div class="circle circle-4"></div>
      <div class="circle circle-5"></div>
      <div class="particle particle-1"></div>
      <div class="particle particle-2"></div>
      <div class="particle particle-3"></div>
      <div class="particle particle-4"></div>
      <div class="particle particle-5"></div>
      <div class="particle particle-6"></div>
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

          <!-- 滑块验证码 -->
          <transition name="slide-up">
            <div class="captcha-section">
              <el-form-item>
                <template #label>
                  <span class="form-label">
                    <el-icon><Finished /></el-icon>
                    安全验证
                  </span>
                </template>
                <div class="captcha-box">
                  <div class="captcha-image-wrapper">
                    <img
                      v-if="captchaData.bgImage"
                      :src="'data:image/png;base64,' + captchaData.bgImage"
                      class="captcha-bg"
                      alt="验证码"
                    />
                    <div
                      class="captcha-puzzle-piece"
                      :class="{ 'is-success': captchaVerified }"
                      :style="{
                        left: sliderValue + 'px',
                        top: captchaData.sliderY + 'px'
                      }"
                    ></div>
                  </div>
                  <div
                    class="captcha-slider-track"
                    @pointerdown="onSliderPointerDown"
                  >
                    <div
                      class="captcha-slider-fill"
                      :style="{ width: sliderValue + 'px' }"
                    ></div>
                    <div
                      class="captcha-slider-thumb"
                      :class="{ 'is-verified': captchaVerified, 'is-dragging': isDragging }"
                      :style="{ left: sliderValue + 'px' }"
                    >
                      <el-icon v-if="!captchaVerified"><DArrowRight /></el-icon>
                      <el-icon v-else><Select /></el-icon>
                    </div>
                    <span v-if="!captchaVerified" class="captcha-slider-text">
                      {{ isDragging ? '' : '向右拖动滑块填充拼图' }}
                    </span>
                  </div>
                  <div class="captcha-actions">
                    <el-button text size="small" @click="refreshCaptcha" :disabled="captchaLoading">
                      <el-icon><Refresh /></el-icon>
                      刷新验证码
                    </el-button>
                  </div>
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

          <div class="form-divider">
            <span class="divider-text">{{ isRegister ? '或者' : '其他方式' }}</span>
          </div>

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
        <el-form-item label="安全验证">
          <div class="captcha-box">
            <div class="captcha-image-wrapper">
              <img
                v-if="resetCaptchaData.bgImage"
                :src="'data:image/png;base64,' + resetCaptchaData.bgImage"
                class="captcha-bg"
                alt="验证码"
              />
              <div
                class="captcha-puzzle-piece"
                :class="{ 'is-success': resetCaptchaVerified }"
                :style="{
                  left: resetSliderValue + 'px',
                  top: resetCaptchaData.sliderY + 'px'
                }"
              ></div>
            </div>
            <div
              class="captcha-slider-track"
              @pointerdown="onResetSliderPointerDown"
            >
              <div
                class="captcha-slider-fill"
                :style="{ width: resetSliderValue + 'px' }"
              ></div>
              <div
                class="captcha-slider-thumb"
                :class="{ 'is-verified': resetCaptchaVerified, 'is-dragging': resetIsDragging }"
                :style="{ left: resetSliderValue + 'px' }"
              >
                <el-icon v-if="!resetCaptchaVerified"><DArrowRight /></el-icon>
                <el-icon v-else><Select /></el-icon>
              </div>
              <span v-if="!resetCaptchaVerified" class="captcha-slider-text">
                {{ resetIsDragging ? '' : '向右拖动滑块填充拼图' }}
              </span>
            </div>
            <div class="captcha-actions">
              <el-button text size="small" @click="refreshResetCaptcha" :disabled="resetCaptchaLoading">
                <el-icon><Refresh /></el-icon>
                刷新验证码
              </el-button>
            </div>
          </div>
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
import { ref, reactive, onMounted } from 'vue'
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
  Star,
  Finished,
  DArrowRight,
  Select,
  Refresh
} from '@element-plus/icons-vue'
import { getCode, register, resetPassword, getCaptcha, verifyCaptcha } from '@/api/auth'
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
  loadCaptcha()
}

// --- 滑块验证码 ---
const captchaData = reactive({
  captchaId: '',
  bgImage: '',
  sliderY: 0
})
const captchaVerified = ref(false)
const captchaLoading = ref(false)
const sliderValue = ref(0)
const isDragging = ref(false)
const captchaIdForSubmit = ref('')

const MAX_SLIDER = 250 // 300 - 50 (track width - thumb width)

let dragStartX = 0
let dragStartLeft = 0

const loadCaptcha = async () => {
  captchaLoading.value = true
  captchaVerified.value = false
  sliderValue.value = 0
  captchaIdForSubmit.value = ''
  try {
    const res: any = await getCaptcha()
    captchaData.captchaId = res.data.captchaId
    captchaData.bgImage = res.data.bgImage
    captchaData.sliderY = res.data.sliderY
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    captchaLoading.value = false
  }
}

const refreshCaptcha = () => {
  loadCaptcha()
}

// --- 重置密码滑块验证码 ---
const resetCaptchaData = reactive({
  captchaId: '',
  bgImage: '',
  sliderY: 0
})
const resetCaptchaVerified = ref(false)
const resetCaptchaLoading = ref(false)
const resetSliderValue = ref(0)
const resetIsDragging = ref(false)
const resetCaptchaIdForSubmit = ref('')

let resetDragStartX = 0
let resetDragStartLeft = 0

const loadResetCaptcha = async () => {
  resetCaptchaLoading.value = true
  resetCaptchaVerified.value = false
  resetSliderValue.value = 0
  resetCaptchaIdForSubmit.value = ''
  try {
    const res: any = await getCaptcha()
    resetCaptchaData.captchaId = res.data.captchaId
    resetCaptchaData.bgImage = res.data.bgImage
    resetCaptchaData.sliderY = res.data.sliderY
  } catch (error) {
    // ignore
  } finally {
    resetCaptchaLoading.value = false
  }
}

const refreshResetCaptcha = () => {
  loadResetCaptcha()
}

const onResetSliderPointerDown = (e: PointerEvent) => {
  if (resetCaptchaVerified.value || resetCaptchaLoading.value) return
  resetIsDragging.value = true
  resetDragStartX = e.clientX
  resetDragStartLeft = resetSliderValue.value
  ;(e.target as HTMLElement).setPointerCapture(e.pointerId)
  document.addEventListener('pointermove', onResetSliderPointerMove)
  document.addEventListener('pointerup', onResetSliderPointerUp)
}

const onResetSliderPointerMove = (e: PointerEvent) => {
  if (!resetIsDragging.value) return
  const delta = e.clientX - resetDragStartX
  resetSliderValue.value = Math.max(0, Math.min(MAX_SLIDER, resetDragStartLeft + delta))
}

const onResetSliderPointerUp = async (e: PointerEvent) => {
  if (!resetIsDragging.value) return
  resetIsDragging.value = false
  document.removeEventListener('pointermove', onResetSliderPointerMove)
  document.removeEventListener('pointerup', onResetSliderPointerUp)
  ;(e.target as HTMLElement).releasePointerCapture(e.pointerId)

  const xPosition = Math.round(resetSliderValue.value)
  if (xPosition < 2) return

  resetCaptchaLoading.value = true
  try {
    const res: any = await verifyCaptcha(resetCaptchaData.captchaId, xPosition)
    if (res.data && res.data.success === true) {
      resetCaptchaVerified.value = true
      resetCaptchaIdForSubmit.value = resetCaptchaData.captchaId
      ElMessage.success('验证通过')
    } else {
      ElMessage.error(res.msg || '验证失败，请重试')
      loadResetCaptcha()
    }
  } catch (error) {
    loadResetCaptcha()
  } finally {
    resetCaptchaLoading.value = false
  }
}

const onSliderPointerDown = (e: PointerEvent) => {
  if (captchaVerified.value || captchaLoading.value) return
  isDragging.value = true
  dragStartX = e.clientX
  dragStartLeft = sliderValue.value
  ;(e.target as HTMLElement).setPointerCapture(e.pointerId)
  document.addEventListener('pointermove', onSliderPointerMove)
  document.addEventListener('pointerup', onSliderPointerUp)
}

const onSliderPointerMove = (e: PointerEvent) => {
  if (!isDragging.value) return
  const delta = e.clientX - dragStartX
  sliderValue.value = Math.max(0, Math.min(MAX_SLIDER, dragStartLeft + delta))
}

const onSliderPointerUp = async (e: PointerEvent) => {
  if (!isDragging.value) return
  isDragging.value = false
  document.removeEventListener('pointermove', onSliderPointerMove)
  document.removeEventListener('pointerup', onSliderPointerUp)
  ;(e.target as HTMLElement).releasePointerCapture(e.pointerId)

  const xPosition = Math.round(sliderValue.value)
  if (xPosition < 2) {
    return
  }

  captchaLoading.value = true
  try {
    const res: any = await verifyCaptcha(captchaData.captchaId, xPosition)
    if (res.data && res.data.success === true) {
      captchaVerified.value = true
      captchaIdForSubmit.value = captchaData.captchaId
      ElMessage.success('验证通过')
    } else {
      ElMessage.error(res.msg || '验证失败，请重试')
      loadCaptcha()
    }
  } catch (error) {
    loadCaptcha()
  } finally {
    captchaLoading.value = false
  }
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
      await register({ ...form, captchaId: captchaIdForSubmit.value })
      ElMessage.success('注册成功！请登录')
      isRegister.value = false
      loadCaptcha()
    } else {
      const loginPayload: any = {
        email: form.email,
        password: form.password
      }
      if (captchaIdForSubmit.value) {
        loginPayload.captchaId = captchaIdForSubmit.value
      }
      await userStore.login(loginPayload)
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
    loadCaptcha()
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
  loadResetCaptcha()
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
    await resetPassword(resetForm.email, resetForm.code, resetForm.newPassword, resetCaptchaIdForSubmit.value)
    ElMessage.success('密码重置成功，请使用新密码登录')
    resetDialogVisible.value = false
  } catch (error) {
    loadResetCaptcha()
  } finally {
    resetting.value = false
  }
}

onMounted(() => {
  loadCaptcha()
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #434190 0%, #5b3d7c 25%, #667eea 50%, #764ba2 75%, #3d2e5c 100%);
  background-size: 400% 400%;
  animation: gradient-shift 20s ease infinite;
  position: relative;
  overflow: hidden;
}

@keyframes gradient-shift {
  0%, 100% { background-position: 0% 50%; }
  25% { background-position: 100% 0%; }
  50% { background-position: 100% 100%; }
  75% { background-position: 0% 100%; }
}

/* ===== 背景装饰 ===== */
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
  background: rgba(255, 255, 255, 0.06);
  backdrop-filter: blur(40px);
  animation: float 8s ease-in-out infinite;
}

.circle-1 {
  width: 400px;
  height: 400px;
  top: -150px;
  right: -120px;
  animation-delay: 0s;
  background: radial-gradient(circle, rgba(255,255,255,0.12) 0%, rgba(255,255,255,0.02) 70%);
}

.circle-2 {
  width: 260px;
  height: 260px;
  bottom: -80px;
  left: -60px;
  animation-delay: 2s;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.02) 70%);
}

.circle-3 {
  width: 180px;
  height: 180px;
  top: 40%;
  left: 15%;
  animation-delay: 4s;
}

.circle-4 {
  width: 120px;
  height: 120px;
  top: 15%;
  left: 60%;
  animation-delay: 1.5s;
  animation-duration: 10s;
}

.circle-5 {
  width: 200px;
  height: 200px;
  bottom: 20%;
  right: 25%;
  animation-delay: 3s;
  animation-duration: 7s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg) scale(1);
  }
  33% {
    transform: translateY(-30px) rotate(120deg) scale(1.05);
  }
  66% {
    transform: translateY(15px) rotate(240deg) scale(0.95);
  }
}

/* 漂浮粒子 */
.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  animation: particle-float 12s linear infinite;
}

.particle-1 { top: 10%; left: 10%; animation-delay: 0s; animation-duration: 10s; }
.particle-2 { top: 25%; left: 85%; animation-delay: 1.5s; animation-duration: 13s; width: 3px; height: 3px; }
.particle-3 { top: 60%; left: 5%; animation-delay: 3s; animation-duration: 11s; width: 5px; height: 5px; }
.particle-4 { top: 75%; left: 75%; animation-delay: 5s; animation-duration: 14s; }
.particle-5 { top: 40%; left: 50%; animation-delay: 7s; animation-duration: 9s; width: 3px; height: 3px; }
.particle-6 { top: 90%; left: 30%; animation-delay: 2s; animation-duration: 15s; width: 5px; height: 5px; }

@keyframes particle-float {
  0% {
    transform: translateY(0) translateX(0);
    opacity: 0;
  }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% {
    transform: translateY(-100vh) translateX(60px);
    opacity: 0;
  }
}

/* ===== 主体容器 ===== */
.login-container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 460px;
  padding: 20px;
}

.login-card {
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.1),
    0 20px 60px rgba(0, 0, 0, 0.25),
    0 0 80px rgba(102, 126, 234, 0.15);
  backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.92);
  overflow: hidden;
  transition: all 0.4s ease;
}

.login-card:hover {
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.12),
    0 20px 70px rgba(0, 0, 0, 0.3),
    0 0 100px rgba(102, 126, 234, 0.2);
}

.login-card.is-loading {
  pointer-events: none;
  opacity: 0.75;
}

.login-card :deep(.el-card__header) {
  border-bottom: none;
  padding: 0;
}

/* ===== 卡片头部 ===== */
.card-header {
  text-align: center;
  padding: 32px 32px 20px;
  position: relative;
}

.card-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  border-radius: 2px;
  background: linear-gradient(90deg, #667eea, #764ba2);
  opacity: 0.5;
}

.brand-logo {
  width: 100%;
  max-width: 280px;
  height: auto;
  margin-bottom: 12px;
  transition: transform 0.3s ease;
}

.brand-logo:hover {
  transform: scale(1.03);
}

.title-wrapper {
  margin-top: 4px;
}

.subtitle {
  font-size: 15px;
  font-weight: 500;
  color: #909399;
  letter-spacing: 2px;
}

/* ===== 表单 ===== */
.login-form {
  padding: 8px 32px 28px;
}

.form-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #303133;
  font-size: 13px;
  letter-spacing: 0.5px;
}

.form-label .el-icon {
  color: #667eea;
  font-size: 15px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.login-form :deep(.el-input__wrapper) {
  padding: 2px 14px;
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e4e7ed inset;
  transition: all 0.25s ease;
  background: #fafbfc;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc inset;
  background: #fff;
}

.login-form :deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: 0 0 0 1px #667eea inset, 0 0 0 3px rgba(102, 126, 234, 0.12);
  background: #fff;
}

.login-form :deep(.el-input.is-error .el-input__wrapper) {
  box-shadow: 0 0 0 1px #f56c6c inset, 0 0 0 3px rgba(245, 108, 108, 0.1);
}

.login-form :deep(.el-input__inner) {
  height: 44px;
  font-size: 14px;
}

.login-form :deep(.el-input__prefix-inner) {
  margin-right: 8px;
}

.login-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
}

.login-form :deep(.el-form-item__error) {
  font-size: 12px;
  padding-top: 4px;
}

/* ===== 验证码 ===== */
.code-input-wrapper {
  display: flex;
  gap: 10px;
}

.code-input-wrapper .el-input {
  flex: 1;
}

.code-button {
  min-width: 130px;
  height: 44px;
  border-radius: 12px;
  font-weight: 600;
  font-size: 13px;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: #fff;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.code-button:not(:disabled):hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.45);
}

.code-button:not(:disabled):active {
  transform: translateY(0);
}

.code-button:disabled {
  background: #e4e7ed;
  color: #c0c4cc;
  box-shadow: none;
}

.countdown-text {
  font-size: 14px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

/* ===== 提交按钮 ===== */
.submit-button {
  width: 100%;
  height: 50px;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: #fff;
  margin-top: 6px;
  transition: all 0.35s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.35);
}

.submit-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.6s;
}

.submit-button:not(:disabled):hover::before {
  left: 100%;
}

.submit-button:not(:disabled):hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.5);
}

.submit-button:not(:disabled):active {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.35);
}

.submit-icon {
  transition: transform 0.3s ease;
  font-size: 18px;
}

.submit-button:not(:disabled):hover .submit-icon {
  transform: translateX(5px);
}

/* ===== 表单分割线 ===== */
.form-divider {
  display: flex;
  align-items: center;
  margin: 12px 0 8px;
}

.form-divider::before,
.form-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, #e4e7ed, transparent);
}

.divider-text {
  padding: 0 16px;
  font-size: 12px;
  color: #c0c4cc;
  letter-spacing: 1px;
}

/* ===== 切换模式 & 忘记密码 ===== */
.toggle-mode {
  text-align: center;
  margin-top: 8px;
  padding-top: 14px;
}

.toggle-text {
  color: #909399;
  font-size: 14px;
}

.toggle-link {
  font-weight: 700;
  margin-left: 4px;
  font-size: 14px;
}

.forgot-password {
  text-align: center;
  margin-top: 2px;
}

.forgot-password .el-link {
  font-size: 13px;
}

/* ===== 过渡动画 ===== */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-16px);
  max-height: 0;
}

.slide-up-enter-to,
.slide-up-leave-from {
  opacity: 1;
  transform: translateY(0);
  max-height: 400px;
}

/* ===== 底部特性 ===== */
.features {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin-top: 32px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
}

.feature-icon {
  font-size: 24px;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(8px);
  transition: all 0.3s ease;
}

.feature-item span {
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.feature-item:hover {
  color: rgba(255, 255, 255, 1);
  transform: translateY(-3px);
}

.feature-item:hover .feature-icon {
  background: rgba(255, 255, 255, 0.22);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

/* ===== 底部版权 ===== */
.powered-by {
  text-align: center;
  margin-top: 24px;
  padding-bottom: 8px;
}

.powered-by a {
  color: rgba(255, 255, 255, 0.45);
  font-size: 12px;
  text-decoration: none;
  letter-spacing: 1.5px;
  transition: color 0.3s ease;
}

.powered-by a:hover {
  color: rgba(255, 255, 255, 0.8);
}

/* ===== 滑块验证码 ===== */
.captcha-section {
  margin-bottom: 4px;
}

.captcha-box {
  width: 100%;
}

.captcha-image-wrapper {
  position: relative;
  width: 300px;
  height: 150px;
  margin: 0 auto;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08), 0 0 0 1px rgba(0, 0, 0, 0.04);
  background: #f0f0f5;
}

.captcha-bg {
  display: block;
  width: 300px;
  height: 150px;
  user-select: none;
  -webkit-user-drag: none;
}

.captcha-puzzle-piece {
  position: absolute;
  width: 50px;
  height: 50px;
  background: rgba(102, 126, 234, 0.2);
  border: 2px dashed #667eea;
  border-radius: 6px;
  z-index: 2;
  pointer-events: none;
  box-shadow: 0 0 10px rgba(102, 126, 234, 0.25);
  transition: border-color 0.3s, background 0.3s, box-shadow 0.3s;
}

.captcha-puzzle-piece.is-success {
  background: rgba(103, 194, 58, 0.15);
  border-color: #67c23a;
  border-style: solid;
  box-shadow: 0 0 12px rgba(103, 194, 58, 0.35);
}

.captcha-slider-track {
  position: relative;
  width: 300px;
  height: 42px;
  margin: 10px auto 0;
  background: #f0f0f5;
  border-radius: 21px;
  box-shadow: inset 0 1px 3px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  user-select: none;
  touch-action: none;
}

.captcha-slider-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 42px;
  background: linear-gradient(90deg, rgba(102, 126, 234, 0.12), rgba(102, 126, 234, 0.25));
  border-radius: 21px 0 0 21px;
  pointer-events: none;
  z-index: 0;
}

.captcha-slider-thumb {
  position: absolute;
  top: 1px;
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #fff 0%, #f8f9ff 100%);
  border: 2px solid #667eea;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #667eea;
  font-size: 15px;
  z-index: 3;
  cursor: grab;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
  transition: transform 0.15s ease, box-shadow 0.15s ease, border-color 0.3s, color 0.3s;
}

.captcha-slider-thumb:active,
.captcha-slider-thumb.is-dragging {
  cursor: grabbing;
  transform: scale(1.1);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.45);
}

.captcha-slider-thumb.is-verified {
  border-color: #67c23a;
  color: #67c23a;
  background: #f0f9eb;
  box-shadow: 0 2px 10px rgba(103, 194, 58, 0.4);
  cursor: default;
}

.captcha-slider-text {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #c0c4cc;
  z-index: 1;
  pointer-events: none;
  letter-spacing: 0.5px;
}

.captcha-actions {
  text-align: center;
  margin-top: 4px;
}

.captcha-actions .el-button {
  font-size: 12px;
  color: #b0b4c0;
  padding: 4px 12px;
  transition: color 0.2s;
}

.captcha-actions .el-button:hover {
  color: #667eea;
}

/* ===== 重置密码对话框 ===== */
.login-page :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.login-page :deep(.el-dialog__header) {
  padding: 24px 28px 16px;
  border-bottom: 1px solid #f0f0f0;
  margin: 0;
}

.login-page :deep(.el-dialog__title) {
  font-size: 17px;
  font-weight: 700;
  color: #303133;
}

.login-page :deep(.el-dialog__body) {
  padding: 20px 28px;
}

.login-page :deep(.el-dialog__footer) {
  padding: 12px 28px 24px;
  border-top: 1px solid #f5f5f5;
}

/* ===== 响应式 ===== */
@media (max-width: 480px) {
  .login-container {
    padding: 10px;
    max-width: 100%;
  }

  .login-card {
    border-radius: 18px;
  }

  .card-header {
    padding: 24px 20px 16px;
  }

  .brand-logo {
    max-width: 240px;
  }

  .login-form {
    padding: 4px 20px 22px;
  }

  .code-button {
    min-width: 110px;
    font-size: 12px;
  }

  .features {
    gap: 24px;
  }

  .feature-item span {
    display: none;
  }

  .feature-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }

  .captcha-image-wrapper,
  .captcha-bg,
  .captcha-slider-track {
    width: 260px;
  }

  .captcha-image-wrapper,
  .captcha-bg {
    height: 130px;
  }
}
</style>
