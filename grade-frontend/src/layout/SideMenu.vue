<template>
  <el-menu
    :default-active="$route.path"
    :collapse="collapse"
    :collapse-transition="false"
    router
    class="side-menu"
    background-color="#ffffff"
    text-color="#4b5563"
    active-text-color="#2f5bea"
  >
    <el-menu-item index="/dashboard">
      <el-icon><HomeFilled /></el-icon><template #title>首页看板</template>
    </el-menu-item>
    <el-sub-menu v-for="group in groups" :key="group.key" :index="group.key">
      <template #title>
        <el-icon><component :is="group.icon" /></el-icon><span>{{ group.title }}</span>
      </template>
      <el-menu-item v-for="item in group.items" :key="item.path" :index="'/' + item.path">
        <el-icon><component :is="item.meta.icon" /></el-icon>
        <template #title>{{ item.meta.title }}</template>
      </el-menu-item>
    </el-sub-menu>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { visibleRoutes } from '@/router'

defineProps({ collapse: Boolean })

const groups = computed(() => {
  const all = visibleRoutes().filter(r => r.path !== 'dashboard')
  const defs = [
    { key: 'admin', title: '教务管理', icon: 'Management', prefix: 'admin/' },
    { key: 'teacher', title: '教学工作台', icon: 'EditPen', prefix: 'teacher/' },
    { key: 'student', title: '我的学业', icon: 'User', prefix: 'student/' }
  ]
  return defs.map(d => ({ ...d, items: all.filter(r => r.path.startsWith(d.prefix)) }))
           .filter(g => g.items.length)
})
</script>

<style scoped>
.side-menu { border-right: none; }
.side-menu:not(.el-menu--collapse) { width: 220px; }
.el-menu-item.is-active { background: #eef2fe !important; font-weight: 600; }
</style>

