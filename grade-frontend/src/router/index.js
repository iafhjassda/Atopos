import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const layout = () => import('@/layout/Layout.vue')

const routes = [
  { path: '/login', name: 'login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  {
    path: '/', component: layout, redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '首页看板', icon: 'HomeFilled' } },
      { path: 'profile', name: 'profile', component: () => import('@/views/Profile.vue'), meta: { title: '个人中心', hidden: true } },
      { path: 'notices', name: 'notices', component: () => import('@/views/Notices.vue'), meta: { title: '公告通知', icon: 'Bell', hidden: true } },
      // 管理员
      { path: 'admin/majors', name: 'majors', component: () => import('@/views/admin/Majors.vue'), meta: { title: '专业管理', icon: 'Collection', roles: ['ADMIN'] } },
      { path: 'admin/classes', name: 'classes', component: () => import('@/views/admin/Classes.vue'), meta: { title: '班级管理', icon: 'School', roles: ['ADMIN'] } },
      { path: 'admin/students', name: 'students', component: () => import('@/views/admin/Students.vue'), meta: { title: '学生管理', icon: 'User', roles: ['ADMIN'] } },
      { path: 'admin/teachers', name: 'teachers', component: () => import('@/views/admin/Teachers.vue'), meta: { title: '教师管理', icon: 'Avatar', roles: ['ADMIN'] } },
      { path: 'admin/courses', name: 'courses', component: () => import('@/views/admin/Courses.vue'), meta: { title: '课程管理', icon: 'Reading', roles: ['ADMIN'] } },
      { path: 'admin/semesters', name: 'semesters', component: () => import('@/views/admin/Semesters.vue'), meta: { title: '学期管理', icon: 'Calendar', roles: ['ADMIN'] } },
      { path: 'admin/teaching-classes', name: 'teaching-classes', component: () => import('@/views/admin/TeachingClasses.vue'), meta: { title: '开课排课', icon: 'Tickets', roles: ['ADMIN'] } },
      { path: 'admin/users', name: 'users', component: () => import('@/views/admin/Users.vue'), meta: { title: '账号管理', icon: 'Key', roles: ['ADMIN'] } },
      { path: 'admin/statistics', name: 'statistics', component: () => import('@/views/admin/Statistics.vue'), meta: { title: '统计分析', icon: 'DataAnalysis', roles: ['ADMIN'] } },
      { path: 'admin/logs', name: 'logs', component: () => import('@/views/admin/Logs.vue'), meta: { title: '操作日志', icon: 'Document', roles: ['ADMIN'] } },
      // 教师
      { path: 'teacher/classes', name: 'teacher-classes', component: () => import('@/views/teacher/MyClasses.vue'), meta: { title: '我的授课班', icon: 'Tickets', roles: ['TEACHER'] } },
      { path: 'teacher/scores', name: 'score-entry', component: () => import('@/views/teacher/ScoreEntry.vue'), meta: { title: '成绩录入', icon: 'EditPen', roles: ['TEACHER'] } },
      { path: 'teacher/analysis', name: 'teacher-analysis', component: () => import('@/views/teacher/Analysis.vue'), meta: { title: '成绩分析', icon: 'TrendCharts', roles: ['TEACHER'] } },
      // 学生
      { path: 'student/scores', name: 'student-scores', component: () => import('@/views/student/MyScores.vue'), meta: { title: '我的成绩', icon: 'DocumentChecked', roles: ['STUDENT'] } },
      { path: 'student/transcript', name: 'transcript', component: () => import('@/views/student/Transcript.vue'), meta: { title: '我的成绩单', icon: 'Memo', roles: ['STUDENT'] } },
      { path: 'student/ranking', name: 'ranking', component: () => import('@/views/student/Ranking.vue'), meta: { title: '绩点排名', icon: 'Trophy', roles: ['STUDENT'] } },
      { path: 'student/timetable', name: 'timetable', component: () => import('@/views/student/Timetable.vue'), meta: { title: '我的课表', icon: 'Calendar', roles: ['STUDENT'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (to.meta.public) return next()
  if (!store.token) return next('/login')
  const roles = to.meta.roles
  if (roles && !roles.includes(store.role)) return next('/dashboard')
  next()
})

export function visibleRoutes() {
  const store = useUserStore()
  return routes[1].children.filter(r => !r.meta.hidden && (!r.meta.roles || r.meta.roles.includes(store.role)))
}

export default router
