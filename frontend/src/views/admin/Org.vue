<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>院系班级</h2>
        <p>维护学院、专业、行政班三级组织架构，班级需归属专业并关联辅导员</p>
      </div>
    </div>

    <div class="gms-card">
      <el-tabs v-model="activeTab" class="org-tabs">
        <!-- ============ 学院 ============ -->
        <el-tab-pane label="学院管理" name="college">
          <div class="table-toolbar">
            <span class="summary">共 {{ colleges.length }} 个学院</span>
            <el-button type="primary" :icon="Plus" @click="openCollege()">新增学院</el-button>
          </div>
          <el-table :data="colleges" stripe>
            <el-table-column prop="code" label="学院代码" width="120" />
            <el-table-column prop="name" label="学院名称" min-width="180" />
            <el-table-column prop="dean" label="院长" width="120" />
            <el-table-column prop="phone" label="办公电话" width="160" />
            <el-table-column label="下设专业" width="110" align="center">
              <template #default="{ row }">{{ majorCount(row.id) }} 个</template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :icon="Edit" @click="openCollege(row)">编辑</el-button>
                <el-button link type="danger" :icon="Delete" @click="removeCollege(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ============ 专业 ============ -->
        <el-tab-pane label="专业管理" name="major">
          <div class="table-toolbar">
            <div class="filter-bar">
              <el-select v-model="majorFilter.collegeId" placeholder="全部学院" clearable style="width: 200px" @change="loadMajors">
                <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
              <span class="summary">共 {{ majors.length }} 个专业</span>
            </div>
            <el-button type="primary" :icon="Plus" @click="openMajor()">新增专业</el-button>
          </div>
          <el-table :data="majors" stripe>
            <el-table-column prop="code" label="专业代码" width="110" />
            <el-table-column prop="name" label="专业名称" min-width="200" />
            <el-table-column prop="collegeName" label="所属学院" min-width="160" />
            <el-table-column prop="degree" label="授予学位" width="130" />
            <el-table-column prop="duration" label="学制" width="80" align="center">
              <template #default="{ row }">{{ row.duration }} 年</template>
            </el-table-column>
            <el-table-column prop="classCount" label="班级数" width="90" align="center" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :icon="Edit" @click="openMajor(row)">编辑</el-button>
                <el-button link type="danger" :icon="Delete" @click="removeMajor(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ============ 班级 ============ -->
        <el-tab-pane label="班级管理" name="class">
          <div class="table-toolbar">
            <div class="filter-bar">
              <el-select v-model="classFilter.collegeId" placeholder="全部学院" clearable style="width: 180px" @change="onClassCollegeChange">
                <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
              <el-select v-model="classFilter.majorId" placeholder="全部专业" clearable style="width: 200px" :disabled="!classFilter.collegeId" @change="loadClasses">
                <el-option v-for="m in classFilterMajors" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
              <span class="summary">共 {{ classes.length }} 个行政班</span>
            </div>
            <el-button type="primary" :icon="Plus" @click="openClass()">新增班级</el-button>
          </div>
          <el-table :data="classes" stripe>
            <el-table-column prop="name" label="班级名称" min-width="130" />
            <el-table-column prop="grade" label="入学年级" width="100" align="center" />
            <el-table-column prop="majorName" label="所属专业" min-width="180" />
            <el-table-column prop="collegeName" label="所属学院" min-width="150" />
            <el-table-column prop="counselorName" label="辅导员/班主任" width="130">
              <template #default="{ row }">{{ row.counselorName || '未指定' }}</template>
            </el-table-column>
            <el-table-column prop="studentCount" label="学生人数" width="100" align="center" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :icon="Edit" @click="openClass(row)">编辑</el-button>
                <el-button link type="danger" :icon="Delete" @click="removeClass(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 学院弹窗 -->
    <el-dialog v-model="collegeDialog" :title="collegeForm.id ? '编辑学院' : '新增学院'" width="460px" align-center destroy-on-close>
      <el-form ref="collegeFormRef" :model="collegeForm" :rules="collegeRules" label-width="86px">
        <el-form-item label="学院代码" prop="code"><el-input v-model="collegeForm.code" placeholder="如 CS" /></el-form-item>
        <el-form-item label="学院名称" prop="name"><el-input v-model="collegeForm.name" placeholder="如 信息工程学院" /></el-form-item>
        <el-form-item label="院长" prop="dean"><el-input v-model="collegeForm.dean" placeholder="院长姓名" /></el-form-item>
        <el-form-item label="办公电话" prop="phone"><el-input v-model="collegeForm.phone" placeholder="办公电话" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="collegeDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveCollege">保存</el-button>
      </template>
    </el-dialog>

    <!-- 专业弹窗 -->
    <el-dialog v-model="majorDialog" :title="majorForm.id ? '编辑专业' : '新增专业'" width="480px" align-center destroy-on-close>
      <el-form ref="majorFormRef" :model="majorForm" :rules="majorRules" label-width="86px">
        <el-form-item label="所属学院" prop="collegeId">
          <el-select v-model="majorForm.collegeId" style="width: 100%" placeholder="请选择学院">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业代码" prop="code"><el-input v-model="majorForm.code" placeholder="如 08" /></el-form-item>
        <el-form-item label="专业名称" prop="name"><el-input v-model="majorForm.name" placeholder="如 数据科学与大数据技术" /></el-form-item>
        <el-form-item label="授予学位" prop="degree">
          <el-select v-model="majorForm.degree" style="width: 100%">
            <el-option v-for="d in ['工学学士', '管理学学士', '理学学士', '文学学士', '经济学学士']" :key="d" :label="d" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="学制(年)" prop="duration">
          <el-input-number v-model="majorForm.duration" :min="2" :max="8" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="majorDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveMajor">保存</el-button>
      </template>
    </el-dialog>

    <!-- 班级弹窗 -->
    <el-dialog v-model="classDialog" :title="classForm.id ? '编辑班级' : '新增班级'" width="500px" align-center destroy-on-close>
      <el-form ref="classFormRef" :model="classForm" :rules="classRules" label-width="96px">
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="classForm.majorId" style="width: 100%" placeholder="请选择专业" filterable>
            <el-option v-for="m in majors" :key="m.id" :label="`${m.collegeName} / ${m.name}`" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年级" prop="grade">
          <el-input-number v-model="classForm.grade" :min="2010" :max="2035" />
        </el-form-item>
        <el-form-item label="班级名称" prop="name"><el-input v-model="classForm.name" placeholder="如 软工2402班" /></el-form-item>
        <el-form-item label="辅导员/班主任" prop="counselorId">
          <el-select v-model="classForm.counselorId" style="width: 100%" placeholder="可选" clearable filterable>
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.name}（${t.collegeName}）`" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="classDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveClass">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus } from '@element-plus/icons-vue'
import request from '@/api/request'

const activeTab = ref('college')
const saving = ref(false)
const colleges = ref([])
const majors = ref([])
const classes = ref([])
const teachers = ref([])

const majorFilter = reactive({ collegeId: null })
const classFilter = reactive({ collegeId: null, majorId: null })
const classFilterMajors = ref([])

function majorCount(collegeId) {
  return majors.value.filter((m) => m.collegeId === collegeId).length
}

async function loadColleges() {
  const res = await request.get('/admin/colleges')
  colleges.value = res.data
}

async function loadMajors() {
  const res = await request.get('/admin/majors', { params: { collegeId: majorFilter.collegeId || null } })
  majors.value = res.data
}

async function loadClasses() {
  const res = await request.get('/admin/classes', { params: { collegeId: classFilter.collegeId || null, majorId: classFilter.majorId || null } })
  classes.value = res.data
}

async function onClassCollegeChange(val) {
  classFilter.majorId = null
  if (val) {
    const res = await request.get('/common/majors', { params: { collegeId: val } })
    classFilterMajors.value = res.data
  } else {
    classFilterMajors.value = []
  }
  loadClasses()
}

// ---------------- 学院 ----------------
const collegeDialog = ref(false)
const collegeFormRef = ref(null)
const collegeForm = reactive({ id: null, code: '', name: '', dean: '', phone: '' })
const collegeRules = {
  code: [{ required: true, message: '请输入学院代码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入学院名称', trigger: 'blur' }]
}

function openCollege(row) {
  Object.assign(collegeForm, row ? { id: row.id, code: row.code, name: row.name, dean: row.dean, phone: row.phone } : { id: null, code: '', name: '', dean: '', phone: '' })
  collegeDialog.value = true
}

async function saveCollege() {
  await collegeFormRef.value.validate()
  saving.value = true
  try {
    if (collegeForm.id) await request.put('/admin/colleges', collegeForm)
    else await request.post('/admin/colleges', collegeForm)
    ElMessage.success('保存成功')
    collegeDialog.value = false
    loadColleges()
    loadMajors()
  } finally {
    saving.value = false
  }
}

async function removeCollege(row) {
  try {
    await ElMessageBox.confirm(`确定删除学院「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/colleges/${row.id}`)
    ElMessage.success('学院已删除')
    loadColleges()
  } catch (e) {}
}

// ---------------- 专业 ----------------
const majorDialog = ref(false)
const majorFormRef = ref(null)
const majorForm = reactive({ id: null, collegeId: null, code: '', name: '', degree: '工学学士', duration: 4 })
const majorRules = {
  collegeId: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  code: [{ required: true, message: '请输入专业代码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入专业名称', trigger: 'blur' }]
}

function openMajor(row) {
  Object.assign(majorForm, row ? { id: row.id, collegeId: row.collegeId, code: row.code, name: row.name, degree: row.degree, duration: row.duration } : { id: null, collegeId: null, code: '', name: '', degree: '工学学士', duration: 4 })
  majorDialog.value = true
}

async function saveMajor() {
  await majorFormRef.value.validate()
  saving.value = true
  try {
    if (majorForm.id) await request.put('/admin/majors', majorForm)
    else await request.post('/admin/majors', majorForm)
    ElMessage.success('保存成功')
    majorDialog.value = false
    loadMajors()
  } finally {
    saving.value = false
  }
}

async function removeMajor(row) {
  try {
    await ElMessageBox.confirm(`确定删除专业「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/majors/${row.id}`)
    ElMessage.success('专业已删除')
    loadMajors()
  } catch (e) {}
}

// ---------------- 班级 ----------------
const classDialog = ref(false)
const classFormRef = ref(null)
const classForm = reactive({ id: null, majorId: null, grade: 2026, name: '', counselorId: null })
const classRules = {
  majorId: [{ required: true, message: '请选择所属专业', trigger: 'change' }],
  grade: [{ required: true, message: '请输入入学年级', trigger: 'blur' }],
  name: [{ required: true, message: '请输入班级名称', trigger: 'blur' }]
}

function openClass(row) {
  Object.assign(classForm, row ? { id: row.id, majorId: row.majorId, grade: row.grade, name: row.name, counselorId: row.counselorId } : { id: null, majorId: null, grade: 2026, name: '', counselorId: null })
  classDialog.value = true
}

async function saveClass() {
  await classFormRef.value.validate()
  saving.value = true
  try {
    if (classForm.id) await request.put('/admin/classes', classForm)
    else await request.post('/admin/classes', classForm)
    ElMessage.success('保存成功')
    classDialog.value = false
    loadClasses()
  } finally {
    saving.value = false
  }
}

async function removeClass(row) {
  try {
    await ElMessageBox.confirm(`确定删除班级「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/classes/${row.id}`)
    ElMessage.success('班级已删除')
    loadClasses()
  } catch (e) {}
}

onMounted(async () => {
  await Promise.all([loadColleges(), loadMajors(), loadClasses()])
  const res = await request.get('/common/teachers')
  teachers.value = res.data
})
</script>

<style scoped>
.summary {
  font-size: 13px;
  color: #5c6b7e;
}

.org-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
}
</style>