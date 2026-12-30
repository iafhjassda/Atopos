<template>
  <div>
    <h2 class="page-title">开课排课管理</h2>
    <p class="page-subtitle">创建教学班、批量生成选课名单、发布或退回成绩</p>
    <div class="page-card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="教学班编号/课程名" clearable style="width:210px" :prefix-icon="Search" @keyup.enter="reload" @clear="reload" />
        <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width:210px" @change="reload">
          <el-option v-for="s in opt.semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width:140px" @change="reload">
          <el-option v-for="s in opt.classStatus" :key="s" :label="s" :value="s" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
        <div class="spacer"></div>
        <el-button type="primary" :icon="Plus" @click="openAdd">新建教学班</el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="classCode" label="教学班编号" width="155" />
        <el-table-column prop="courseName" label="课程" min-width="165" show-overflow-tooltip />
        <el-table-column prop="semesterName" label="学期" min-width="190" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="任课教师" width="110" />
        <el-table-column label="选课人数" width="100">
          <template #default="{ row }">{{ row.selectedCount }} / {{ row.capacity }}</template>
        </el-table-column>
        <el-table-column prop="classroom" label="上课地点" width="130" />
        <el-table-column prop="scheduleInfo" label="上课时间" width="130" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="290" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="openGenerate(row)">生成选课</el-button>
            <el-button link type="success" size="small" @click="doAction('publish', row)">发布</el-button>
            <el-button link type="warning" size="small" @click="doAction('return', row)">退回</el-button>
            <el-popconfirm title="删除教学班将同时删除其成绩记录，确定吗？" @confirm="remove(row)">
              <template #reference><el-button link type="danger" size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="display:flex;justify-content:flex-end;margin-top:16px">
        <el-pagination background layout="total, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" :page-size="query.pageSize" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑教学班' : '新建教学班'" width="600px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="教学班编号"><el-input v-model="form.classCode" placeholder="如 2-CS1001-01" /></el-form-item>
        <el-form-item label="学期"><el-select v-model="form.semesterId" style="width:100%"><el-option v-for="s in opt.semesters" :key="s.id" :label="s.semesterName" :value="s.id" /></el-select></el-form-item>
        <el-form-item label="课程"><el-select v-model="form.courseId" filterable style="width:100%"><el-option v-for="c in opt.courses" :key="c.id" :label="`${c.courseCode} ${c.courseName}`" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="任课教师"><el-select v-model="form.teacherId" filterable style="width:100%"><el-option v-for="t in opt.teachers" :key="t.id" :label="`${t.teacherNo} ${t.name}`" :value="t.id" /></el-select></el-form-item>
        <el-form-item label="容量"><el-input-number v-model="form.capacity" :min="1" :max="300" /></el-form-item>
        <el-form-item label="上课地点"><el-input v-model="form.classroom" /></el-form-item>
        <el-form-item label="上课时间"><el-input v-model="form.scheduleInfo" placeholder="如 周一 1-2节" /></el-form-item>
        <el-form-item label="考试日期"><el-date-picker v-model="form.examDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="genDialog" title="批量生成选课名单" width="440px">
      <p class="text-muted" style="font-size:13px;margin-top:0">选择行政班后，系统将为该班全部在读学生生成待录入的成绩记录（已存在的自动跳过）。</p>
      <el-select v-model="genClassId" placeholder="请选择行政班" filterable style="width:100%">
        <el-option v-for="c in opt.classes" :key="c.id" :label="`${c.classCode} ${c.className}`" :value="c.id" />
      </el-select>
      <template #footer><el-button @click="genDialog = false">取消</el-button><el-button type="primary" @click="generate">生成</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { tcApi } from '@/api'
import { useOptionsStore } from '@/stores/options'

const opt = useOptionsStore()
const list = ref([]); const total = ref(0); const loading = ref(false)
const dialog = ref(false); const genDialog = ref(false); const genClassId = ref(null); const genTcId = ref(null)
const form = reactive({})
const query = reactive({ keyword: '', semesterId: null, status: '', pageNum: 1, pageSize: 10 })

const statusType = s => ({ '成绩录入中': 'warning', '已提交': 'primary', '已发布': 'success' })[s] || 'info'

async function load() {
  loading.value = true
  try { const d = await tcApi.page(query); list.value = d.list; total.value = d.total }
  finally { loading.value = false }
}
function reload() { query.pageNum = 1; load() }
function openAdd() { Object.keys(form).forEach(k => delete form[k]); form.capacity = 40; dialog.value = true }
function openEdit(row) { Object.keys(form).forEach(k => delete form[k]); Object.assign(form, { ...row }); dialog.value = true }
async function save() {
  if (!form.classCode || !form.semesterId || !form.courseId || !form.teacherId) return ElMessage.warning('请填写必填项')
  await tcApi.save({ ...form })
  ElMessage.success('保存成功'); dialog.value = false; load()
}
async function remove(row) { await tcApi.remove(row.id); ElMessage.success('删除成功'); load() }
function openGenerate(row) { genTcId.value = row.id; genClassId.value = null; genDialog.value = true }
async function generate() {
  if (!genClassId.value) return ElMessage.warning('请选择行政班')
  const n = await tcApi.generate(genTcId.value, genClassId.value)
  ElMessage.success(`成功生成 ${n} 条选课记录`); genDialog.value = false; load()
}
async function doAction(action, row) {
  const tip = action === 'publish' ? '发布后学生即可查看该教学班成绩，确定发布？' : '退回后教师可重新录入成绩，确定退回？'
  await ElMessageBox.confirm(tip, '提示', { type: 'warning' })
  if (action === 'publish') await tcApi.publish(row.id)
  else await tcApi.returnToEntry(row.id)
  ElMessage.success('操作成功'); load()
}
onMounted(async () => { await opt.load(); load() })
</script>

