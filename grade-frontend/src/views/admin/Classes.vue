<template>
  <CrudTable title="班级管理" subtitle="按专业与年级维护行政班级信息" api="/classes"
    :columns="columns" :fields="fields" :filters="filters" search-placeholder="班级名称/代码" />
</template>
<script setup>
import { computed } from 'vue'
import CrudTable from '@/components/CrudTable.vue'
import { useOptionsStore } from '@/stores/options'
const opt = useOptionsStore()
const majorOptions = computed(() => opt.majors.map(m => ({ label: m.majorName, value: m.id })))
const columns = [
  { prop: 'classCode', label: '班级代码', width: 130 },
  { prop: 'className', label: '班级名称', width: 130 },
  { prop: 'majorName', label: '所属专业', minWidth: 170 },
  { prop: 'grade', label: '年级', width: 100 },
  { prop: 'headTeacher', label: '辅导员', width: 120 },
  { prop: 'createTime', label: '创建时间', width: 170 }
]
const fields = [
  { prop: 'classCode', label: '班级代码', type: 'text', required: true, disabledOnEdit: true },
  { prop: 'className', label: '班级名称', type: 'text', required: true },
  { prop: 'majorId', label: '所属专业', type: 'select', options: majorOptions, required: true },
  { prop: 'grade', label: '年级', type: 'text', required: true },
  { prop: 'headTeacher', label: '辅导员', type: 'text' }
]
const filters = [{ prop: 'majorId', label: '全部专业', options: majorOptions }]
</script>

