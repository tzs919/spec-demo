import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAppStore } from '@/stores'

// Lazy load views for better performance
const HomeView = () => import('@/views/HomeView.vue')
const ProductsView = () => import('@/views/ProductsView.vue')
const ProductDetailView = () => import('@/views/ProductDetailView.vue')
const ProductCreateView = () => import('@/views/ProductCreateView.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'home',
    component: HomeView,
    meta: {
      title: '首页',
      description: '产品展示系统首页'
    }
  },
  {
    path: '/products',
    name: 'products',
    component: ProductsView,
    meta: {
      title: '产品列表',
      description: '浏览所有产品'
    }
  },
  {
    path: '/products/create',
    name: 'product-create',
    component: ProductCreateView,
    meta: {
      title: '创建产品',
      description: '创建新的产品'
    }
  },
  {
    path: '/products/:id(\\d+)',
    name: 'product-detail',
    component: ProductDetailView,
    meta: {
      title: '产品详情',
      description: '查看产品详细信息'
    },
    props: (route) => ({
      id: parseInt(route.params.id as string)
    })
  },
  {
    path: '/about',
    name: 'about',
    component: () => import('@/views/AboutView.vue'),
    meta: {
      title: '关于我们',
      description: '了解产品展示系统'
    }
  },
  {
    path: '/404',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue'),
    meta: {
      title: '页面未找到',
      description: '您访问的页面不存在'
    }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    // 如果有保存的位置（浏览器前进/后退），恢复到该位置
    if (savedPosition) {
      return savedPosition
    }

    // 如果有锚点，滚动到锚点
    if (to.hash) {
      return {
        el: to.hash,
        behavior: 'smooth'
      }
    }

    // 否则滚动到顶部
    return { top: 0, behavior: 'smooth' }
  }
})

// Global navigation guards
router.beforeEach((to, from, next) => {
  const appStore = useAppStore()

  // Track page view
  appStore.trackPageView(to.path)

  // Start loading indicator
  appStore.setLoading(true)

  // Validate product detail route
  if (to.name === 'product-detail') {
    const id = parseInt(to.params.id as string)
    if (isNaN(id) || id <= 0) {
      next('/404')
      return
    }
  }

  next()
})

router.afterEach((to) => {
  const appStore = useAppStore()

  // Stop loading indicator
  appStore.setLoading(false)

  // Update page title
  const title = to.meta?.title as string
  if (title) {
    appStore.setTitle(title)
  }

  // Update meta description
  const description = to.meta?.description as string
  if (description) {
    const metaDescription = document.querySelector('meta[name="description"]')
    if (metaDescription) {
      metaDescription.setAttribute('content', description)
    }
  }

  // Update breadcrumbs based on route
  updateBreadcrumbs(to, appStore)
})

// Error handling
router.onError((error) => {
  const appStore = useAppStore()
  appStore.setLoading(false)
  appStore.showGlobalError(error)
  console.error('Router error:', error)
})

// Helper function to update breadcrumbs
function updateBreadcrumbs(to: any, appStore: any) {
  const breadcrumbs = []

  // Always include home
  breadcrumbs.push({
    title: '首页',
    href: '/',
    disabled: false
  })

  // Add route-specific breadcrumbs
  if (to.name === 'products') {
    breadcrumbs.push({
      title: '产品列表',
      href: '/products',
      disabled: true
    })
  } else if (to.name === 'product-create') {
    breadcrumbs.push(
      {
        title: '产品列表',
        href: '/products',
        disabled: false
      },
      {
        title: '创建产品',
        disabled: true
      }
    )
  } else if (to.name === 'product-detail') {
    breadcrumbs.push(
      {
        title: '产品列表',
        href: '/products',
        disabled: false
      },
      {
        title: '产品详情',
        disabled: true
      }
    )
  } else if (to.name === 'about') {
    breadcrumbs.push({
      title: '关于我们',
      href: '/about',
      disabled: true
    })
  }

  appStore.setBreadcrumbs(breadcrumbs)
}

export default router