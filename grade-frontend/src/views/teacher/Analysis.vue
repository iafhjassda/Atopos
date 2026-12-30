<template>
  <div>
    <h2 class="page-title">成绩分析</h2>
    <p class="page-subtitle">查看所授教学班的成绩分布、录入进度与学期趋势</p>
    <div class="toolbar">
      <el-select v-model="tcId" placeholder="选择教学班" filterable style="width:320px" @change="load">
        <el-option v-for="c in classes" :key="c.id" :label="`${c.classCode} · ${c.courseName}`" :value="c.id" />
      </el-select>
    </div>
    <div class="stat-grid" v-if="statusList.length">
      <div v-for="s in statusList" :key="s.status" class="stat-card">
        <div class="stat-icon" style="background:#2f5bea"><el-icon><Document /></el-icon></div>
        <div><div class="stat-label">{{ s.status }}</div><div class="stat-value">{{ s.cnt }}</div></div>
      </div>
    </div>
    <div class="chart-grid">
      <div class="page-card"><h3 class="page-title">本班成绩分布</h3><p class="page-subtitle">按总评成绩分数段统计</p><EChart :option="distOption" /></div>
      <div class="page-card"><h3 class="page-title">全校学期均分趋势</h3><p class="page-subtitle">用于横向对比本班水平</p><EChart :option="trendOption" /></div>
    </div>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import EChart from '@/components/EChart.vue'
import { teacherApi, tcApi } from '@/api'
const route = useRoute()
const classes = ref([]), tcId = ref(Number(route.query.tcId) || null)
const dist = ref([]), trend = ref([]), statusList = ref([])
const distOption = computed(() => ({ tooltip: { trigger: 'axis' }, grid: { left: 45, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: dist.value.map(i => i.rangeName) }, yAxis: { type: 'value' },
  series: [{ type: 'bar', data: dist.value.map(i => i.cnt), barWidth: '50%', itemStyle: { color: '#2f5bea', borderRadius: [6,6,0,0] }, label: { show: true, position: 'top' } }] }))
const trendOption = computed(() => ({ tooltip: { trigger: 'axis' }, grid: { left: 45, right: 25, top: 25, bottom: 55 },
  xAxis: { type: 'category', data: trend.value.map(i => i.name), axisLabel: { rotate: 15, fontSize: 10 } }, yAxis: { type: 'value', min: 0, max: 100 },
  series: [{ type: 'line', smooth: true, data: trend.value.map(i => i.avgScore), areaStyle: { color: 'rgba(47,91,234,.12)' }, itemStyle: { color: '#16a34a' }, label: { show: true } }] }))
async function load() {
  if (!tcId.value) return
  const [a, s] = await Promise.all([teacherApi.analysis(tcId.value), tcApi.status(tcId.value)])
  dist.value = a.distribution; trend.value = a.semesterTrend; statusList.value = s.statusList
}
onMounted(async () => {
  classes.value = await teacherApi.classes()
  if (!tcId.value && classes.value.length) tcId.value = classes.value[0].id
  load()
})
</script>

