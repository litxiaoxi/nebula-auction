<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <div class="title">商品管理</div>
          <div class="actions">
            <el-select v-model="filters.categoryId" clearable placeholder="分类" style="width: 160px" @change="handleFilterChange">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-select v-model="filters.status" clearable placeholder="状态" style="width: 160px" @change="handleFilterChange">
              <el-option label="待开始" :value="0" />
              <el-option label="竞拍中" :value="1" />
              <el-option label="已成交" :value="2" />
              <el-option label="已流拍" :value="3" />
            </el-select>
            <el-button @click="fetchProducts">刷新</el-button>
            <el-button type="primary" @click="openCreate">新增商品</el-button>
          </div>
        </div>
      </template>

      <el-table :data="products" stripe v-loading="loading" class="table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" min-width="160" show-overflow-tooltip />
        <el-table-column label="分类" width="120">
          <template #default="{ row }">
            {{ categoryNameMap[row.categoryId] || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="起拍价" width="110">
          <template #default="{ row }">
            {{ toMoney(row.startPrice) }}
          </template>
        </el-table-column>
        <el-table-column label="当前价" width="110">
          <template #default="{ row }">
            {{ toMoney(row.currentPrice) }}
          </template>
        </el-table-column>
        <el-table-column label="保证金" width="110">
          <template #default="{ row }">
            {{ toMoney(row.deposit) }}
          </template>
        </el-table-column>
        <el-table-column label="加价幅度" width="110">
          <template #default="{ row }">
            {{ toMoney(row.bidIncrement) }}
          </template>
        </el-table-column>
        <el-table-column label="延迟(秒)" width="90">
          <template #default="{ row }">
            {{ row.delaySeconds || 120 }}
          </template>
        </el-table-column>
        <el-table-column label="开始时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column label="结束时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button text size="small" @click="openEdit(row)">编辑</el-button>
            <el-button text size="small" type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchProducts"
          @current-change="fetchProducts"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px">
      <el-form label-width="90px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述(可选)" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            list-type="picture-card"
            :file-list="uploadFileList"
            :http-request="handleUpload"
            :on-remove="handleRemoveImage"
            :on-preview="handlePreview"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="起拍价">
          <el-input-number v-model="form.startPrice" :min="0.01" :max="99999999.99" :step="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="保证金">
          <el-input-number v-model="form.deposit" :min="0" :max="99999999.99" :step="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="加价幅度">
          <el-input-number v-model="form.bidIncrement" :min="0.01" :max="99999999.99" :step="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="延迟周期(秒)">
          <el-input-number v-model="form.delaySeconds" :min="0" :max="86400" :step="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" title="预览" width="720px">
      <img :src="previewUrl" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCategories, type CategoryItem } from '@/api/category'
import { adminAddProduct, adminDeleteProduct, adminUpdateProduct, listProducts, uploadProductImage, type ProductItem } from '@/api/product'

const loading = ref(false)
const saving = ref(false)
const products = ref<ProductItem[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const categories = ref<CategoryItem[]>([])
const categoryNameMap = computed<Record<number, string>>(() => {
  const map: Record<number, string> = {}
  for (const c of categories.value) {
    map[c.id] = c.name
  }
  return map
})

const filters = reactive<{ categoryId?: number; status?: number }>({})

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
  if (status === 0) return '待开始'
  if (status === 1) return '竞拍中'
  if (status === 2) return '已成交'
  if (status === 3) return '已流拍'
  return '未知'
}

const statusTagType = (status: number) => {
  if (status === 0) return 'info'
  if (status === 1) return 'success'
  if (status === 2) return 'primary'
  if (status === 3) return 'danger'
  return 'info'
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const res: any = await listProducts({
      ...filters,
      page: currentPage.value,
      pageSize: pageSize.value
    })
    products.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  currentPage.value = 1
  fetchProducts()
}

const fetchCategories = async () => {
  const res: any = await listCategories()
  categories.value = res.data || []
}

const dialogVisible = ref(false)
const dialogTitle = computed(() => (form.id ? '编辑商品' : '新增商品'))
const previewVisible = ref(false)
const previewUrl = ref('')

const form = reactive<any>({
  id: null as number | null,
  name: '',
  categoryId: null as number | null,
  description: '',
  startPrice: 100,
  deposit: 0,
  bidIncrement: 10,
  delaySeconds: 120,
  startTime: null as Date | null,
  endTime: null as Date | null,
  imageUrls: [] as string[]
})

const uploadFileList = computed(() =>
  form.imageUrls.map((url: string, idx: number) => ({
    name: `image-${idx + 1}`,
    url
  }))
)

const parseImageUrls = (images?: string) => {
  if (!images) return []
  return images
    .split(',')
    .map(s => s.trim())
    .filter(Boolean)
}

const toLocalIso = (date: Date) => {
  const pad = (n: number) => String(n).padStart(2, '0')
  const y = date.getFullYear()
  const m = pad(date.getMonth() + 1)
  const d = pad(date.getDate())
  const hh = pad(date.getHours())
  const mm = pad(date.getMinutes())
  const ss = pad(date.getSeconds())
  return `${y}-${m}-${d}T${hh}:${mm}:${ss}`
}

const openCreate = () => {
  form.id = null
  form.name = ''
  form.categoryId = categories.value[0]?.id ?? null
  form.description = ''
  form.startPrice = 100
  form.deposit = 0
  form.bidIncrement = 10
  form.delaySeconds = 120
  form.startTime = null
  form.endTime = null
  form.imageUrls = []
  dialogVisible.value = true
}

const openEdit = (p: ProductItem) => {
  form.id = p.id
  form.name = p.name
  form.categoryId = p.categoryId ?? null
  form.description = p.description ?? ''
  form.startPrice = Number(p.startPrice)
  form.deposit = Number(p.deposit)
  form.bidIncrement = Number(p.bidIncrement || 0)
  form.delaySeconds = Number(p.delaySeconds || 120)
  form.startTime = p.startTime ? new Date(p.startTime) : null
  form.endTime = p.endTime ? new Date(p.endTime) : null
  form.imageUrls = parseImageUrls(p.images)
  dialogVisible.value = true
}

const handlePreview = (file: any) => {
  previewUrl.value = file.url
  previewVisible.value = true
}

const handleRemoveImage = (file: any) => {
  const url = file.url
  form.imageUrls = form.imageUrls.filter((u: string) => u !== url)
}

const handleUpload = async (options: any) => {
  try {
    const file = options.file as File
    const res: any = await uploadProductImage(file)
    if (res.data) {
      form.imageUrls = [...form.imageUrls, res.data]
      options.onSuccess(res)
    } else {
      options.onError(new Error('upload failed'))
    }
  } catch (e) {
    options.onError(e)
  }
}

const save = async () => {
  if (!form.name) return ElMessage.warning('请输入商品名称')
  if (!form.categoryId) return ElMessage.warning('请选择分类')
  if (!form.startTime || !form.endTime) return ElMessage.warning('请选择开始/结束时间')
  if (new Date(form.endTime).getTime() <= new Date(form.startTime).getTime()) {
    return ElMessage.warning('结束时间必须晚于开始时间')
  }
  saving.value = true
  try {
    const payload: any = {
      id: form.id || undefined,
      name: form.name,
      categoryId: form.categoryId,
      description: form.description || undefined,
      images: form.imageUrls.join(','),
      startPrice: form.startPrice,
      deposit: form.deposit,
      bidIncrement: form.bidIncrement,
      delaySeconds: form.delaySeconds,
      startTime: toLocalIso(new Date(form.startTime)),
      endTime: toLocalIso(new Date(form.endTime))
    }
    if (form.id) {
      await adminUpdateProduct(payload)
      ElMessage.success('修改成功')
    } else {
      await adminAddProduct(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await fetchProducts()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

const remove = async (id: number) => {
  const target = products.value.find(p => p.id === id)
  const name = target?.name ? `「${target.name}」` : ''
  try {
    await ElMessageBox.confirm(`确定删除商品${name}吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await adminDeleteProduct(id)
  ElMessage.success('删除成功')
  await fetchProducts()
}

onMounted(async () => {
  await fetchCategories()
  await fetchProducts()
})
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

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
