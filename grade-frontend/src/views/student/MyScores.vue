<template>
  <div>
    <h2 class="page-title">我的成绩</h2>
    <p class="page-subtitle">仅展示已发布的成绩记录，按学期筛选查看</p>
    <div class="page-card">
      <div class="toolbar">
        <el-select v-model="semesterId" placeholder="全部学期" clearable style="width:240px" @change="reload">
          <el-option v-for="s in opt.semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
        </el-select>
      </div>
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="semesterName" label="学期" min-width="190" />
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="165" />
        <el-table-column prop="courseType" label="性质" width="90" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column prop="usualScore" label="平时" width="80" />
        <el-table-column prop="examScore" label="期末" width="80" />
        <el-table-column label="总评" width="90"><template #default="{ row }"><strong :style="{ color: row.totalScore < 60 ? '#ef4444' : '#1f2937' }">{{ row.totalScore }}</strong></template></el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="80" />
        <el-table-column label="等级" width="90"><template #default="{ row }"><el-tag :type="levelType(row.levelName)" size="small">{{ row.levelName }}</el-tag></template></el-table-column>
        <el-table-column prop="teacherName" label="任课教师" width="110" />
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px">
        <el-pagination background layout="total, prev, pager, next" :total="total"
          v-model:current-page="pageNum" :page-size="pageSize" @current-change="load" />
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { studentApi } from '@/api'
import { useOptionsStore } from '@/stores/options'
const opt = useOptionsStore()
const list = ref([]), total = ref(0), loading = ref(false)
const semesterId = ref(null), pageNum = ref(1), pageSize = 10
const levelType = v => ({ '优秀': 'success', '良好': 'primary', '中等': 'warning', '及格': 'info', '不及格': 'danger' })[v] || 'info'
async function load() {
  loading.value = true
  try { const d = await studentApi.scores({ semesterId: semesterId.value, pageNum: pageNum.value, pageSize: pageSize.value }); list.value = d.list; total.value = d.total }
  finally { loading.value = false }
}
function reload() { pageNum.value = 1; load() }
onMounted(async () => { await opt.load(); load() })
</script>

