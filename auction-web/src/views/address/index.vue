<template>
  <div class="address-page">
    <div class="page-hero">
      <div class="hero-content">
        <div class="hero-icon">
          <el-icon :size="28"><Location /></el-icon>
        </div>
        <div class="hero-text">
          <h1 class="hero-title">收货地址</h1>
          <p class="hero-subtitle">管理您的收货地址，方便下单时快速选择</p>
        </div>
      </div>
    </div>

    <div class="address-container">
      <el-card shadow="never" class="content-card">
        <template #header>
          <div class="card-header">
            <div class="header-left">
              <el-icon class="header-icon"><List /></el-icon>
              <span class="header-title">地址本</span>
              <el-tag size="small" round effect="plain" type="info">{{ addresses.length }} 个地址</el-tag>
            </div>
            <el-button type="primary" @click="openAddDialog" round>
              <el-icon><Plus /></el-icon>
              新增地址
            </el-button>
          </div>
        </template>

        <el-empty v-if="addresses.length === 0 && !loading" description="暂无收货地址，请点击右上角新增" :image-size="80" />

        <div v-else v-loading="loading" class="address-list">
          <div
            v-for="addr in addresses"
            :key="addr.id"
            class="address-card"
            :class="{ default: addr.isDefault === 1 }"
          >
            <div class="address-tag" v-if="addr.isDefault === 1">
              <el-tag size="small" type="warning" effect="dark">默认</el-tag>
            </div>
            <div class="address-body">
              <div class="address-line1">
                <span class="address-name">{{ addr.receiverName }}</span>
                <span class="address-phone">{{ addr.receiverPhone }}</span>
              </div>
              <div class="address-line2">{{ addr.receiverAddress }}</div>
            </div>
            <div class="address-actions">
              <el-button text type="primary" @click="openEditDialog(addr)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button
                v-if="addr.isDefault !== 1"
                text
                type="warning"
                :loading="settingDefaultId === addr.id"
                @click="doSetDefault(addr.id!)"
              >
                <el-icon><Star /></el-icon>
                设为默认
              </el-button>
              <el-button text type="danger" @click="doDelete(addr.id!)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <el-dialog
      v-model="formDialog"
      :title="editingId ? '编辑地址' : '新增地址'"
      width="500px"
      :close-on-click-modal="false"
      class="address-form-dialog"
    >
      <el-form label-position="top" class="address-form">
        <el-form-item label="收货人">
          <el-input
            v-model="form.receiverName"
            placeholder="请输入收货人姓名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input
            v-model="form.receiverPhone"
            placeholder="请输入手机号"
            size="large"
            :prefix-icon="Phone"
          />
        </el-form-item>
        <el-form-item label="所在地区">
          <el-cascader
            v-model="selectedRegion"
            :options="regionData"
            placeholder="请选择省 / 市 / 区"
            size="large"
            style="width: 100%"
            clearable
          />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input
            v-model="detailAddress"
            type="textarea"
            :rows="2"
            placeholder="街道 / 小区 / 楼栋 / 门牌号"
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.isDefault" :true-label="1" :false-label="0">
            设为默认地址
          </el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialog = false" round>取消</el-button>
        <el-button type="primary" :loading="savingForm" @click="doSaveForm" round>
          <el-icon><CircleCheck /></el-icon>
          确认保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { regionData, codeToText } from 'element-china-area-data'
import {
  Location,
  List,
  Plus,
  Edit,
  Star,
  Delete,
  User,
  Phone,
  CircleCheck
} from '@element-plus/icons-vue'
import {
  listAddresses,
  addAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress,
  type AddressItem
} from '@/api/user'

const loading = ref(false)
const addresses = ref<AddressItem[]>([])
const settingDefaultId = ref<number | null>(null)

const formDialog = ref(false)
const savingForm = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  isDefault: 0 as number
})
const selectedRegion = ref<string[]>([])
const detailAddress = ref('')

const parseRegionFromAddress = (address: string): { codes: string[]; detail: string } => {
  let remaining = (address || '').trim()
  const codes: string[] = []
  for (const prov of regionData as any[]) {
    const label = prov.label as string
    if (remaining.startsWith(label)) {
      codes.push(prov.value as string)
      remaining = remaining.slice(label.length).trim()
      if (prov.children) {
        for (const city of prov.children as any[]) {
          const cityLabel = city.label as string
          if (remaining.startsWith(cityLabel)) {
            codes.push(city.value as string)
            remaining = remaining.slice(cityLabel.length).trim()
            if (city.children) {
              for (const dist of city.children as any[]) {
                const distLabel = dist.label as string
                if (remaining.startsWith(distLabel)) {
                  codes.push(dist.value as string)
                  remaining = remaining.slice(distLabel.length).trim()
                  break
                }
              }
            }
            break
          }
        }
      }
      break
    }
  }
  return { codes, detail: remaining }
}

const buildRegionText = (codes: string[]): string => {
  return codes.map(c => codeToText[c] || c).join(' ')
}

const fetchAddresses = async () => {
  loading.value = true
  try {
    const res: any = await listAddresses()
    addresses.value = res.data || []
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  editingId.value = null
  form.receiverName = ''
  form.receiverPhone = ''
  form.receiverAddress = ''
  form.isDefault = 0
  selectedRegion.value = []
  detailAddress.value = ''
  formDialog.value = true
}

const openEditDialog = (addr: AddressItem) => {
  editingId.value = addr.id || null
  form.receiverName = addr.receiverName
  form.receiverPhone = addr.receiverPhone
  form.receiverAddress = addr.receiverAddress
  form.isDefault = addr.isDefault || 0
  const parsed = parseRegionFromAddress(addr.receiverAddress)
  selectedRegion.value = parsed.codes
  detailAddress.value = parsed.detail
  formDialog.value = true
}

const doSaveForm = async () => {
  if (!form.receiverName || !form.receiverPhone) {
    ElMessage.warning('请填写收货人和手机号')
    return
  }
  if (!selectedRegion.value || selectedRegion.value.length === 0) {
    ElMessage.warning('请选择所在地区')
    return
  }
  if (!detailAddress.value.trim()) {
    ElMessage.warning('请填写详细地址')
    return
  }
  const fullRegion = buildRegionText(selectedRegion.value)
  form.receiverAddress = fullRegion + ' ' + detailAddress.value.trim()
  savingForm.value = true
  try {
    if (editingId.value) {
      await updateAddress({ id: editingId.value, ...form })
      ElMessage.success('地址已更新')
    } else {
      await addAddress({ ...form })
      ElMessage.success('地址已添加')
    }
    formDialog.value = false
    await fetchAddresses()
  } catch (e) {
  } finally {
    savingForm.value = false
  }
}

const doSetDefault = async (id: number) => {
  settingDefaultId.value = id
  try {
    await setDefaultAddress(id)
    ElMessage.success('已设为默认地址')
    await fetchAddresses()
  } catch (e) {
  } finally {
    settingDefaultId.value = null
  }
}

const doDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该收货地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteAddress(id)
    ElMessage.success('地址已删除')
    await fetchAddresses()
  } catch (e) {
  }
}

onMounted(fetchAddresses)
</script>

<style scoped>
.address-page {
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

.address-container {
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
  color: #667eea;
  font-size: 18px;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.address-list {
  padding: 4px;
}

.address-card {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px 24px;
  border: 2px solid var(--border-lighter);
  border-radius: 14px;
  margin-bottom: 14px;
  transition: all 0.2s ease;
}

.address-card:hover {
  border-color: var(--primary-light);
}

.address-card.default {
  border-color: #e6a23c;
  background: rgba(230, 162, 60, 0.03);
}

.address-tag {
  position: absolute;
  top: -1px;
  right: -1px;
  border-radius: 0 14px 0 12px;
  overflow: hidden;
}

.address-body {
  flex: 1;
  min-width: 0;
}

.address-line1 {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 8px;
}

.address-name {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}

.address-phone {
  font-size: var(--font-base);
  color: var(--text-secondary);
}

.address-line2 {
  font-size: var(--font-base);
  color: var(--text-secondary);
  line-height: 1.5;
  word-break: break-all;
}

.address-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
  margin-left: 8px;
}

.address-form-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid var(--border-lighter);
  padding: 20px 24px;
}

@media (max-width: 768px) {
  .address-page {
    padding: 12px;
  }

  .page-hero {
    padding: 20px 18px;
  }

  .address-card {
    flex-direction: column;
    padding: 16px;
  }

  .address-actions {
    margin-left: 0;
    width: 100%;
    justify-content: flex-end;
    padding-top: 12px;
    border-top: 1px solid var(--border-lighter);
  }
}
</style>
