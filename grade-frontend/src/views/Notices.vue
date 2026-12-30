<template>
  <div>
    <h2 class="page-title">公告通知</h2>
    <p class="page-subtitle">面向当前角色可见的系统公告</p>
    <div class="page-card">
      <el-timeline v-if="list.length">
        <el-timeline-item v-for="n in list" :key="n.id" :timestamp="n.publishTime" placement="top" type="primary">
          <strong>{{ n.title }}</strong>
          <el-tag size="small" effect="plain" style="margin-left:8px">{{ n.targetRole }}</el-tag>
          <div style="font-size:13px;line-height:1.8;margin-top:6px" class="text-muted">{{ n.content }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无公告" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { noticeApi } from '@/api'
const list = ref([])
onMounted(async () => { list.value = await noticeApi.visible() })
</script>
