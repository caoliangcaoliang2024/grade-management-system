import { createRouter, createWebHistory } from 'vue-router'

/**
 * 侧边栏菜单路由（Layout 的子路由）
 * meta: title 标题 / icon 图标 / roles 可访问角色 / hidden 不在菜单显示
 */
export const menuRoutes = [
  {
    path: 'dashboard',
    name: 'Dashboard',
    component: () => import('@/views/admin/Dashboard.vue'),
    meta: { title: '数据看板', icon: 'DataAnalysis', roles: ['ADMIN'] }
  },
  {
    path: 'students',
    name: 'Students',
    component: () => import('@/views/admin/Students.vue'),
    meta: { title: '学生管理', icon: 'User', roles: ['ADMIN'] }
  },
  {
    path: 'teachers',
    name: 'Teachers',
    component: () => import('@/views/admin/Teachers.vue'),
    meta: { title: '教师管理', icon: 'Avatar', roles: ['ADMIN'] }
  },
  {
    path: 'org',
    name: 'Org',
    component: () => import('@/views/admin/Org.vue'),
    meta: { title: '院系班级', icon: 'OfficeBuilding', roles: ['ADMIN'] }
  },
  {
    path: 'courses',
    name: 'Courses',
    component: () => import('@/views/admin/Courses.vue'),
    meta: { title: '课程管理', icon: 'Reading', roles: ['ADMIN'] }
  },
  {
    path: 'semesters',
    name: 'Semesters',
    component: () => import('@/views/admin/Semesters.vue'),
    meta: { title: '学期管理', icon: 'Calendar', roles: ['ADMIN'] }
  },
  {
    path: 'teaching-classes',
    name: 'TeachingClasses',
    component: () => import('@/views/admin/TeachingClasses.vue'),
    meta: { title: '教学班管理', icon: 'Collection', roles: ['ADMIN'] }
  },
  {
    path: 'score-audit',
    name: 'ScoreAudit',
    component: () => import('@/views/admin/ScoreAudit.vue'),
    meta: { title: '成绩审核', icon: 'Finished', roles: ['ADMIN'] }
  },
  {
    path: 'statistics',
    name: 'Statistics',
    component: () => import('@/views/admin/Statistics.vue'),
    meta: { title: '统计分析', icon: 'TrendCharts', roles: ['ADMIN'] }
  },
  {
    path: 'teacher/classes',
    name: 'TeacherClasses',
    component: () => import('@/views/teacher/MyClasses.vue'),
    meta: { title: '我的教学班', icon: 'Collection', roles: ['TEACHER'] }
  },
  {
    path: 'teacher/classes/:id/scores',
    name: 'ScoreEntry',
    component: () => import('@/views/teacher/ScoreEntry.vue'),
    meta: { title: '成绩录入', icon: 'EditPen', roles: ['TEACHER'], hidden: true, activeMenu: '/teacher/classes' }
  },
  {
    path: 'student/select',
    name: 'CourseSelect',
    component: () => import('@/views/student/CourseSelect.vue'),
    meta: { title: '选课中心', icon: 'ShoppingCart', roles: ['STUDENT'] }
  },
  {
    path: 'student/courses',
    name: 'MyCourses',
    component: () => import('@/views/student/MyCourses.vue'),
    meta: { title: '我的课表', icon: 'Calendar', roles: ['STUDENT'] }
  },
  {
    path: 'student/scores',
    name: 'MyScores',
    component: () => import('@/views/student/MyScores.vue'),
    meta: { title: '成绩查询', icon: 'Document', roles: ['STUDENT'] }
  },
  {
    path: 'student/transcript',
    name: 'Transcript',
    component: () => import('@/views/student/Transcript.vue'),
    meta: { title: '我的成绩单', icon: 'Tickets', roles: ['STUDENT'] }
  },
  {
    path: 'profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', icon: 'Setting', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
  }
]

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/dashboard',
    children: menuRoutes
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

export function homeOf(role) {
  if (role === 'TEACHER') return '/teacher/classes'
  if (role === 'STUDENT') return '/student/select'
  return '/dashboard'
}

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || '首页'} - 大学成绩管理系统`
  const token = localStorage.getItem('gms_token')
  const user = JSON.parse(localStorage.getItem('gms_user') || 'null')
  if (to.path === '/login') {
    if (token && user) {
      next(homeOf(user.role))
    } else {
      next()
    }
    return
  }
  if (!token) {
    next('/login')
    return
  }
  const roles = to.meta.roles
  if (roles && user && !roles.includes(user.role)) {
    next(homeOf(user.role))
    return
  }
  next()
})

export default router