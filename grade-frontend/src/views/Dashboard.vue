<template>
  <div>
    <h2 class="page-title">首页看板</h2>
    <p class="page-subtitle">欢迎回来，{{ realName }}（{{ roleLabel }}） · {{ today }}</p>

    <div class="stat-grid">
      <div v-for="s in stats" :key="s.label" class="stat-card">
        <div class="stat-icon" :style="{ background: s.color }"><el-icon><component :is="s.icon" /></el-icon></div>
        <div><div class="stat-label">{{ s.label }}</div><div class="stat-value">{{ s.value }}</div></div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="page-card">
        <h3 class="page-title">成绩分布</h3>
        <p class="page-subtitle">全部已录入成绩的总评分数段统计</p>
        <EChart :option="distributionOption" />
      </div>
      <div class="page-card">
        <h3 class="page-title">成绩状态占比</h3>
        <p class="page-subtitle">选课记录的录入 / 提交 / 发布进度</p>
        <EChart :option="statusOption" />
      </div>
      <div class="page-card" v-if="!isStudent">
        <h3 class="page-title">各学期平均成绩趋势</h3>
        <p class="page-subtitle">按学期统计已录入成绩的平均总评</p>
        <EChart :option="trendOption" />
      </div>
      <div class="page-card" v-if="isAdmin">
        <h3 class="page-title">各专业平均成绩</h3>
        <p class="page-subtitle">横向对比各专业教学质量</p>
        <EChart :option="majorOption" />
      </div>
    </div>

    <div class="page-card mt16">
      <h3 class="page-title">最新公告</h3>
      <el-timeline v-if="notices.length" style="margin-top:16px">
        <el-timeline-item v-for="n in notices" :key="n.id" :timestamp="n.publishTime" placement="top" type="primary">
          <strong>{{ n.title }}</strong>
          <div class="text-muted" style="font-size:13px;margin-top:4px">{{ n.content }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无公告" :image-size="60" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import EChart from '@/components/EChart.vue'
import { statApi, noticeApi, studentApi, teacherApi } from '@/api'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const realName = computed(() => store.realName)
const roleLabel = computed(() => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' })[store.role])
const isAdmin = computed(() => store.isAdmin)
const isStudent = computed(() => store.isStudent)
const today = new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })

const overview = ref({})
const notices = ref([])
const distribution = ref([])
const statusPie = ref([])
const trend = ref([])
const majorAvg = ref([])
const transcript = ref({})
const teacherClasses = ref([])

const stats = computed(() => {
  const o = overview.value
  if (store.isStudent) {
    const t = transcript.value
    return [
      { label: '平均绩点 GPA', value: t.gpa ?? '-', icon: 'Trophy', color: '#2f5bea' },
      { label: '已修学分', value: t.totalCredit ?? '-', icon: 'Collection', color: '#16a34a' },
      { label: '已发布课程', value: t.courseCount ?? '-', icon: 'Reading', color: '#f59e0b' },
      { label: '不及格门数', value: t.failCount ?? '-', icon: 'Warning', color: '#ef4444' }
    ]
  }
  if (store.isTeacher) {
    return [
      { label: '我的授课班', value: teacherClasses.value.length, icon: 'Tickets', color: '#2f5bea' },
      { label: '待录入教学班', value: teacherClasses.value.filter(c => c.status === '成绩录入中').length, icon: 'EditPen', color: '#f59e0b' },
      { label: '已提交待发布', value: teacherClasses.value.filter(c => c.status === '已提交').length, icon: 'Upload', color: '#16a34a' },
      { label: '全校平均总评', value: o.avgScore ?? '-', icon: 'DataAnalysis', color: '#8b5cf6' }
    ]
  }
  return [
    { label: '在读学生', value: o.studentCount ?? '-', icon: 'User', color: '#2f5bea' },
    { label: '在职教师', value: o.teacherCount ?? '-', icon: 'Avatar', color: '#16a34a' },
    { label: '课程 / 教学班', value: `${o.courseCount ?? 0} / ${o.teachingClassCount ?? 0}`, icon: 'Reading', color: '#f59e0b' },
    { label: '成绩记录', value: o.scoreCount ?? '-', icon: 'Document', color: '#8b5cf6' },
    { label: '待录入成绩', value: o.pendingCount ?? '-', icon: 'EditPen', color: '#ef4444' },
    { label: '全校平均总评', value: o.avgScore ?? '-', icon: 'DataAnalysis', color: '#0891b2' }
  ]
})

const distributionOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: distribution.value.map(i => i.rangeName) },
  yAxis: { type: 'value', name: '人数' },
  series: [{ type: 'bar', data: distribution.value.map(i => i.cnt), barWidth: '48%',
    itemStyle: { color: '#2f5bea', borderRadius: [6, 6, 0, 0] }, label: { show: true, position: 'top' } }]
}))
const statusOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0 },
  series: [{ type: 'pie', radius: ['42%', '68%'], center: ['50%', '44%'],
    data: statusPie.value.map(i => ({ name: i.name, value: i.value })),
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 } }]
}))
const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 45, right: 20, top: 25, bottom: 50 },
  xAxis: { type: 'category', data: trend.value.map(i => i.name), axisLabel: { rotate: 15, fontSize: 10 } },
  yAxis: { type: 'value', min: 0, max: 100 },
  series: [{ type: 'line', smooth: true, data: trend.value.map(i => i.avgScore),
    areaStyle: { color: 'rgba(47,91,234,.12)' }, itemStyle: { color: '#2f5bea' }, label: { show: true } }]
}))
const majorOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 100, right: 40, top: 15, bottom: 30 },
  xAxis: { type: 'value', min: 0, max: 100 },
  yAxis: { type: 'category', data: majorAvg.value.map(i => i.name).reverse(), axisLabel: { fontSize: 11 } },
  series: [{ type: 'bar', data: majorAvg.value.map(i => i.avgScore).reverse(), barWidth: '55%',
    itemStyle: { color: '#6c8bf1', borderRadius: [0, 6, 6, 0] }, label: { show: true, position: 'right' } }]
}))

onMounted(async () => {
  try {
    const jobs = [statApi.overview(), statApi.distribution(), noticeApi.visible()]
    const [o, d, n] = await Promise.all(jobs)
    overview.value = o; distribution.value = d; notices.value = n.slice(0, 3)
  } catch (e) { /* 拦截器已提示 */ }
  if (isAdmin.value) {
    try {
      const [p, t, m] = await Promise.all([statApi.scoreStatus(), statApi.semesterTrend(), statApi.majorAverage()])
      statusPie.value = p; trend.value = t; majorAvg.value = m
    } catch (e) { /* ignore */ }
  }
  if (store.isTeacher) {
    try { trend.value = await statApi.semesterTrend(); teacherClasses.value = await teacherApi.classes() } catch (e) {}
  }
  if (isStudent.value) {
    try { transcript.value = await studentApi.transcript() } catch (e) {}
  }
})
</script>

