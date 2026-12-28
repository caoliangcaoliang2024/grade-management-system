<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>教学班管理</h2>
        <p>按学期为课程排定授课教师、上课时间地点与容量；仅"选课中"的教学班对学生开放选课</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增教学班</el-button>
    </div>

    <div class="gms-card">
      <div class="table-toolbar">
        <div class="filter-bar">
          <el-input v-model="query.keyword" placeholder="教学班 / 课程 / 教师" clearable :prefix-icon="Search" style="width: 210px" @keyup.enter="search" />
          <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 210px" @change="search">
            <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
          <el-select v-model="query.teacherId" placeholder="全部教师" clearable filterable style="width: 130px" @change="search">
            <el-option v-for="t in teachers" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px" @change="search">
            <el-option label="选课中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已结课" :value="3" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" stripe empty-text="暂无教学班">
        <el-table-column prop="className" label="教学班" min-width="180" show-overflow-tooltip />
        <el-table-column label="课程" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="course-no">{{ row.courseNo }}</span> {{ row.courseName }}
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="授课教师" width="90" />
        <el-table-column prop="semesterName" label="开课学期" width="200" show-overflow-tooltip />
        <el-table-column label="学分/性质" width="110" align="center">
          <template #default="{ row }">{{ row.credit }} 学分 · {{ row.courseType }}</template>
        </el-table-column>
        <el-table-column label="上课时间" min-width="190">
          <template #default="{ row }">
            <div class="schedule-cell">
              <span>{{ row.scheduleText }}</span>
              <small>{{ row.location || '地点待定' }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="选课人数" width="110" align="center">
          <template #default="{ row }">
            <span :class="{ 'full-text': row.enrolledCount >= row.capacity }">{{ row.enrolledCount ?? 0 }} / {{ row.capacity }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" effect="light" round>{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教学班' : '新增教学班'" width="640px" align-center destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="课程" prop="courseId">
              <el-select v-model="form.courseId" filterable placeholder="请选择课程" style="width: 100%">
                <el-option v-for="c in courses" :key="c.id" :label="`${c.courseNo} ${c.name}`" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="授课教师" prop="teacherId">
              <el-select v-model="form.teacherId" filterable placeholder="请选择教师" style="width: 100%">
                <el-option v-for="t in teachers" :key="t.id" :label="`${t.name}（${t.title || '教师'}）`" :value="t.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开课学期" prop="semesterId">
              <el-select v-model="form.semesterId" placeholder="请选择学期" style="width: 100%">
                <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教学班名称" prop="className">
              <el-input v-model="form.className" placeholder="留空自动生成，如 数据结构02班" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="容量" prop="capacity">
              <el-input-number v-model="form.capacity" :min="1" :max="500" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="上课星期" prop="scheduleDay">
              <el-select v-model="form.scheduleDay" style="width: 100%">
                <el-option v-for="(d, i) in DAYS" :key="i" :label="d" :value="i + 1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="选课中" :value="1" />
                <el-option label="进行中" :value="2" />
                <el-option label="已结课" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开始节次" prop="startSection">
              <el-input-number v-model="form.startSection" :min="1" :max="12" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束节次" prop="endSection">
              <el-input-number v-model="form.endSection" :min="1" :max="12" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="上课地点" prop="location">
              <el-input v-model="form.location" placeholder="如 主楼A208" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="起始周" prop="startWeek">
              <el-input-number v-model="form.startWeek" :min="1" :max="20" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束周" prop="endWeek">
              <el-input-number v-model="form.endWeek" :min="1" :max="20" style="width: 100%" />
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

const DAYS = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const semesters = ref([])
const teachers = ref([])
const courses = ref([])
const query = reactive({ keyword: '', semesterId: null, teacherId: null, status: null, page: 1, size: 10 })

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null, courseId: null, teacherId: null, semesterId: null, className: '', capacity: 50,
  scheduleDay: 1, startSection: 1, endSection: 2, startWeek: 1, endWeek: 16, location: '', status: 1
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择授课教师', trigger: 'change' }],
  semesterId: [{ required: true, message: '请选择开课学期', trigger: 'change' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'blur' }],
  scheduleDay: [{ required: true, message: '请选择上课星期', trigger: 'change' }],
  startSection: [{ required: true, message: '请输入开始节次', trigger: 'blur' }],
  endSection: [{ required: true, message: '请输入结束节次', trigger: 'blur' }]
}

function statusText(s) {
  return { 1: '选课中', 2: '进行中', 3: '已结课' }[s] || '未知'
}

function statusTag(s) {
  return { 1: 'success', 2: 'primary', 3: 'info' }[s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/teaching-classes', { params: query })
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
  query.semesterId = null
  query.teacherId = null
  query.status = null
  search()
}

function openCreate() {
  const current = semesters.value.find((s) => s.isCurrent === 1)
  Object.assign(form, {
    id: null, courseId: null, teacherId: null, semesterId: current ? current.id : null, className: '', capacity: 50,
    scheduleDay: 1, startSection: 1, endSection: 2, startWeek: 1, endWeek: 16, location: '', status: 1
  })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id, courseId: row.courseId, teacherId: row.teacherId, semesterId: row.semesterId, className: row.className,
    capacity: row.capacity, scheduleDay: row.scheduleDay, startSection: row.startSection, endSection: row.endSection,
    startWeek: row.startWeek, endWeek: row.endWeek, location: row.location || '', status: row.status
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  if (form.startSection > form.endSection) {
    ElMessage.warning('开始节次不能大于结束节次')
    return
  }
  if (form.startWeek > form.endWeek) {
    ElMessage.warning('起始周不能大于结束周')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await request.put('/admin/teaching-classes', form)
      ElMessage.success('教学班已更新')
    } else {
      await request.post('/admin/teaching-classes', form)
      ElMessage.success('教学班创建成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除教学班「${row.className}」吗？已有选课记录的教学班不可删除。`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/teaching-classes/${row.id}`)
    ElMessage.success('教学班已删除')
    if (list.value.length === 1 && query.page > 1) query.page--
    load()
  } catch (e) {}
}

onMounted(async () => {
  load()
  const [se, te, co] = await Promise.all([
    request.get('/common/semesters'),
    request.get('/common/teachers'),
    request.get('/common/courses')
  ])
  semesters.value = se.data
  teachers.value = te.data
  courses.value = co.data
})
</script>

<style scoped>
.course-no {
  font-size: 12px;
  color: #8a97a8;
  margin-right: 4px;
}

.schedule-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.5;
}

.schedule-cell small {
  color: #8a97a8;
  font-size: 12px;
}

.full-text {
  color: #d64545;
  font-weight: 600;
}
</style>