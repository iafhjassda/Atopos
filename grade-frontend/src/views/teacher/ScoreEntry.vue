<template>
  <div>
    <h2 class="page-title">成绩录入</h2>
    <p class="page-subtitle">总评成绩 = 平时成绩 × 30% + 期末成绩 × 70%，系统自动换算绩点与等级</p>
    <div class="page-card">
      <div class="toolbar">
        <el-select v-model="tcId" placeholder="选择教学班" filterable style="width:300px" @change="reload">
          <el-option v-for="c in classes" :key="c.id" :label="`${c.classCode} · ${c.courseName}（${c.status}）`" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width:140px" @change="reload">
          <el-option v-for="s in ['未录入','已录入','已提交','已发布']" :key="s" :label="s" :value="s" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="姓名/学号" clearable style="width:180px" @keyup.enter="reload" @clear="reload" />
        <el-button type="primary" @click="reload">查询</el-button>
        <div class="spacer"></div>
        <el-button type="primary" :icon="Check" :loading="saving" :disabled="!tcId || allLocked" @click="save">批量保存</el-button>
        <el-button type="success" :icon="Upload" :disabled="!tcId || allLocked" @click="submit">提交成绩</el-button>
      </div>
      <el-alert v-if="allLocked && tcId" type="info" :closable="false" show-icon style="margin-bottom:14px"
        title="该教学班成绩已提交或已发布，如需修改请联系管理员退回。" />
      <el-table :data="list" border stripe v-loading="loading" size="small">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="行政班" width="120" />
        <el-table-column label="平时成绩" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.usualScore" :min="0" :max="100" :precision="1" :step="1" size="small" controls-position="right" style="width:110px" :disabled="locked(row)" />
          </template>
        </el-table-column>
        <el-table-column label="期末成绩" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.examScore" :min="0" :max="100" :precision="1" :step="1" size="small" controls-position="right" style="width:110px" :disabled="locked(row)" />
          </template>
        </el-table-column>
        <el-table-column label="总评(预览)" width="110"><template #default="{ row }"><strong>{{ preview(row) }}</strong></template></el-table-column>
        <el-table-column label="状态" width="95"><template #default="{ row }"><el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag></template></el-table-column>
        <el-table-column label="备注" min-width="150"><template #default="{ row }">
          <el-input v-model="row.remark" size="small" placeholder="选填" :disabled="locked(row)" />
        </template></el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px">
        <el-pagination background layout="total, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" :page-size="query.pageSize" @current-change="load" />
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Upload } from '@element-plus/icons-vue'
import { teacherApi, tcApi } from '@/api'

const route = useRoute()
const classes = ref([]), list = ref([]), total = ref(0), loading = ref(false), saving = ref(false)
const tcId = ref(Number(route.query.tcId) || null)
const query = reactive({ status: '', keyword: '', pageNum: 1, pageSize: 20 })
const allLocked = computed(() => {
  const c = classes.value.find(x => x.id === tcId.value)
  return c ? c.status === '已提交' || c.status === '已发布' : false
})
const locked = row => row.status === '已提交' || row.status === '已发布' || allLocked.value
const statusType = s => ({ '未录入': 'info', '已录入': 'warning', '已提交': 'primary', '已发布': 'success' })[s] || 'info'
const preview = row => (row.usualScore == null || row.examScore == null) ? '—' : (Math.round((row.usualScore * 0.3 + row.examScore * 0.7) * 10) / 10).toFixed(1)

async function load() {
  if (!tcId.value) return
  loading.value = true
  try { const d = await teacherApi.scores({ teachingClassId: tcId.value, ...query }); list.value = d.list; total.value = d.total }
  finally { loading.value = false }
}
function reload() { query.pageNum = 1; load() }
async function save() {
  const items = list.value.filter(r => !locked(r) && r.usualScore != null && r.examScore != null)
    .map(r => ({ scoreId: r.id, usualScore: r.usualScore, examScore: r.examScore, remark: r.remark || null }))
  if (!items.length) return ElMessage.warning('没有可保存的成绩')
  saving.value = true
  try { const n = await teacherApi.saveScores({ items }); ElMessage.success(`成功保存 ${n} 条成绩`); load() }
  finally { saving.value = false }
}
async function submit() {
  await ElMessageBox.confirm('提交后成绩将锁定，需管理员退回才能修改，确定提交？', '提示', { type: 'warning' })
  const n = await teacherApi.submit(tcId.value)
  ElMessage.success(`已提交 ${n} 条成绩`)
  classes.value = await teacherApi.classes()
  load()
}
watch(tcId, load)
onMounted(async () => {
  classes.value = await teacherApi.classes()
  if (!tcId.value && classes.value.length) tcId.value = classes.value[0].id
  load()
})
</script>

