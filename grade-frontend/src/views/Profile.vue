<template>
  <div>
    <h2 class="page-title">个人中心</h2>
    <p class="page-subtitle">查看账号信息并修改登录口令</p>
    <div class="page-card" style="max-width:560px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="登录账号">{{ user?.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ user?.realName }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
        <el-descriptions-item label="关联业务ID">{{ user?.relatedId ?? '—' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider />
      <h3 class="page-title">修改口令</h3>
      <el-form :model="form" label-width="90px" style="max-width:420px;margin-top:16px">
        <el-form-item label="原口令"><el-input v-model="form.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新口令"><el-input v-model="form.newPassword" type="password" show-password /></el-form-item>
        <el-form-item><el-button type="primary" @click="submit">保存修改</el-button></el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const user = computed(() => store.user)
const roleLabel = computed(() => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' })[store.role])
const form = reactive({ oldPassword: '', newPassword: '' })

async function submit() {
  if (!form.oldPassword || !form.newPassword) return ElMessage.warning('请填写完整')
  await authApi.password(form)
  ElMessage.success('口令修改成功，请牢记新口令')
  form.oldPassword = ''; form.newPassword = ''
}
</script>

