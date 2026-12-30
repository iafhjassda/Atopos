<template>
  <div>
    <h2 class="page-title">绩点排名</h2>
    <p class="page-subtitle">按已发布成绩的学分加权绩点排序，当前名次：第 {{ result.myRank || '—' }} 名 / 共 {{ result.total || 0 }} 人</p>
    <div class="page-card">
      <div class="toolbar">
        <el-radio-group v-model="scope" @change="load">
          <el-radio-button value="class">班级排名</el-radio-button>
          <el-radio-button value="major">专业排名</el-radio-button>
        </el-radio-group>
      </div>
      <el-table :data="result.list || []" border stripe :row-class-name="rowClass">
        <el-table-column prop="rank" label="名次" width="80"><template #default="{ row }"><el-tag v-if="row.rank <= 3" :type="['danger','warning','success'][row.rank-1]" size="small">第 {{ row.rank }} 名</el-tag><span v-else>{{ row.rank }}</span></template></el-table-column>
        <el-table-column prop="student_no" label="学号" width="140" />
        <el-table-column prop="studentName" label="姓名" width="110" />
        <el-table-column prop="class_name" label="行政班" width="130" />
        <el-table-column prop="major_name" label="专业" min-width="170" />
        <el-table-column prop="gpa" label="GPA" width="90" />
        <el-table-column prop="avgScore" label="平均总评" width="110" />
        <el-table-column prop="totalCredit" label="已修学分" width="100" />
        <el-table-column prop="courseCount" label="课程数" width="90" />
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { studentApi } from '@/api'
const scope = ref('class'), result = ref({})
const rowClass = ({ row }) => row.isMe ? 'me-row' : ''
async function load() { result.value = await studentApi.ranking({ scope: scope.value }) }
onMounted(load)
</script>
<style>
.me-row { background: #eef2fe !important; font-weight: 600; }
</style>

