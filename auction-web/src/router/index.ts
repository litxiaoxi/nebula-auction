import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/home',
      component: () => import('@/layout/index.vue'),
      children: [
        {
          path: 'home',
          name: 'Home',
          component: () => import('@/views/home/index.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'orders',
          name: 'Orders',
          component: () => import('@/views/orders/index.vue'),
          meta: { title: '我的订单', requiresAuth: true }
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/profile/index.vue'),
          meta: { title: '个人中心', requiresAuth: true }
        },
        {
          path: 'recharge',
          name: 'Recharge',
          component: () => import('@/views/recharge/index.vue'),
          meta: { title: '充值中心', requiresAuth: true }
        },
        {
          path: 'address',
          name: 'Address',
          component: () => import('@/views/address/index.vue'),
          meta: { title: '收货地址', requiresAuth: true }
        },
        {
          path: 'security',
          name: 'Security',
          component: () => import('@/views/security/index.vue'),
          meta: { title: '安全中心', requiresAuth: true }
        },
        {
          path: 'logs',
          name: 'Logs',
          component: () => import('@/views/logs/index.vue'),
          meta: { title: '操作日志', requiresAuth: true }
        },
        {
          path: 'favorites',
          name: 'Favorites',
          component: () => import('@/views/favorites/index.vue'),
          meta: { title: '商品收藏', requiresAuth: true }
        },
        {
          path: 'history',
          name: 'History',
          component: () => import('@/views/history/index.vue'),
          meta: { title: '历史浏览', requiresAuth: true }
        },
        {
          path: 'notices',
          name: 'Notices',
          component: () => import('@/views/notices/index.vue'),
          meta: { title: '站内信', requiresAuth: true }
        },
        {
          path: 'product/:id',
          name: 'ProductDetail',
          component: () => import('@/views/product/detail.vue'),
          meta: { title: '商品详情' }
        },
        {
          path: 'admin/products',
          name: 'AdminProducts',
          component: () => import('@/views/admin/products/index.vue'),
          meta: { title: '商品管理', requiresAuth: true, requiresAdmin: true }
        },
        {
          path: 'admin/orders',
          name: 'AdminOrders',
          component: () => import('@/views/admin/orders/index.vue'),
          meta: { title: '订单发货', requiresAuth: true, requiresAdmin: true }
        },
        {
          path: 'admin/categories',
          name: 'AdminCategories',
          component: () => import('@/views/admin/categories/index.vue'),
          meta: { title: '分类管理', requiresAuth: true, requiresAdmin: true }
        },
        {
          path: 'admin/users',
          name: 'AdminUsers',
          component: () => import('@/views/admin/users/index.vue'),
          meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true }
        },
        {
          path: 'admin/logs',
          name: 'AdminLogs',
          component: () => import('@/views/admin/logs/index.vue'),
          meta: { title: '操作日志', requiresAuth: true, requiresAdmin: true }
        }
      ]
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录' }
    }
  ]
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = userStore.token || localStorage.getItem('token')

  if (to.meta.requiresAuth) {
    if (token) {
      // 如果有 token 但没有用户信息，则尝试获取
      if (!userStore.userInfo) {
        try {
          await userStore.getUserInfo()
          if (userStore.balance === null) {
            await userStore.getBalance()
          }
          if (to.meta.requiresAdmin && userStore.userInfo?.role !== 1) {
            next('/home')
            return
          }
          next()
        } catch (error) {
          userStore.logout()
          next('/login')
        }
      } else {
        if (to.meta.requiresAdmin && userStore.userInfo?.role !== 1) {
          next('/home')
          return
        }
        next()
      }
    } else {
      next({ path: '/login', query: { redirect: to.fullPath } })
    }
  } else {
    // 如果已登录还去登录页，直接跳转首页
    if (to.path === '/login' && token) {
      if (!userStore.userInfo) {
        try {
          await userStore.getUserInfo()
        } catch (e) {
          userStore.logout()
          next('/login')
          return
        }
      }
      const redirect = to.query.redirect as string
      if (redirect && redirect !== '/login') {
        next(redirect)
      } else {
        next(userStore.userInfo?.role === 1 ? '/admin/products' : '/')
      }
    } else {
      next()
    }
  }
})

export default router
