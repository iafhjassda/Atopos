<template>
  <div class="login-page">
    <div class="brand-panel">
      <div class="brand-inner">
        <div class="logo"><el-icon><Reading /></el-icon></div>
        <h1>大学成绩管理系统</h1>
        <p>University Grade Management System</p>
        <div class="features">
          <div><el-icon><User /></el-icon><span>管理员 · 教师 · 学生 三端协同</span></div>
          <div><el-icon><Tickets /></el-icon><span>排课选课、成绩录入与发布全流程</span></div>
          <div><el-icon><DataAnalysis /></el-icon><span>绩点排名与多维统计分析</span></div>
          <div><el-icon><Monitor /></el-icon><span>Spring Boot 4 + Vue 3 响应式架构</span></div>
        </div>
      </div>
      <div class="brand-foot">《Java Web应用》课程设计 · 2026-2027学年第一学期</div>
    </div>

    <div class="form-panel">
      <div class="login-box">
        <div class="mobile-logo"><el-icon><Reading /></el-icon><strong>大学成绩管理系统</strong></div>
        <h2>欢迎登录</h2>
        <div class="sub">请输入账号与口令进入系统</div>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入账号（工号 / 学号 / admin）" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入口令" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="submit" :loading="loading" @click="submit">登 录</el-button>
          </el-form-item>
        </el-form>
        <el-divider>演示账号（初始口令 grade）</el-divider>
        <div class="demo">
          <el-button v-for="d in demos" :key="d.role" size="small" plain @click="fill(d)">{{ d.label }}</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入口令', trigger: 'blur' }]
}
const demos = [
  { role: '管理员', username: 'admin' },
  { role: '教师', username: 'T2020004' },
  { role: '学生', username: '2023010101' }
]
const fill = d => { form.username = d.username; form.password = 'grade' }

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = await authApi.login(form)
    store.setLogin(data)
    ElMessage.success('登录成功，欢迎回来')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { height: 100vh; display: flex; background: #f7f9ff; }
.brand-panel { flex: 1; background: linear-gradient(145deg, #1e40af 0%, #2f5bea 55%, #6c8bf1 100%); color: #fff; display: flex; flex-direction: column; justify-content: center; padding: 60px; position: relative; overflow: hidden; }
.brand-panel::after { content: ''; position: absolute; width: 420px; height: 420px; border-radius: 50%; background: rgba(255,255,255,.07); right: -120px; top: -120px; }
.brand-panel::before { content: ''; position: absolute; width: 260px; height: 260px; border-radius: 50%; background: rgba(255,255,255,.06); left: -80px; bottom: -60px; }
.brand-inner { position: relative; z-index: 1; max-width: 460px; }
.logo { width: 56px; height: 56px; border-radius: 16px; background: rgba(255,255,255,.18); display: flex; align-items: center; justify-content: center; font-size: 30px; margin-bottom: 26px; }
.brand-inner h1 { font-size: 34px; margin: 0 0 8px; letter-spacing: 2px; }
.brand-inner p { font-size: 13px; opacity: .75; letter-spacing: 1px; margin: 0 0 40px; }
.features div { display: flex; align-items: center; gap: 12px; font-size: 14px; opacity: .9; margin-bottom: 18px; }
.features .el-icon { font-size: 17px; }
.brand-foot { position: absolute; bottom: 28px; left: 60px; font-size: 12px; opacity: .6; }
.form-panel { flex: 1; display: flex; align-items: center; justify-content: center; padding: 30px; }
.login-box { width: 100%; max-width: 380px; }
.login-box h2 { font-size: 26px; margin: 0 0 6px; }
.sub { color: var(--app-muted); font-size: 14px; margin-bottom: 30px; }
.submit { width: 100%; }
.demo { display: flex; gap: 8px; flex-wrap: wrap; justify-content: center; }
.mobile-logo { display: none; }
@media (max-width: 900px) {
  .brand-panel { display: none; }
  .mobile-logo { display: flex; align-items: center; gap: 10px; color: #2f5bea; font-size: 18px; margin-bottom: 28px; }
  .mobile-logo .el-icon { font-size: 26px; }
}
</style>

