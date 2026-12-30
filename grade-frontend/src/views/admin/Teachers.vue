<template>
  <CrudTable title="教师管理" subtitle="维护教师档案，新增教师自动创建工号登录账号" api="/teachers"
    :columns="columns" :fields="fields" search-placeholder="姓名/工号" />
</template>
<script setup>
import CrudTable from '@/components/CrudTable.vue'
const columns = [
  { prop: 'teacherNo', label: '工号', width: 130 },
  { prop: 'name', label: '姓名', width: 110 },
  { prop: 'gender', label: '性别', width: 80 },
  { prop: 'title', label: '职称', width: 110 },
  { prop: 'department', label: '所属单位', minWidth: 165 },
  { prop: 'phone', label: '联系电话', width: 140 },
  { prop: 'status', label: '状态', width: 90, tag: true, tagType: v => v === 1 ? 'success' : 'info', formatter: v => v === 1 ? '在职' : '离职' }
]
const fields = [
  { prop: 'teacherNo', label: '工号', type: 'text', required: true, disabledOnEdit: true },
  { prop: 'name', label: '姓名', type: 'text', required: true },
  { prop: 'gender', label: '性别', type: 'select', options: [{ label: '男', value: '男' }, { label: '女', value: '女' }] },
  { prop: 'title', label: '职称', type: 'select', options: ['教授', '副教授', '讲师', '助教'].map(v => ({ label: v, value: v })) },
  { prop: 'department', label: '所属单位', type: 'text' },
  { prop: 'phone', label: '联系电话', type: 'text' },
  { prop: 'status', label: '在职状态', type: 'switch' }
]
</script>

