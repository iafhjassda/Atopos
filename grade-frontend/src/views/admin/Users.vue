<template>
  <CrudTable title="账号管理" subtitle="管理系统登录账号、角色与启用状态，可重置初始口令" api="/users"
    :columns="columns" :fields="fields" :filters="filters" search-placeholder="账号/姓名" action-width="220px">
    <template #row-actions="{ row, reload }">
      <el-popconfirm title="确定将该账号口令重置为初始口令吗？" @confirm="reset(row, reload)">
        <template #reference><el-button link type="warning" size="small">重置口令</el-button></template>
      </el-popconfirm>
    </template>
  </CrudTable>
</template>
<script setup>
import { ElMessage } from 'element-plus'
import { post } from '@/api'
import CrudTable from '@/components/CrudTable.vue'
const columns = [
  { prop: 'username', label: '登录账号', width: 145 },
  { prop: 'realName', label: '姓名', width: 120 },
  { prop: 'role', label: '角色', width: 110, tag: true,
    tagType: v => ({ ADMIN: 'danger', TEACHER: 'primary', STUDENT: 'success' })[v],
    formatter: v => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' })[v] || v },
  { prop: 'status', label: '状态', width: 90, tag: true, tagType: v => v === 1 ? 'success' : 'info', formatter: v => v === 1 ? '启用' : '停用' },
  { prop: 'phone', label: '联系电话', width: 140 },
  { prop: 'email', label: '邮箱', minWidth: 200 },
  { prop: 'lastLoginTime', label: '最后登录', width: 170 }
]
const fields = [
  { prop: 'username', label: '登录账号', type: 'text', required: true, disabledOnEdit: true },
  { prop: 'realName', label: '姓名', type: 'text', required: true },
  { prop: 'role', label: '角色', type: 'select', required: true,
    options: [{ label: '管理员', value: 'ADMIN' }, { label: '教师', value: 'TEACHER' }, { label: '学生', value: 'STUDENT' }] },
  { prop: 'phone', label: '联系电话', type: 'text' },
  { prop: 'email', label: '邮箱', type: 'text' },
  { prop: 'status', label: '启用状态', type: 'switch' }
]
const filters = [{ prop: 'role', label: '全部角色', options: [
  { label: '管理员', value: 'ADMIN' }, { label: '教师', value: 'TEACHER' }, { label: '学生', value: 'STUDENT' }] }]
async function reset(row, reload) {
  await post(`/users/${row.id}/reset-password`)
  ElMessage.success('已重置为初始口令 grade')
  reload()
}
</script>
