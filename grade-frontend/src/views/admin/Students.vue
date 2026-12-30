<template>
  <CrudTable title="学生管理" subtitle="维护学籍信息，新增学生时自动创建同号登录账号" api="/students"
    :columns="columns" :fields="fields" :filters="filters" search-placeholder="姓名/学号" dialog-width="620px" />
</template>
<script setup>
import { computed } from 'vue'
import { useOptionsStore } from '@/stores/options'
import CrudTable from '@/components/CrudTable.vue'
const opt = useOptionsStore()
const classOptions = computed(() => opt.classes.map(c => ({ label: c.className, value: c.id })))
const majorOptions = computed(() => opt.majors.map(m => ({ label: m.majorName, value: m.id })))
const columns = [
  { prop: 'studentNo', label: '学号', width: 135 },
  { prop: 'name', label: '姓名', width: 100 },
  { prop: 'gender', label: '性别', width: 70 },
  { prop: 'className', label: '行政班', width: 120 },
  { prop: 'majorName', label: '专业', minWidth: 165 },
  { prop: 'grade', label: '年级', width: 90 },
  { prop: 'phone', label: '联系电话', width: 130 },
  { prop: 'status', label: '学籍状态', width: 100, tag: true, tagType: v => v === 1 ? 'success' : 'info', formatter: v => v === 1 ? '在读' : '非在读' }
]
const fields = [
  { prop: 'studentNo', label: '学号', type: 'text', required: true, disabledOnEdit: true },
  { prop: 'name', label: '姓名', type: 'text', required: true },
  { prop: 'gender', label: '性别', type: 'select', options: [{ label: '男', value: '男' }, { label: '女', value: '女' }] },
  { prop: 'birthDate', label: '出生日期', type: 'date' },
  { prop: 'classId', label: '行政班', type: 'select', options: classOptions, required: true },
  { prop: 'majorId', label: '专业', type: 'select', options: majorOptions },
  { prop: 'grade', label: '年级', type: 'text' },
  { prop: 'phone', label: '联系电话', type: 'text' },
  { prop: 'enrollDate', label: '入学日期', type: 'date' },
  { prop: 'status', label: '学籍状态', type: 'switch' }
]
const filters = [
  { prop: 'classId', label: '全部班级', options: classOptions },
  { prop: 'majorId', label: '全部专业', options: majorOptions },
  { prop: 'status', label: '全部状态', options: [{ label: '在读', value: 1 }, { label: '非在读', value: 0 }] }
]
</script>

