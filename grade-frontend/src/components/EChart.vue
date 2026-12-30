<template>
  <div ref="dom" :style="{ height: height, width: '100%' }"></div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, watch, ref } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  option: { type: Object, required: true },
  height: { type: String, default: '300px' }
})
const dom = ref(null)
let chart = null
let observer = null

onMounted(() => {
  chart = echarts.init(dom.value)
  chart.setOption(props.option)
  observer = new ResizeObserver(() => chart && chart.resize())
  observer.observe(dom.value)
})
watch(() => props.option, val => chart && chart.setOption(val, true), { deep: true })
onBeforeUnmount(() => {
  observer && observer.disconnect()
  chart && chart.dispose()
})
</script>

