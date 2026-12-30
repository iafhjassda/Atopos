<template>
  <div>
    <h2 class="page-title">我的课表</h2>
    <p class="page-subtitle">查看所选教学班的上课时间、地点与任课教师</p>
    <div class="page-card">
      <div class="toolbar">
        <el-select v-model="semesterId" placeholder="全部学期" clearable style="width:240px" @change="load">
          <el-option v-for="s in opt.semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
        </el-select>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="scheduleInfo" label="上课时间" width="140" />
        <el-table-column prop="courseName" label="课程名称" min-width="170" />
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column prop="classCode" label="教学班" width="155" />
        <el-table-column prop="semesterName" label="学期" min-width="185" />
        <el-table-column label="成绩状态" width="100"><template #default="{ row }"><el-tag size="small" :type="row.status === '已发布' ? 'success' : 'info'">{{ row.status }}</el-tag></template></el-table-column>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { studentApi } from '@/api'
import { useOptionsStore } from '@/stores/options'
const opt = useOptionsStore()
const list = ref([]), semesterId = ref(opt.currentSemester?.id || null), loading = ref(false)
async function load() { loading.value = true; try { list.value = await studentApi.timetable({ semesterId: semesterId.value }) } finally { loading.value = false } }
onMounted(async () => { await opt.load(); semesterId.value = opt.currentSemester?.id || null; load() })
</script>
