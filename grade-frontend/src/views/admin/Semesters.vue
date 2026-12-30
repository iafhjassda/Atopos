<template>
  <CrudTable title="学期管理" subtitle="维护学年学期与当前学期标记" api="/semesters"
    :columns="columns" :fields="fields" :paged="false" search-placeholder="" />
</template>
<script setup>
import CrudTable from '@/components/CrudTable.vue'
const columns = [
  { prop: 'semesterName', label: '学期名称', minWidth: 220 },
  { prop: 'startDate', label: '开始日期', width: 140 },
  { prop: 'endDate', label: '结束日期', width: 140 },
  { prop: 'isCurrent', label: '当前学期', width: 110, tag: true, tagType: v => v === 1 ? 'success' : 'info', formatter: v => v === 1 ? '是' : '否' }
]
const fields = [
  { prop: 'semesterName', label: '学期名称', type: 'text', required: true },
  { prop: 'startDate', label: '开始日期', type: 'date' },
  { prop: 'endDate', label: '结束日期', type: 'date' },
  { prop: 'isCurrent', label: '设为当前学期', type: 'switch' }
]
</script>

