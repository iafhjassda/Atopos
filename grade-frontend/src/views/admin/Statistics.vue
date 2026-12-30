<template>
  <div>
    <h2 class="page-title">统计分析</h2>
    <p class="page-subtitle">成绩分布、专业对比、学期趋势与绩点排行榜</p>
    <div class="toolbar">
      <el-select v-model="semesterId" placeholder="全部学期" clearable style="width:230px" @change="load">
        <el-option v-for="s in opt.semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
      </el-select>
    </div>
    <div class="chart-grid">
      <div class="page-card"><h3 class="page-title">成绩分数段分布</h3><p class="page-subtitle">按总评成绩统计人数</p><EChart :option="distOption" /></div>
      <div class="page-card"><h3 class="page-title">各专业平均成绩</h3><p class="page-subtitle">按学生所属专业汇总</p><EChart :option="majorOption" /></div>
      <div class="page-card"><h3 class="page-title">学期平均成绩趋势</h3><p class="page-subtitle">各学期已录入成绩均值</p><EChart :option="trendOption" /></div>
      <div class="page-card"><h3 class="page-title">成绩记录状态占比</h3><p class="page-subtitle">录入与发布进度</p><EChart :option="pieOption" /></div>
    </div>
    <div class="page-card mt16">
      <h3 class="page-title">绩点排行榜 TOP 20</h3>
      <el-table :data="ranking" border stripe size="small" class="mt16">
        <el-table-column label="排名" width="70"><template #default="{ $index }">{{ $index + 1 }}</template></el-table-column>
        <el-table-column prop="student_no" label="学号" width="140" />
        <el-table-column prop="studentName" label="姓名" width="110" />
        <el-table-column prop="class_name" label="行政班" width="130" />
        <el-table-column prop="major_name" label="专业" min-width="170" />
        <el-table-column prop="gpa" label="GPA" width="90" />
        <el-table-column prop="avgScore" label="平均总评" width="110" />
        <el-table-column prop="courseCount" label="课程数" width="90" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import EChart from '@/components/EChart.vue'
import { statApi } from '@/api'
import { useOptionsStore } from '@/stores/options'
const opt = useOptionsStore()
const semesterId = ref(null)
const dist = ref([]), majors = ref([]), trend = ref([]), pie = ref([]), ranking = ref([])

const distOption = computed(() => ({ tooltip: { trigger: 'axis' }, grid: { left: 45, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: dist.value.map(i => i.rangeName) }, yAxis: { type: 'value' },
  series: [{ type: 'bar', data: dist.value.map(i => i.cnt), barWidth: '50%', itemStyle: { color: '#2f5bea', borderRadius: [6,6,0,0] }, label: { show: true, position: 'top' } }] }))
const majorOption = computed(() => ({ tooltip: { trigger: 'axis' }, grid: { left: 100, right: 45, top: 20, bottom: 30 },
  xAxis: { type: 'value', min: 0, max: 100 }, yAxis: { type: 'category', data: majors.value.map(i => i.name).reverse(), axisLabel: { fontSize: 11 } },
  series: [{ type: 'bar', data: majors.value.map(i => i.avgScore).reverse(), barWidth: '55%', itemStyle: { color: '#6c8bf1', borderRadius: [0,6,6,0] }, label: { show: true, position: 'right' } }] }))
const trendOption = computed(() => ({ tooltip: { trigger: 'axis' }, grid: { left: 45, right: 25, top: 25, bottom: 55 },
  xAxis: { type: 'category', data: trend.value.map(i => i.name), axisLabel: { rotate: 15, fontSize: 10 } }, yAxis: { type: 'value', min: 0, max: 100 },
  series: [{ type: 'line', smooth: true, data: trend.value.map(i => i.avgScore), areaStyle: { color: 'rgba(47,91,234,.12)' }, itemStyle: { color: '#2f5bea' }, label: { show: true } }] }))
const pieOption = computed(() => ({ tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' }, legend: { bottom: 0 },
  series: [{ type: 'pie', radius: ['40%','66%'], center: ['50%','43%'], data: pie.value.map(i => ({ name: i.name, value: i.value })) }] }))

async function load() {
  const [d, m, p, r] = await Promise.all([
    statApi.distribution({ semesterId: semesterId.value }),
    statApi.majorAverage({ semesterId: semesterId.value }),
    statApi.scoreStatus(), statApi.ranking({ limit: 20 })
  ])
  dist.value = d; majors.value = m; pie.value = p; ranking.value = r
}
onMounted(async () => { await opt.load(); trend.value = await statApi.semesterTrend(); load() })
</script>

