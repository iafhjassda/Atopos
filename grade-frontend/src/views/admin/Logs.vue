<template>
  <div>
    <h2 class="page-title">操作日志</h2>
    <p class="page-subtitle">记录成绩录入、发布、选课生成等关键业务动作</p>
    <div class="page-card">
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="操作账号" width="160" />
        <el-table-column prop="module" label="业务模块" width="140" />
        <el-table-column prop="operation" label="操作描述" min-width="320" />
        <el-table-column prop="createTime" label="操作时间" width="180" />
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { noticeApi } from '@/api'
const list = ref([])
onMounted(async () => { list.value = await noticeApi.logs() })
</script>
