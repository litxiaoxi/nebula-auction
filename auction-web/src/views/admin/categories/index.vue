<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <div class="title">分类管理</div>
          <div class="actions">
            <el-button @click="fetchCategories">刷新</el-button>
            <el-button type="primary" @click="openCreate">新增分类</el-button>
          </div>
        </div>
      </template>

      <el-table :data="categories" stripe v-loading="loading" class="table">
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="120" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button text size="small" @click="openEdit(row)">编辑</el-button>
            <el-button text size="small" type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px">
      <el-form label-width="90px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminAddCategory, adminDeleteCategory, adminUpdateCategory, listCategories, type CategoryItem } from '@/api/category'

const loading = ref(false)
const saving = ref(false)
const categories = ref<CategoryItem[]>([])

const fetchCategories = async () => {
  loading.value = true
  try {
    const res: any = await listCategories()
    categories.value = res.data || []
  } catch (e) {
  } finally {
    loading.value = false
  }
}

const dialogVisible = ref(false)
const form = reactive<{ id: number | null; name: string; sort: number }>({
  id: null,
  name: '',
  sort: 0
})

const dialogTitle = computed(() => (form.id ? '编辑分类' : '新增分类'))

const openCreate = () => {
  form.id = null
  form.name = ''
  form.sort = 0
  dialogVisible.value = true
}

const openEdit = (row: CategoryItem) => {
  form.id = row.id
  form.name = row.name
  form.sort = Number(row.sort ?? 0)
  dialogVisible.value = true
}

const save = async () => {
  if (!form.name) return ElMessage.warning('请输入分类名称')
  saving.value = true
  try {
    const payload: any = {
      id: form.id || undefined,
      name: form.name,
      sort: form.sort
    }
    if (form.id) {
      await adminUpdateCategory(payload)
      ElMessage.success('修改成功')
    } else {
      await adminAddCategory(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await fetchCategories()
  } catch (e) {
  } finally {
    saving.value = false
  }
}

const remove = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定删除该分类吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await adminDeleteCategory(id)
  ElMessage.success('删除成功')
  await fetchCategories()
}

onMounted(fetchCategories)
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
</style>
