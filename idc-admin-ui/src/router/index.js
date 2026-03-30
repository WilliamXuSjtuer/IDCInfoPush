import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'idc',
        name: 'IdcManage',
        meta: { title: 'IDC管理', icon: 'OfficeBuilding' },
        children: [
          {
            path: 'list',
            name: 'IdcList',
            component: () => import('@/views/idc/list.vue'),
            meta: { title: 'IDC列表', icon: 'List' }
          },
          {
            path: 'add',
            name: 'IdcAdd',
            component: () => import('@/views/idc/edit.vue'),
            meta: { title: '添加IDC', icon: 'Plus', hidden: true }
          },
          {
            path: 'edit/:id',
            name: 'IdcEdit',
            component: () => import('@/views/idc/edit.vue'),
            meta: { title: '编辑IDC', icon: 'Edit', hidden: true }
          },
          {
            path: 'detail/:id',
            name: 'IdcDetail',
            component: () => import('@/views/idc/detail.vue'),
            meta: { title: 'IDC详情', icon: 'Document', hidden: true }
          }
        ]
      },
      {
        path: 'tag',
        name: 'TagManage',
        component: () => import('@/views/tag/index.vue'),
        meta: { title: '标签管理', icon: 'PriceTag' }
      },
      {
        path: 'attachment',
        name: 'AttachmentManage',
        component: () => import('@/views/attachment/index.vue'),
        meta: { title: '附件管理', icon: 'FolderOpened' }
      },
      {
        path: 'system',
        name: 'SystemManage',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          {
            path: 'user',
            name: 'UserManage',
            component: () => import('@/views/system/user.vue'),
            meta: { title: '用户管理', icon: 'User' }
          },
          {
            path: 'role',
            name: 'RoleManage',
            component: () => import('@/views/system/role.vue'),
            meta: { title: '角色管理', icon: 'UserFilled' }
          },
          {
            path: 'menu',
            name: 'MenuManage',
            component: () => import('@/views/system/menu.vue'),
            meta: { title: '菜单管理', icon: 'Menu' }
          },
          {
            path: 'dept',
            name: 'DeptManage',
            component: () => import('@/views/system/dept.vue'),
            meta: { title: '部门管理', icon: 'OfficeBuilding' }
          }
        ]
      },
      {
        path: 'monitor',
        name: 'Monitor',
        component: () => import('@/views/monitor/index.vue'),
        meta: { title: '系统监控', icon: 'Monitor' }
      },
      {
        path: 'notification',
        name: 'Notification',
        component: () => import('@/views/notification/index.vue'),
        meta: { title: '通知中心', icon: 'Bell' }
      },
      {
        path: 'agent',
        name: 'AgentSearch',
        component: () => import('@/views/agent/index.vue'),
        meta: { title: 'AI智能搜索', icon: 'Cpu' }
      },
      {
        path: 'search',
        name: 'AdvancedSearch',
        component: () => import('@/views/search/index.vue'),
        meta: { title: '高级搜索', icon: 'Search' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User', hidden: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404', hidden: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

NProgress.configure({ showSpinner: false })

router.beforeEach((to, from, next) => {
  NProgress.start()
  document.title = to.meta.title ? `${to.meta.title} - IDC信息管理系统` : 'IDC信息管理系统'
  const userStore = useUserStore()
  const token = userStore.token
  if (to.path === '/login') {
    next()
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
