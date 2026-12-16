import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
//导入我想进入的页面
import Home from '../views/Home.vue'

const routes = [

  {
    path:'/',
    redirect:"/login"
  }
  ,
  {
    path:'/manage',component: () => import('../views/Manage.vue'),
    redirect: '/manage/home', // 只敲 /manage 时直接落到首页，避免出现空白页
    children:[

      {
        // 访问根路径 / 时，直接显示 Home.vue
        path: 'home',
        name: 'Home',
        meta:{title:'首页'},
        component: Home
      },
      {
        path: 'data',
        name: 'Data',
        meta: {title:'数据展示页面'} ,
        component: () => import('../views/Data.vue')
      },
        {
          path: 'employee',
          name: 'Employee',
          meta: {title:'员工信息页面', role:'ADMIN'} ,
          component: () => import('../views/Employee.vue')
        },
        {
          path: 'admin',
          name:'Admin',
          meta:{title:'管理员信息页面', role:'ADMIN'},
          component: () => import('../views/Admin.vue')
        },
        {
          path:'person',
          name:'Person',
          meta:{title:'个人信息页面'},
          component: () =>import('../views/Person.vue')
        },
        {
          path:'password',
          name: 'Password',
          meta:{title:'修改密码'},
          component: () =>import('../views/Password.vue')

        },
        {
          path:'article',
          name:'Article',
          meta:{title:"文章信息", role:'ADMIN'},
          component: () =>import('../views/Article.vue')
        },
        {
          // 员工投稿页：管理员只审核不写稿，进来也会被拦回首页（员工 Token 的 role 值是 EMP）
          path:'myArticle',
          name:'MyArticle',
          meta:{title:'我的文章', role:'EMP'},
          component: () =>import('../views/MyArticle.vue')
        },
        {
          // 文章广场：所有已发布的文章，管理员和员工都能浏览
          path:'postList',
          name:'PostList',
          meta:{title:'文章广场'},
          component: () =>import('../views/PostList.vue')
        },
        {
          // 文章详情：不在左侧菜单里，从首页 / 文章广场点进去；每次打开给文章 +1 阅读
          path:'post/:id',
          name:'PostDetail',
          meta:{title:'文章详情'},
          component: () =>import('../views/ArticleDetail.vue')
        },
        {
          path:'department',
          name:'Department',
          meta:{title:'部门信息', role:'ADMIN'},
          component: () =>import('../views/Department.vue')
        }
    ]
  },
  {
    path:'/Login',
    name:'Login',
    meta:{title:"登录系统"},
    component: () => import('../views/Login.vue')
  },
  {
    path:'/register',
    name:'register',
    meta:{title:"注册系统"},
    component: () => import('../views/Register.vue')
  },
  {
    path:'/404',
    name:'Not Found',
    meta:{title:'404'},
    component: () => import('../views/404.vue')
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }


]


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: routes,
})

// ============ 全局路由守卫 ============

// 不需要登录就能访问的页面
const PUBLIC_PATHS = ['/Login', '/register', '/404']

// 读取本地缓存的登录用户，解析失败时给个空对象，避免整个守卫抛异常
const getLoginUser = () => {
  try {
    return JSON.parse(localStorage.getItem('xm-pro-user') || '{}')
  } catch (e) {
    return {}
  }
}

const clearLoginState = () => {
  localStorage.removeItem('xm-pro-token')
  localStorage.removeItem('xm-pro-user')
}

/**
 * 只解码 JWT 的 payload 看 exp 有没有过期。
 * 这里不校验签名——签名是后端拦截器的事，前端校验签名没有意义（密钥在前端就等于公开）。
 * 解析不出来一律当作无效 Token。
 */
const isTokenExpired = (token) => {
  // 结构必须是 header.payload.signature 三段。像 "undefined" 这种脏数据直接判无效，
  // 免得带着它去请求后端再被 401 弹回来
  if (!token || token.split('.').length !== 3) return true
  try {
    const payload = token.split('.')[1]
    // JWT 用的是 base64url，先换回标准 base64
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/')
    // 载荷里有中文（如 name），atob 出来是 latin1，要用百分号解码还原 UTF-8
    const json = decodeURIComponent(
      atob(base64).split('').map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)).join('')
    )
    const { exp } = JSON.parse(json)
    if (!exp) return true
    // exp 单位是秒；留 10 秒余量，避免刚跳进去就过期
    return Date.now() >= (exp - 10) * 1000
  } catch (e) {
    // 解码异常（base64 不完整、载荷被截断、编码不规范）不等于"已过期"。
    // 这里返回 true 会把刚登录成功的用户立刻踢回登录页，所以改为放行，
    // 真正的失效由后端 401 + request.js 的 toLogin() 统一兜底
    return false
  }
}

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '后台管理系统'

  const token = localStorage.getItem('xm-pro-token')
  const user = getLoginUser()
  // Token 要"存在且未过期"才算登录，只判存在的话过期后照样能进后台
  const isLogin = !!token && !isTokenExpired(token)

  // 1. 已登录还想去登录页/注册页，直接送回后台首页
  if (isLogin && (to.path === '/Login' || to.path === '/register')) {
    next('/manage/home')
    return
  }

  // 2. 公开页面放行（/404 必须放，否则 catch-all 重定向会死循环）
  if (PUBLIC_PATHS.includes(to.path)) {
    next()
    return
  }

  // 3. 没登录（或 Token 已过期）→ 清掉残留登录态，回登录页并记住原本要去哪
  if (!isLogin) {
    if (token) {
      clearLoginState()
      ElMessage.warning('登录已过期，请重新登录')
    }
    next({ path: '/Login', query: to.fullPath === '/Login' ? {} : { redirect: to.fullPath } })
    return
  }

  // 4. 页面限定了角色（文章管理=ADMIN、我的文章=EMP），身份不符先在前端拦一道（后端还会再拦一次）
  if (to.meta.role && user.role !== to.meta.role) {
    ElMessage.warning(to.meta.role === 'ADMIN' ? '该功能仅管理员可用' : '该功能仅员工可用')
    next('/manage/home')
    return
  }

  next() // 确保一定要调用 next(),才能实现跳转
})

export default router
