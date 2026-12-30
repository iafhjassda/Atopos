<template>
  <div>
    <h2 class="page-title">我的授课班</h2>
    <p class="page-subtitle">查看本学期及历史学期承担的教学班与成绩录入进度</p>
    <div class="stat-grid" style="margin-bottom:16px">
      <div class="stat-card"><div class="stat-icon" style="background:#2f5bea"><el-icon><Tickets /></el-icon></div><div><div class="stat-label">授课班总数</div><div class="stat-value">{{ list.length }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background:#f59e0b"><el-icon><EditPen /></el-icon></div><div><div class="stat-label">成绩录入中</div><div class="stat-value">{{ list.filter(c => c.status === '成绩录入中').length }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background:#16a34a"><el-icon><Upload /></el-icon></div><div><div class="stat-label">已提交待发布</div><div class="stat-value">{{ list.filter(c => c.status === '已提交').length }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background:#0891b2"><el-icon><CircleCheck /></el-icon></div><div><div class="stat-label">已发布</div><div class="stat-value">{{ list.filter(c => c.status === '已发布').length }}</div></div></div>
    </div>
    <div class="page-card">
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="classCode" label="教学班编号" width="155" />
        <el-table-column prop="courseName" label="课程" min-width="165" />
        <el-table-column prop="semesterName" label="学期" min-width="190" />
        <el-table-column prop="credit" label="学分" width="80" />
        <el-table-column label="选课人数" width="100"><template #default="{ row }">{{ row.selectedCount }} / {{ row.capacity }}</template></el-table-column>
        <el-table-column prop="classroom" label="上课地点" width="130" />
        <el-table-column prop="scheduleInfo" label="上课时间" width="130" />
        <el-table-column label="状态" width="110"><template #default="{ row }"><el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="150" fixed="right"><template #default="{ row }">
          <el-button link type="primary" size="small" @click="goEntry(row)">录入成绩</el-button>
          <el-button link type="success" size="small" @click="goAnalysis(row)">成绩分析</el-button>
        </template></el-table-column>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { teacherApi } from '@/api'
const router = useRouter()
const list = ref([]), loading = ref(false)
const statusType = s => ({ '成绩录入中': 'warning', '已提交': 'primary', '已发布': 'success' })[s] || 'info'
const goEntry = row => router.push({ path: '/teacher/scores', query: { tcId: row.id } })
const goAnalysis = row => router.push({ path: '/teacher/analysis', query: { tcId: row.id } })
onMounted(async () => { loading.value = true; try { list.value = await teacherApi.classes() } finally { loading.value = false } })
</script>

