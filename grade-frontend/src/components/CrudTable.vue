<template>
  <div>
    <h2 class="page-title">{{ title }}</h2>
    <p class="page-subtitle">{{ subtitle }}</p>
    <div class="page-card">
      <div class="toolbar">
        <el-input v-model="keyword" :placeholder="'搜索' + searchPlaceholder" clearable style="width:220px" :prefix-icon="Search" @keyup.enter="reload" @clear="reload" />
        <el-select v-for="f in filters" :key="f.prop" v-model="filterValues[f.prop]" :placeholder="f.label" clearable style="width:170px" @change="reload">
          <el-option v-for="o in normalize(f.options)" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
        <div class="spacer"></div>
        <slot name="toolbar" :reload="reload"></slot>
        <el-button type="primary" :icon="Plus" @click="openAdd">新增</el-button>
      </div>

      <el-table :data="list" v-loading="loading" border stripe size="default" style="width:100%">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column v-for="c in columns" :key="c.prop" :prop="c.prop" :label="c.label"
                         :width="c.width" :min-width="c.minWidth || 110" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag v-if="c.tag" :type="typeof c.tagType === 'function' ? c.tagType(row[c.prop], row) : (c.tagType || 'info')" size="small" effect="light">
              {{ c.formatter ? c.formatter(row[c.prop], row) : (row[c.prop] ?? '—') }}
            </el-tag>
            <span v-else>{{ c.formatter ? c.formatter(row[c.prop], row) : (row[c.prop] ?? '—') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" :width="actionWidth" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <slot name="row-actions" :row="row" :reload="reload"></slot>
            <el-popconfirm title="确定删除这条记录吗？" @confirm="remove(row)">
              <template #reference><el-button link type="danger" size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div style="display:flex;justify-content:flex-end;margin-top:16px" v-if="paged">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 20, 50]"
          @current-change="load" @size-change="reload" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑' + title : '新增' + title" :width="dialogWidth" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item v-for="f in fields" :key="f.prop" :label="f.label" :prop="f.prop">
          <el-input v-if="f.type === 'text' || f.type === 'number'" v-model="form[f.prop]" :type="f.type === 'number' ? 'number' : 'text'" :placeholder="'请输入' + f.label" :disabled="f.disabledOnEdit && !!form.id" />
          <el-input v-else-if="f.type === 'textarea'" v-model="form[f.prop]" type="textarea" :rows="3" :placeholder="'请输入' + f.label" />
          <el-date-picker v-else-if="f.type === 'date'" v-model="form[f.prop]" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
          <el-select v-else-if="f.type === 'select'" v-model="form[f.prop]" :placeholder="'请选择' + f.label" clearable filterable style="width:100%">
            <el-option v-for="o in normalize(f.options)" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
          <el-switch v-else-if="f.type === 'switch'" v-model="form[f.prop]" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, unref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { get, post, put, del } from '@/api'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  api: { type: String, required: true },
  columns: { type: Array, required: true },
  fields: { type: Array, required: true },
  filters: { type: Array, default: () => [] },
  searchPlaceholder: { type: String, default: '' },
  searchKey: { type: String, default: 'keyword' },
  paged: { type: Boolean, default: true },
  dialogWidth: { type: String, default: '560px' },
  actionWidth: { type: String, default: '150px' },
  beforeSubmit: { type: Function, default: null }
})
const emit = defineEmits(['saved'])

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({})
const filterValues = reactive({})

const rules = computed(() => {
  const r = {}
  props.fields.filter(f => f.required).forEach(f => {
    r[f.prop] = [{ required: true, message: '请填写/选择' + f.label, trigger: 'blur' }]
  })
  return r
})

const normalize = opts => {
  const v = typeof opts === 'function' ? opts() : unref(opts)
  return Array.isArray(v) ? v : []
}

async function load() {
  loading.value = true
  try {
    const params = { [props.searchKey]: keyword.value, ...filterValues }
    if (props.paged) { params.pageNum = pageNum.value; params.pageSize = pageSize.value }
    const data = await get(props.api, params)
    if (Array.isArray(data)) { list.value = data; total.value = data.length }
    else { list.value = data.list || []; total.value = data.total || 0 }
  } finally { loading.value = false }
}
function reload() { pageNum.value = 1; load() }
function resetForm() { Object.keys(form).forEach(k => delete form[k]) }
function openAdd() { resetForm(); dialogVisible.value = true }
function openEdit(row) {
  resetForm()
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}
async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = props.beforeSubmit ? props.beforeSubmit({ ...form }) : { ...form }
    if (payload.id) await put(props.api, payload)
    else await post(props.api, payload)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    emit('saved')
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  await del(`${props.api}/${row.id}`)
  ElMessage.success('删除成功')
  load()
}
onMounted(load)
defineExpose({ load, reload })
</script>

