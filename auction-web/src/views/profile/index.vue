<template>
  <div class="profile-page">
    <!-- 用户信息头部 -->
    <div class="profile-hero">
      <div class="hero-avatar-wrap">
        <el-avatar :size="80" :src="form.avatar" class="hero-avatar" @click="handleAvatarPreview({ url: form.avatar })">
          <el-icon :size="36"><User /></el-icon>
        </el-avatar>
        <div class="avatar-upload-mask" @click="triggerUpload">
          <el-icon :size="20"><Camera /></el-icon>
        </div>
        <input
          ref="fileInputRef"
          type="file"
          accept="image/*"
          style="display:none"
          @change="onFileSelected"
        />
      </div>
      <div class="hero-info">
        <h2 class="hero-nickname">{{ userStore.userInfo?.nickname || '未设置昵称' }}</h2>
        <p class="hero-email">
          <el-icon><Message /></el-icon>
          {{ userStore.userInfo?.email }}
        </p>
        <el-tag v-if="userStore.userInfo?.role === 1" size="small" effect="dark" type="danger" class="hero-role-tag">管理员</el-tag>
      </div>
      <div class="hero-decoration">
        <div class="deco-circle deco-1"></div>
        <div class="deco-circle deco-2"></div>
        <div class="deco-circle deco-3"></div>
      </div>
    </div>

    <!-- 基本信息：独占整行 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="section-card">
          <div class="section-header">
            <div class="section-icon">
              <el-icon :size="18"><User /></el-icon>
            </div>
            <span class="section-title">基本信息</span>
          </div>
          <el-form label-width="80px" class="section-form">
            <el-form-item label="邮箱">
              <el-input :model-value="userStore.userInfo?.email" disabled class="readonly-input" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="20" show-word-limit />
            </el-form-item>
            <el-form-item label="头像">
              <div class="avatar-edit-row">
                <el-button @click="triggerUpload">
                  <el-icon><Upload /></el-icon>
                  {{ form.avatar ? '更换头像' : '选择图片' }}
                </el-button>
                <el-button v-if="form.avatar" @click="handleAvatarRemove" type="danger" plain>
                  <el-icon><Delete /></el-icon>
                  移除
                </el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile" class="save-btn">
                <el-icon><Check /></el-icon>
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>

    <!-- 裁剪对话框 -->
    <el-dialog v-model="cropDialogVisible" title="裁剪头像" width="580px" align-center :close-on-click-modal="false">
      <div class="crop-container">
        <img ref="cropImageRef" class="crop-image" alt="" />
      </div>
      <template #footer>
        <el-button @click="cancelCrop">取消</el-button>
        <el-button type="primary" :loading="uploadingCrop" @click="confirmCrop">
          确认裁剪
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="avatarPreviewVisible" title="头像预览" width="520px" align-center>
      <div class="preview-wrap">
        <img :src="avatarPreviewUrl" class="preview-img" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import Cropper from 'cropperjs'
import 'cropperjs/dist/cropper.css'
import { updateUserInfo } from '@/api/user'
import { uploadProductImage } from '@/api/product'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const saving = ref(false)
const uploadingCrop = ref(false)

const form = reactive({
  nickname: '',
  avatar: ''
})

const fileInputRef = ref<HTMLInputElement>()
const cropImageRef = ref<HTMLImageElement>()
const avatarPreviewVisible = ref(false)
const avatarPreviewUrl = ref('')
const cropDialogVisible = ref(false)

let cropper: Cropper | null = null

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const onFileSelected = (e: Event) => {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  // 限制文件大小 5MB
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 5MB')
    input.value = ''
    return
  }

  const reader = new FileReader()
  reader.onload = () => {
    cropDialogVisible.value = true
    nextTick(() => {
      if (cropImageRef.value && reader.result) {
        cropImageRef.value.src = reader.result as string
        cropper = new Cropper(cropImageRef.value, {
          aspectRatio: 1,
          viewMode: 1,
          autoCropArea: 1,
          movable: true,
          zoomable: true,
          rotatable: false,
          scalable: false
        })
      }
    })
  }
  reader.readAsDataURL(file)
  input.value = ''
}

const cancelCrop = () => {
  cropDialogVisible.value = false
  if (cropper) {
    cropper.destroy()
    cropper = null
  }
}

const confirmCrop = async () => {
  if (!cropper) return
  uploadingCrop.value = true
  try {
    const blob: Blob = await new Promise((resolve, reject) => {
      const canvas = cropper!.getCroppedCanvas({ width: 200, height: 200 })
      if (!canvas) {
        reject(new Error('裁剪失败'))
        return
      }
      canvas.toBlob((b) => {
        if (b) resolve(b)
        else reject(new Error('转换图片失败'))
      }, 'image/jpeg', 0.9)
    })

    const file = new File([blob], 'avatar.jpg', { type: 'image/jpeg' })
    const res: any = await uploadProductImage(file)
    if (res.data) {
      form.avatar = res.data
      ElMessage.success('头像上传成功')
    }
  } catch (e) {
    ElMessage.error('头像上传失败')
  } finally {
    uploadingCrop.value = false
    cropDialogVisible.value = false
    if (cropper) {
      cropper.destroy()
      cropper = null
    }
  }
}

const handleAvatarPreview = (file: any) => {
  if (!file?.url) return
  avatarPreviewUrl.value = file.url
  avatarPreviewVisible.value = true
}

const handleAvatarRemove = () => {
  form.avatar = ''
}

const syncForm = () => {
  form.nickname = userStore.userInfo?.nickname || ''
  form.avatar = userStore.userInfo?.avatar || ''
}

const saveProfile = async () => {
  saving.value = true
  try {
    await updateUserInfo({
      nickname: form.nickname,
      avatar: form.avatar
    })
    await userStore.getUserInfo()
    syncForm()
    ElMessage.success('保存成功')
  } catch (e) {
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.getUserInfo()
  }
  syncForm()
})
</script>

<style scoped>
.profile-page {
  padding: 24px;
  max-width: 1100px;
  margin: 0 auto;
}

/* ===== 用户头部 ===== */
.profile-hero {
  position: relative;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 36px 40px;
  margin-bottom: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  overflow: hidden;
  color: #fff;
}

.hero-avatar-wrap {
  position: relative;
  flex-shrink: 0;
  cursor: pointer;
}

.hero-avatar {
  border: 3px solid rgba(255, 255, 255, 0.4);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease;
}

.hero-avatar:hover {
  transform: scale(1.05);
}

.avatar-upload-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.35);
  opacity: 0;
  transition: opacity 0.3s;
  color: #fff;
}

.hero-avatar-wrap:hover .avatar-upload-mask {
  opacity: 1;
}

.hidden-upload {
  display: none;
}

.hero-info {
  position: relative;
  z-index: 1;
  flex: 1;
}

.hero-nickname {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 6px;
}

.hero-email {
  font-size: 14px;
  opacity: 0.85;
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.hero-role-tag {
  margin-top: 4px;
}

.hero-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.deco-1 {
  width: 180px;
  height: 180px;
  top: -60px;
  right: -30px;
}

.deco-2 {
  width: 100px;
  height: 100px;
  bottom: -30px;
  right: 120px;
}

.deco-3 {
  width: 60px;
  height: 60px;
  top: 40px;
  right: 200px;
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

.avatar-edit-row {
  display: flex;
  gap: 10px;
}

.save-btn {
  min-width: 120px;
  border-radius: 8px;
  font-weight: 500;
}

/* ===== 验证码 ===== */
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

/* ===== 裁剪 ===== */
.crop-container {
  display: flex;
  justify-content: center;
  min-height: 320px;
}

.crop-image {
  max-width: 100%;
  max-height: 420px;
}

/* ===== 预览 ===== */
.preview-wrap {
  display: flex;
  justify-content: center;
  padding: 16px;
}

.preview-img {
  max-width: 100%;
  max-height: 60vh;
  border-radius: 12px;
}

.equal-height-row :deep(.el-col) {
  display: flex;
}

.equal-height-row .section-card {
  flex: 1;
}

@media (max-width: 768px) {
  .profile-page {
    padding: 12px;
  }

  .profile-hero {
    flex-direction: column;
    text-align: center;
    padding: 28px 20px;
  }

  .hero-email {
    justify-content: center;
  }

  .section-card {
    padding: 20px 16px;
  }

  .section-form :deep(.el-form-item__label) {
    width: 64px !important;
  }
}
</style>
