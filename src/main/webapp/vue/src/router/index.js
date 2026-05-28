import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/article/:id',
    name: 'Article',
    component: () => import('../views/Article.vue')
  },
  {
    path: '/category/:category',
    name: 'Category',
    component: () => import('../views/Category.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/user/:username',
    name: 'UserProfile',
    component: () => import('../views/UserProfile.vue')
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/Index.vue'),
    meta: { requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'articles',
        name: 'AdminArticles',
        component: () => import('../views/admin/Articles.vue')
      },
      {
        path: 'images',
        name: 'AdminImages',
        component: () => import('../views/admin/Images.vue')
      },
      {
        path: 'article/new',
        name: 'AdminArticleNew',
        component: () => import('../views/admin/ArticleEdit.vue')
      },
      {
        path: 'article/edit/:id',
        name: 'AdminArticleEdit',
        component: () => import('../views/admin/ArticleEdit.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAdmin) {
    if (!token) {
      alert('请先登录')
      next('/login')
      return
    }
    const username = localStorage.getItem('username')
    if (username !== 'admin') {
      alert('您没有管理员权限')
      next('/')
      return
    }
  }
  next()
})

export default router