<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="240px" class="aside">
      <div class="aside-header">
        <img class="aside-logo" src="/logo-wide.jpg" alt="星云拍场" />
      </div>

      <el-menu
        :default-active="activeMenu"
        router
        class="menu"
        :collapse="false"
        active-text-color="#667eea"
      >
        <el-menu-item index="/home">
          <template #title>
            <el-icon><House /></el-icon>
            <span>首页</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/history">
          <template #title>
            <el-icon><Timer /></el-icon>
            <span>历史浏览</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/favorites">
          <template #title>
            <el-icon><StarFilled /></el-icon>
            <span>商品收藏</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/address">
          <template #title>
            <el-icon><Location /></el-icon>
            <span>收货地址</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/recharge">
          <template #title>
            <el-icon><Wallet /></el-icon>
            <span>充值中心</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/orders">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>我的订单</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/logs">
          <template #title>
            <el-icon><Notebook /></el-icon>
            <span>操作日志</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/profile">
          <template #title>
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </template>
        </el-menu-item>

        <el-menu-item index="/security">
          <template #title>
            <el-icon><Lock /></el-icon>
            <span>安全中心</span>
          </template>
        </el-menu-item>

        <el-sub-menu v-if="userStore.userInfo?.role === 1" index="/admin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>管理员后台</span>
          </template>
          <el-menu-item index="/admin/categories">
            <el-icon><Menu /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/products">
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <el-icon><Van /></el-icon>
            <span>订单发货</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/logs">
            <el-icon><Notebook /></el-icon>
            <span>操作日志</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>

      <div class="aside-footer">
        <div class="footer-info">
          <el-icon><InfoFilled /></el-icon>
          <span>星云拍场 v1.0</span>
        </div>
        <div class="footer-powered">
          <a href="https://litx.cn" target="_blank" class="powered-link">
            Powered By Litx
          </a>
        </div>
      </div>
    </el-aside>

    <!-- 主容器 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <div class="page-title">
            <h2 class="title-text">{{ pageTitle }}</h2>
          </div>
        </div>

        <div class="header-right">
          <template v-if="isLoggedIn">
            <div class="balance-card" v-if="balanceText">
              <el-icon class="balance-icon"><Coin /></el-icon>
              <div class="balance-info">
                <span class="balance-label">账户余额</span>
                <span class="balance-value">{{ balanceText }}</span>
              </div>
            </div>

            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notice-badge">
              <el-button
                text
                class="notice-btn"
                @click="openNoticeDrawer"
              >
                <el-icon class="notice-icon"><Bell /></el-icon>
              </el-button>
            </el-badge>

            <el-dropdown @command="handleUserCommand" trigger="click">
              <div class="user-profile">
                <el-avatar
                  :size="36"
                  :src="userStore.userInfo?.avatar"
                  class="user-avatar"
                >
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <span class="nickname">{{ userStore.userInfo?.nickname || '用户' }}</span>
                  <el-tag
                    v-if="userStore.userInfo?.role === 1"
                    size="small"
                    type="danger"
                    effect="dark"
                    class="role-tag"
                  >
                    管理员
                  </el-tag>
                </div>
                <el-icon class="arrow-icon"><ArrowDown /></el-icon>
              </div>

              <template #dropdown>
                <el-dropdown-menu class="user-dropdown">
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="security">
                    <el-icon><Lock /></el-icon>
                    安全中心
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" round @click="goLogin">
              <el-icon><User /></el-icon>
              登录
            </el-button>
          </template>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 通知抽屉 -->
  <el-drawer
    v-model="noticeDrawer"
    title="通知中心"
    size="450px"
    class="notice-drawer"
  >
    <div class="drawer-header">
      <el-button text @click="refreshNotices" class="refresh-btn">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <el-tag v-if="unreadCount > 0" type="danger" effect="dark">
        {{ unreadCount }} 条未读
      </el-tag>
    </div>

    <el-empty v-if="notices.length === 0" description="暂无通知" />

    <el-scrollbar v-else height="calc(100vh - 160px)" class="notice-scrollbar">
      <div
        v-for="item in notices"
        :key="item.id"
        class="notice-item"
        :class="{ unread: item.isRead === 0 }"
      >
        <div class="notice-header">
          <div class="notice-title-row">
            <el-badge is-dot :hidden="item.isRead === 1" class="notice-badge-dot" />
            <h4 class="notice-title">{{ item.title }}</h4>
          </div>
          <div class="notice-actions">
            <el-button
              text
              size="small"
              @click="markRead(item.id)"
              :disabled="item.isRead === 1"
            >
              <el-icon><Check /></el-icon>
              已读
            </el-button>
            <el-button
              text
              size="small"
              type="danger"
              @click="removeNotice(item.id)"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
        <div class="notice-content">{{ item.content }}</div>
        <div class="notice-time" v-if="item.createTime">
          <el-icon><Clock /></el-icon>
          {{ formatDateTime(item.createTime) }}
        </div>
      </div>
    </el-scrollbar>
  </el-drawer>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  House,
  Document,
  User,
  Setting,
  Goods,
  Van,
  Menu,
  Bell,
  Coin,
  ArrowDown,
  SwitchButton,
  Refresh,
  Check,
  Delete,
  Clock,
  InfoFilled,
  Wallet,
  Location,
  Lock,
  Notebook,
  StarFilled,
  Timer
} from '@element-plus/icons-vue'
import { listNotices, deleteNotice, readNotice, type NotificationItem } from '@/api/notice'
import { useUserStore } from '@/store/user'
import { connectWebSocket, disconnectWebSocket } from '@/utils/websocket'

const NOTICE_POLL_MS = 3000

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const pageTitles: Record<string, string> = {
  '/home': '首页',
  '/orders': '我的订单',
  '/profile': '个人中心',
  '/recharge': '充值中心',
  '/address': '收货地址',
  '/security': '安全中心',
  '/logs': '操作日志',
  '/favorites': '商品收藏',
  '/history': '历史浏览',
  '/admin/products': '商品管理',
  '/admin/orders': '订单发货',
  '/admin/categories': '分类管理',
  '/admin/users': '用户管理',
  '/admin/logs': '操作日志',
  '/notices': '通知中心'
}

const isLoggedIn = computed(() => !!(userStore.token || localStorage.getItem('token')))

const pageTitle = computed(() => {
  const path = route.path
  for (const key of Object.keys(pageTitles)) {
    if (path.startsWith(key)) {
      return pageTitles[key]
    }
  }
  return '星云拍场'
})

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/orders')) return '/orders'
  if (path.startsWith('/profile')) return '/profile'
  if (path.startsWith('/recharge')) return '/recharge'
  if (path.startsWith('/address')) return '/address'
  if (path.startsWith('/security')) return '/security'
  if (path.startsWith('/logs')) return '/logs'
  if (path.startsWith('/favorites')) return '/favorites'
  if (path.startsWith('/history')) return '/history'
  if (path.startsWith('/admin/products')) return '/admin/products'
  if (path.startsWith('/admin/orders')) return '/admin/orders'
  if (path.startsWith('/admin/categories')) return '/admin/categories'
  if (path.startsWith('/admin/users')) return '/admin/users'
  if (path.startsWith('/admin/logs')) return '/admin/logs'
  return '/home'
})

const noticeDrawer = ref(false)
const notices = ref<NotificationItem[]>([])

const unreadCount = computed(() => notices.value.filter(n => n.isRead === 0).length)
const balanceText = computed(() => {
  if (userStore.balance === null || userStore.balance === undefined) return ''
  return `¥${Number(userStore.balance).toFixed(2)}`
})

const formatDateTime = (value?: string) => {
  if (!value) return ''
  return value.replace('T', ' ').split('.')[0]
}

const refreshNotices = async () => {
  try {
    const res: any = await listNotices()
    notices.value = res.data || []
  } catch (e) {
    // 获取通知失败不弹窗提示
  }
}

const handleNoticesRefresh = async () => {
  if (!localStorage.getItem('token')) return
  try {
    await refreshNotices()
  } catch (e) {}
}

const noticePollTimer = ref<number | null>(null)

const startNoticePolling = () => {
  if (noticePollTimer.value) return
  noticePollTimer.value = window.setInterval(() => {
    if (document.hidden) return
    handleNoticesRefresh()
  }, NOTICE_POLL_MS)
}

const stopNoticePolling = () => {
  if (!noticePollTimer.value) return
  window.clearInterval(noticePollTimer.value)
  noticePollTimer.value = null
}

const handleVisibilityChange = () => {
  if (!document.hidden) {
    handleNoticesRefresh()
  }
}

const handleWsNotification = (data: any) => {
  if (!data || !data.title) return

  if (data.id && notices.value.some(n => n.id === data.id)) return

  const newNotice: NotificationItem = {
    id: data.id || Date.now(),
    userId: data.userId,
    title: data.title || '',
    content: data.content || '',
    type: data.type ?? 0,
    isRead: data.isRead ?? 0,
    createTime: data.createTime || new Date().toISOString()
  }
  notices.value.unshift(newNotice)
}

const refreshUserData = async () => {
  if (!userStore.userInfo) {
    await userStore.getUserInfo()
  }
  if (userStore.balance === null) {
    await userStore.getBalance()
  }
}

const openNoticeDrawer = async () => {
  noticeDrawer.value = true
  await refreshNotices()
}

const markRead = async (id: number) => {
  try {
    await readNotice(id)
    const target = notices.value.find(n => n.id === id)
    if (target) target.isRead = 1
  } catch (e) {
    ElMessage.error('标记已读失败')
  }
}

const removeNotice = async (id: number) => {
  try {
    await deleteNotice(id)
    notices.value = notices.value.filter(n => n.id !== id)
  } catch (e) {
    ElMessage.error('删除通知失败')
  }
}

const handleUserCommand = async (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    await router.replace('/login')
  } else if (command === 'profile') {
    await router.push('/profile')
  } else if (command === 'security') {
    await router.push('/security')
  }
}

const goLogin = () => {
  router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
}

onMounted(async () => {
  try {
    await refreshUserData()
    await refreshNotices()
  } catch (e) {}

  window.addEventListener('notices:refresh', handleNoticesRefresh)
  window.addEventListener('focus', handleNoticesRefresh)
  document.addEventListener('visibilitychange', handleVisibilityChange)
  startNoticePolling()

  const userId = userStore.userInfo?.id
  if (userId) {
    connectWebSocket({
      userId,
      onNotification: handleWsNotification
    })
  }
})

onBeforeUnmount(() => {
  stopNoticePolling()
  disconnectWebSocket()
  window.removeEventListener('notices:refresh', handleNoticesRefresh)
  window.removeEventListener('focus', handleNoticesRefresh)
  document.removeEventListener('visibilitychange', handleVisibilityChange)
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

/* 侧边栏 */
.aside {
  background: white;
  border-right: 1px solid var(--border-lighter);
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}

.aside-header {
  padding: 16px;
  border-bottom: 1px solid var(--border-lighter);
}

.aside-logo {
  width: 100%;
  height: 48px;
  object-fit: contain;
}

.menu {
  flex: 1;
  border-right: none;
  padding: 8px;
}

.menu :deep(.el-menu-item),
.menu :deep(.el-sub-menu__title) {
  border-radius: 10px;
  margin-bottom: 4px;
  transition: var(--transition-fast);
}

.menu :deep(.el-menu-item:hover),
.menu :deep(.el-sub-menu__title:hover) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
}

.menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15), rgba(118, 75, 162, 0.15));
}

.aside-footer {
  padding: 16px;
  border-top: 1px solid var(--border-lighter);
}

.footer-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 12px;
}

.footer-powered {
  margin-top: 8px;
}

.powered-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--color-primary);
  font-size: 11px;
  text-decoration: none;
  transition: var(--transition-fast);
}

.powered-link:hover {
  color: var(--color-primary-dark);
  text-decoration: underline;
}

/* 头部 */
.header {
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: white;
  border-bottom: 1px solid var(--border-lighter);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.header-left {
  display: flex;
  align-items: center;
}

.page-title {
  position: relative;
}

.title-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
  position: relative;
}

.title-text::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 0;
  width: 40px;
  height: 3px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.balance-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  border-radius: 12px;
  transition: var(--transition-fast);
}

.balance-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.balance-icon {
  font-size: 24px;
  color: #667eea;
}

.balance-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.balance-label {
  font-size: 11px;
  color: var(--text-secondary);
}

.balance-value {
  font-size: 15px;
  font-weight: 700;
  color: #667eea;
}

.notice-badge {
  display: inline-flex;
}

.notice-btn {
  padding: 8px 12px;
  border-radius: 10px;
  transition: var(--transition-fast);
}

.notice-btn:hover {
  background: var(--bg-page);
}

.notice-icon {
  font-size: 22px;
  color: var(--text-regular);
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 6px;
  border-radius: 12px;
  cursor: pointer;
  transition: var(--transition-fast);
  border: 1px solid var(--border-lighter);
}

.user-profile:hover {
  background: var(--bg-page);
  border-color: var(--primary-light);
}

.user-avatar {
  border: 2px solid var(--border-lighter);
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nickname {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 14px;
}

.role-tag {
  font-size: 10px;
  padding: 0 6px;
}

.arrow-icon {
  color: var(--text-secondary);
  font-size: 14px;
}

/* 主内容 */
.main {
  background: var(--bg-page);
  padding: 0;
}

/* 下拉菜单 */
.user-dropdown :deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: 8px;
  margin: 4px 8px;
}

.user-dropdown :deep(.el-dropdown-menu__item:hover) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  color: var(--primary-color);
}

/* 通知抽屉 */
.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-lighter);
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

.notice-scrollbar {
  padding-right: 8px;
}

.notice-item {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  border: 1px solid var(--border-lighter);
  transition: var(--transition-fast);
}

.notice-item:hover {
  box-shadow: var(--shadow-sm);
  border-color: var(--primary-light);
}

.notice-item.unread {
  border-left: 3px solid #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05), rgba(118, 75, 162, 0.05));
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 10px;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.notice-badge-dot {
  margin-top: 2px;
}

.notice-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  line-height: 1.4;
}

.notice-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.notice-content {
  color: var(--text-regular);
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  margin-bottom: 10px;
}

.notice-time {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-secondary);
}

/* 响应式 */
@media (max-width: 1024px) {
  .aside {
    width: 200px !important;
  }

  .balance-card {
    display: none;
  }
}

@media (max-width: 768px) {
  .aside {
    width: 60px !important;
  }

  .aside-header {
    padding: 8px;
  }

  .aside-logo {
    height: 44px;
  }

  .menu :deep(.el-menu-item span),
  .menu :deep(.el-sub-menu__title span) {
    display: none;
  }

  .aside-footer {
    display: none;
  }

  .header {
    padding: 0 16px;
  }

  .user-info {
    display: none;
  }

  .user-profile {
    padding: 4px;
  }
}
</style>
