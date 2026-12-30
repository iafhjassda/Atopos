<template>
  <div>
    <h2 class="page-title">我的成绩单</h2>
    <p class="page-subtitle">已发布课程汇总，GPA 按学分加权计算</p>
    <div class="stat-grid" style="margin-bottom:16px">
      <div class="stat-card"><div class="stat-icon" style="background:#2f5bea"><el-icon><Trophy /></el-icon></div><div><div class="stat-label">平均绩点 GPA</div><div class="stat-value">{{ data.gpa ?? '—' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background:#16a34a"><el-icon><Collection /></el-icon></div><div><div class="stat-label">已获学分</div><div class="stat-value">{{ data.totalCredit ?? '—' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background:#f59e0b"><el-icon><DataAnalysis /></el-icon></div><div><div class="stat-label">平均总评</div><div class="stat-value">{{ data.avgScore ?? '—' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background:#ef4444"><el-icon><Warning /></el-icon></div><div><div class="stat-label">不及格门数</div><div class="stat-value">{{ data.failCount ?? '—' }}</div></div></div>
    </div>
    <div class="page-card">
      <div class="toolbar"><div class="spacer"></div><el-button :icon="Printer" @click="print">打印成绩单</el-button></div>
      <h3 style="margin:0 0 12px">学生：{{ data.student?.name }}（{{ data.student?.studentNo }}）</h3>
      <el-table :data="data.list || []" border stripe size="small" sum-text="合计" :summary-method="summary">
        <el-table-column prop="semesterName" label="学期" min-width="185" />
        <el-table-column prop="courseCode" label="课程代码" width="115" />
        <el-table-column prop="courseName" label="课程名称" min-width="160" />
        <el-table-column prop="courseType" label="性质" width="80" />
        <el-table-column prop="credit" label="学分" width="75" />
        <el-table-column prop="totalScore" label="总评" width="80" />
        <el-table-column prop="gradePoint" label="绩点" width="75" />
        <el-table-column prop="levelName" label="等级" width="85" />
        <el-table-column prop="retake" label="重修" width="75"><template #default="{ row }">{{ row.retake ? '是' : '否' }}</template></el-table-column>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { Printer } from '@element-plus/icons-vue'
import { studentApi } from '@/api'
const data = ref({})
const summary = ({ columns }) => columns.map((c, i) => i === 0 ? '合计' : (c.property === 'credit' ? data.value.totalCredit : ''))
const print = () => window.print()
onMounted(async () => { data.value = await studentApi.transcript() })
</script>

