<template>
  <CrudTable title="专业管理" subtitle="维护学院、专业代码与学制等基础信息" api="/majors"
    :columns="columns" :fields="fields" search-placeholder="专业名称/代码" />
</template>
<script setup>
import CrudTable from '@/components/CrudTable.vue'
const columns = [
  { prop: 'majorCode', label: '专业代码', width: 130 },
  { prop: 'majorName', label: '专业名称', minWidth: 170 },
  { prop: 'department', label: '所属学院', minWidth: 150 },
  { prop: 'durationYears', label: '学制(年)', width: 100 },
  { prop: 'intro', label: '专业简介', minWidth: 220 }
]
const fields = [
  { prop: 'majorCode', label: '专业代码', type: 'text', required: true, disabledOnEdit: true },
  { prop: 'majorName', label: '专业名称', type: 'text', required: true },
  { prop: 'department', label: '所属学院', type: 'text' },
  { prop: 'durationYears', label: '学制', type: 'number' },
  { prop: 'intro', label: '专业简介', type: 'textarea' }
]
</script>

