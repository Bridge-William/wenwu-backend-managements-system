import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { getToken } from '@/utils/token'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'DataAnalysis' },
      },
      {
        path: 'artifacts',
        name: 'ArtifactList',
        component: () => import('@/views/artifact/index.vue'),
        meta: { title: '文物列表', icon: 'List' },
      },
      {
        path: 'artifacts/add',
        name: 'ArtifactAdd',
        component: () => import('@/views/artifact/form.vue'),
        meta: { title: '新增文物', icon: 'Plus' },
      },
      {
        path: 'artifacts/:id',
        name: 'ArtifactDetail',
        component: () => import('@/views/artifact/detail.vue'),
        meta: { title: '文物详情', icon: 'Document' },
      },
      {
        path: 'artifacts/:id/edit',
        name: 'ArtifactEdit',
        component: () => import('@/views/artifact/form.vue'),
        meta: { title: '编辑文物', icon: 'Edit' },
      },
      {
        path: 'review',
        name: 'Review',
        component: () => import('@/views/review/index.vue'),
        meta: { title: '待审核列表', icon: 'Select' },
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' },
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('@/views/role/index.vue'),
        meta: { title: '角色权限', icon: 'Key' },
      },
      {
        path: 'logs',
        name: 'Logs',
        component: () => import('@/views/log/index.vue'),
        meta: { title: '日志管理', icon: 'Document' },
      },
      {
        path: 'kg',
        name: 'KG',
        component: () => import('@/views/kg/index.vue'),
        meta: { title: '知识图谱', icon: 'Share' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const token = getToken()
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
