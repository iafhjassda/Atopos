<template>
  <el-container class="layout">
    <el-aside v-if="!isMobile" :width="collapse ? '64px' : '220px'" class="aside">
      <div class="brand" :class="{ mini: collapse }">
        <div class="brand-logo"><el-icon><Reading /></el-icon></div>
        <div v-if="!collapse" class="brand-text">
          <strong>成绩管理系统</strong><span>University Grade</span>
        </div>
      </div>
      <SideMenu :collapse="collapse" />
      <div v-if="!collapse" class="aside-foot">Java Web 课程设计 · 2026</div>
    </el-aside>

    <el-drawer v-if="isMobile" v-model="drawer" direction="ltr" size="240px" :with-header="false">
      <div class="brand"><div class="brand-logo"><el-icon><Reading /></el-icon></div>
        <div class="brand-text"><strong>成绩管理系统</strong><span>University Grade</span></div></div>
      <SideMenu :collapse="false" @click="drawer = false" />
    </el-drawer>

    <el-container class="right">
      <el-header class="header">
        <el-icon class="toggle" @click="toggle"><Fold v-if="!isMobile && !collapse" /><Expand v-else /></el-icon>
        <div class="header-title">{{ $route.meta.title || '大学成绩管理系统' }}</div>
        <div class="spacer"></div>
        <el-tag type="primary" effect="plain" size="small" class="role-tag">{{ roleLabel }}</el-tag>
        <el-dropdown @command="onCommand">
          <span class="user-trigger">
            <span class="avatar">{{ realName.charAt(0) }}</span>
            <span class="uname">{{ realName }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人中心</el-dropdown-item>
              <el-dropdown-item command="notices"><el-icon><Bell /></el-icon>公告通知</el-dropdown-item>
              <el-dropdown-item command="logout" divided><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import SideMenu from './SideMenu.vue'
import { useUserStore } from '@/stores/user'
import { useOptionsStore } from '@/stores/options'
import { authApi } from '@/api'

const store = useUserStore()
const options = useOptionsStore()
const router = useRouter()
const isMobile = ref(window.innerWidth < 900)
const collapse = ref(false)
const drawer = ref(false)

const resize = () => { isMobile.value = window.innerWidth < 900 }
onMounted(async () => {
  window.addEventListener('resize', resize)
  try { await options.load() } catch (e) { /* 后端未启动时由拦截器提示 */ }
})
onBeforeUnmount(() => window.removeEventListener('resize', resize))

const realName = computed(() => store.realName || '用户')
const roleLabel = computed(() => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' })[store.role] || '')
const toggle = () => isMobile.value ? (drawer.value = true) : (collapse.value = !collapse.value)

async function onCommand(cmd) {
  if (cmd === 'profile') return router.push('/profile')
  if (cmd === 'notices') return router.push('/notices')
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    try { await authApi.logout() } catch (e) { /* ignore */ }
    store.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #fff; border-right: 1px solid var(--app-border); display: flex; flex-direction: column; transition: width .2s; }
.brand { height: 62px; display: flex; align-items: center; gap: 10px; padding: 0 16px; border-bottom: 1px solid var(--app-border); }
.brand.mini { justify-content: center; padding: 0; }
.brand-logo { width: 34px; height: 34px; border-radius: 9px; background: linear-gradient(135deg, #2f5bea, #6c8bf1); color: #fff; display: flex; align-items: center; justify-content: center; font-size: 19px; flex-shrink: 0; }
.brand-text { display: flex; flex-direction: column; line-height: 1.3; }
.brand-text strong { font-size: 15px; }
.brand-text span { font-size: 10px; color: var(--app-muted); letter-spacing: .5px; }
.aside-foot { margin-top: auto; padding: 14px; font-size: 11px; color: #a1a8b5; border-top: 1px solid var(--app-border); }
.right { height: 100vh; overflow: hidden; }
.header { height: 62px; background: #fff; border-bottom: 1px solid var(--app-border); display: flex; align-items: center; gap: 12px; padding: 0 18px; }
.toggle { font-size: 19px; cursor: pointer; color: var(--app-muted); }
.header-title { font-weight: 600; font-size: 15px; }
.spacer { flex: 1; }
.user-trigger { display: flex; align-items: center; gap: 8px; cursor: pointer; outline: none; }
.avatar { width: 30px; height: 30px; border-radius: 50%; background: #eef2fe; color: #2f5bea; display: flex; align-items: center; justify-content: center; font-weight: 600; font-size: 13px; }
.uname { font-size: 14px; }
.main { padding: 18px; overflow-y: auto; background: var(--app-bg); }
@media (max-width: 768px) {
  .header { padding: 0 12px; }
  .header-title { font-size: 14px; }
  .uname, .role-tag { display: none; }
  .main { padding: 12px; }
}
</style>

