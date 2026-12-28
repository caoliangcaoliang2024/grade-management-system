<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>课程管理</h2>
        <p>维护课程库：课程编号、学分学时、课程性质与开课学院</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增课程</el-button>
    </div>

    <div class="gms-card">
      <div class="table-toolbar">
        <div class="filter-bar">
          <el-input v-model="query.keyword" placeholder="课程编号 / 名称" clearable :prefix-icon="Search" @keyup.enter="search" />
          <el-select v-model="query.collegeId" placeholder="全部开课学院" clearable @change="search">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-select v-model="query.courseType" placeholder="全部课程性质" clearable @change="search">
            <el-option v-for="t in COURSE_TYPES" :key="t" :label="t" :value="t" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" stripe empty-text="暂无课程数据">
        <el-table-column prop="courseNo" label="课程编号" width="100" />
        <el-table-column prop="name" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="credit" label="学分" width="70" align="center">
          <template #default="{ row }"><b>{{ row.credit }}</b></template>
        </el-table-column>
        <el-table-column prop="hours" label="学时" width="70" align="center" />
        <el-table-column label="课程性质" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.courseType)" effect="light" round>{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="collegeName" label="开课学院" min-width="150" show-overflow-tooltip />
        <el-table-column prop="examType" label="考核方式" width="90" align="center" />
        <el-table-column prop="description" label="课程简介" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新增课程'" width="600px" align-center destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="课程编号" prop="courseNo">
              <el-input v-model="form.courseNo" placeholder="如 C2010" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程名称" prop="name">
              <el-input v-model="form.name" placeholder="课程全称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学分" prop="credit">
              <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学时" prop="hours">
              <el-input-number v-model="form.hours" :min="8" :max="200" :step="8" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程性质" prop="courseType">
              <el-select v-model="form.courseType" style="width: 100%">
                <el-option v-for="t in COURSE_TYPES" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开课学院" prop="collegeId">
              <el-select v-model="form.collegeId" style="width: 100%">
                <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="考核方式" prop="examType">
              <el-select v-model="form.examType" style="width: 100%">
                <el-option v-for="t in ['闭卷', '开卷', '考查']" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="课程简介" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="简要描述课程教学内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import request from '@/api/request'

const COURSE_TYPES = ['公共基础', '专业必修', '专业选修']

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const colleges = ref([])
const query = reactive({ keyword: '', collegeId: null, courseType: null, page: 1, size: 10 })

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, courseNo: '', name: '', credit: 3, hours: 48, courseType: '专业必修', collegeId: null, examType: '闭卷', description: '' })

const rules = {
  courseNo: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  credit: [{ required: true, message: '请输入学分', trigger: 'blur' }],
  hours: [{ required: true, message: '请输入学时', trigger: 'blur' }],
  courseType: [{ required: true, message: '请选择课程性质', trigger: 'change' }],
  collegeId: [{ required: true, message: '请选择开课学院', trigger: 'change' }]
}

function typeTag(t) {
  return { 公共基础: 'info', 专业必修: 'primary', 专业选修: 'success' }[t] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/courses', { params: query })
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.keyword = ''
  query.collegeId = null
  query.courseType = null
  search()
}

function openCreate() {
  Object.assign(form, { id: null, courseNo: '', name: '', credit: 3, hours: 48, courseType: '专业必修', collegeId: null, examType: '闭卷', description: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id, courseNo: row.courseNo, name: row.name, credit: Number(row.credit), hours: row.hours,
    courseType: row.courseType, collegeId: row.collegeId, examType: row.examType || '闭卷', description: row.description || ''
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await request.put('/admin/courses', form)
      ElMessage.success('课程已更新')
    } else {
      await request.post('/admin/courses', form)
      ElMessage.success('课程添加成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除课程「${row.name}（${row.courseNo}）」吗？已有教学班开课的课程不可删除。`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/courses/${row.id}`)
    ElMessage.success('课程已删除')
    if (list.value.length === 1 && query.page > 1) query.page--
    load()
  } catch (e) {}
}

onMounted(async () => {
  load()
  const res = await request.get('/common/colleges')
  colleges.value = res.data
})
</script>