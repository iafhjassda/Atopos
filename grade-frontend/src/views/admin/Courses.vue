<template>
  <CrudTable title="课程管理" subtitle="维护课程代码、学分、课程性质与学时" api="/courses"
    :columns="columns" :fields="fields" :filters="filters" search-placeholder="课程名称/代码" dialog-width="600px" />
</template>
<script setup>
import { computed } from 'vue'
import { useOptionsStore } from '@/stores/options'
import CrudTable from '@/components/CrudTable.vue'
const opt = useOptionsStore()
const majorOptions = computed(() => opt.majors.map(m => ({ label: m.majorName, value: m.id })))
const typeOptions = computed(() => opt.courseTypes.map(v => ({ label: v, value: v })))
const columns = [
  { prop: 'courseCode', label: '课程代码', width: 120 },
  { prop: 'courseName', label: '课程名称', minWidth: 165 },
  { prop: 'credit', label: '学分', width: 80 },
  { prop: 'courseType', label: '课程性质', width: 100, tag: true, tagType: 'primary' },
  { prop: 'totalHours', label: '总学时', width: 90 },
  { prop: 'theoryHours', label: '理论学时', width: 100 },
  { prop: 'practiceHours', label: '实践学时', width: 100 },
  { prop: 'majorName', label: '开课专业', minWidth: 165 }
]
const fields = [
  { prop: 'courseCode', label: '课程代码', type: 'text', required: true, disabledOnEdit: true },
  { prop: 'courseName', label: '课程名称', type: 'text', required: true },
  { prop: 'credit', label: '学分', type: 'number', required: true },
  { prop: 'courseType', label: '课程性质', type: 'select', options: typeOptions, required: true },
  { prop: 'totalHours', label: '总学时', type: 'number' },
  { prop: 'theoryHours', label: '理论学时', type: 'number' },
  { prop: 'practiceHours', label: '实践学时', type: 'number' },
  { prop: 'majorId', label: '开课专业', type: 'select', options: majorOptions },
  { prop: 'intro', label: '课程简介', type: 'textarea' }
]
const filters = [
  { prop: 'courseType', label: '全部性质', options: typeOptions },
  { prop: 'majorId', label: '全部专业', options: majorOptions }
]
</script>

