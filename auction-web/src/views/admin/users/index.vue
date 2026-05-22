<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <div class="title">用户管理</div>
          <div class="actions">
            <el-input
              v-model="filters.keyword"
              placeholder="搜索昵称或邮箱"
              style="width: 240px"
              class="search-input"
              @keyup.enter="fetchUsers"
            >
              <template #append>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="filters.status" clearable placeholder="状态" style="width: 120px" @change="fetchUsers">
              <el-option label="正常" :value="0" />
              <el-option label="锁定" :value="1" />
            </el-select>
            <el-select v-model="filters.role" clearable placeholder="角色" style="width: 120px" @change="fetchUsers">
              <el-option label="普通用户" :value="0" />
              <el-option label="管理员" :value="1" />
            </el-select>
            <el-button @click="resetFilters">重置</el-button>
            <el-button @click="fetchUsers">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table :data="users" stripe v-loading="loading" class="table">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.role === 1 ? 'primary' : 'success'">
              {{ row.role === 1 ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 0 ? 'success' : 'danger'">
              {{ row.status === 0 ? '正常' : '锁定' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="110">
          <template #default="{ row }">
            {{ toMoney(row.balance) }}
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button text size="small" @click="toggleStatus(row)">
              {{ row.status === 0 ? '锁定' : '解锁' }}
            </el-button>
            <el-button 
              text 
              size="small" 
              :type="row.role === 0 ? 'primary' : 'warning'" 
              @click="toggleAdmin(row)"
            >
              {{ row.role === 1 ? '取消管理员' : '设为管理员' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import type { UserDTO } from '@/api/user'
import { listUsers, toggleUserStatus, toggleAdminRole } from '@/api/user'
import { useUserStore } from '@/store/user'

const loading = ref(false)
const users = ref<UserDTO[]>([])
const filters = reactive({
  keyword: '',
  status: undefined as number | undefined,
  role: undefined as number | undefined
})

const userStore = useUserStore()

const toMoney = (value?: number) => {
  if (!value) return '¥0.00'
  return `¥${Number(value).toFixed(2)}`
}

const formatDateTime = (value?: string) => {
  if (!value) return '-'
  return value.replace('T', ' ')
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = {}
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.status !== undefined) params.status = filters.status
    if (filters.role !== undefined) params.role = filters.role
    
    const res = await listUsers(params)
    if (res.code === 200) {
      users.value = res.data
    }
  } catch (e) {
    // 获取用户列表失败不弹窗提示
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  filters.keyword = ''
  filters.status = undefined
  filters.role = undefined
  fetchUsers()
}

const toggleStatus = async (row: UserDTO) => {
  const targetStatus = row.status === 0 ? 1 : 0
  const action = targetStatus === 1 ? '锁定' : '解锁'
  try {
    const res = await toggleUserStatus(row.id!, userStore.userInfo?.id || 0)
    if (res.code === 200) {
      ElMessage.success(`${action}成功`)
      row.status = targetStatus
    }
  } catch (e: any) {
    ElMessage.error(e.message || `${action}失败`)
  }
}

const toggleAdmin = async (row: UserDTO) => {
  const targetRole = row.role === 0 ? 1 : 0
  const action = targetRole === 1 ? '设为管理员' : '取消管理员'
  try {
    const res = await toggleAdminRole(row.id!, userStore.userInfo?.id || 0)
    if (res.code === 200) {
      ElMessage.success(`${action}成功`)
      row.role = targetRole
    }
  } catch (e: any) {
    ElMessage.error(e.message || `${action}失败`)
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.page {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.actions {
  display: flex;
  gap: 12px;
}

.table {
  margin-top: 16px;
}
</style>