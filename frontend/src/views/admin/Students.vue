<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>学生管理</h2>
        <p>维护学生学籍与账号信息，支持按学院、专业、班级筛选与关键字检索</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增学生</el-button>
    </div>

    <div class="gms-card">
      <div class="table-toolbar">
        <div class="filter-bar">
          <el-input v-model="query.keyword" placeholder="学号 / 姓名" clearable :prefix-icon="Search" @keyup.enter="search" />
          <el-select v-model="query.collegeId" placeholder="全部学院" clearable @change="onCollegeChange">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-select v-model="query.majorId" placeholder="全部专业" clearable :disabled="!query.collegeId" @change="onMajorChange">
            <el-option v-for="m in filterMajors" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
          <el-select v-model="query.classId" placeholder="全部班级" clearable :disabled="!query.majorId">
            <el-option v-for="c in filterClasses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" stripe style="width: 100%" empty-text="暂无学生数据">
        <el-table-column prop="studentNo" label="学号" width="130" fixed="left" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="collegeName" label="学院" min-width="140" show-overflow-tooltip />
        <el-table-column prop="majorName" label="专业" min-width="150" show-overflow-tooltip />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="190" show-overflow-tooltip />
        <el-table-column label="学籍状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light" round>
              {{ row.status === 1 ? '在籍' : '休学' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" :icon="Key" @click="resetPwd(row)">重置密码</el-button>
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

    <!-- 新增 / 编辑 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '新增学生'" width="560px" align-center destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo">
              <el-input v-model="form.studentNo" :disabled="!!form.id" placeholder="如 2024020301" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="学生姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio value="男">男</el-radio>
                <el-radio value="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学籍状态" prop="status">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在籍" :value="1" />
                <el-option label="休学" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="所属班级" prop="classId">
              <el-select v-model="form.classId" filterable placeholder="请选择班级" style="width: 100%">
                <el-option v-for="c in allClasses" :key="c.id" :label="`${c.collegeName} / ${c.majorName} / ${c.name}`" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="电子邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <div v-if="!form.id" class="tip-line">
          <el-icon><InfoFilled /></el-icon> 新学生登录账号默认为学号，初始密码为 123456
        </div>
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
import { Delete, Edit, InfoFilled, Key, Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import request from '@/api/request'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const colleges = ref([])
const filterMajors = ref([])
const filterClasses = ref([])
const allClasses = ref([])

const query = reactive({ keyword: '', collegeId: null, majorId: null, classId: null, page: 1, size: 10 })

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, studentNo: '', name: '', gender: '男', classId: null, phone: '', email: '', status: 1 })

const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择所属班级', trigger: 'change' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/students', { params: query })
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
  query.majorId = null
  query.classId = null
  filterMajors.value = []
  filterClasses.value = []
  search()
}

async function onCollegeChange(val) {
  query.majorId = null
  query.classId = null
  filterClasses.value = []
  query.page = 1
  if (val) {
    const res = await request.get('/common/majors', { params: { collegeId: val } })
    filterMajors.value = res.data
  } else {
    filterMajors.value = []
  }
  load()
}

async function onMajorChange(val) {
  query.classId = null
  query.page = 1
  if (val) {
    const res = await request.get('/common/classes', { params: { majorId: val } })
    filterClasses.value = res.data
  } else {
    filterClasses.value = []
  }
  load()
}

function openCreate() {
  Object.assign(form, { id: null, studentNo: '', name: '', gender: '男', classId: null, phone: '', email: '', status: 1 })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id, studentNo: row.studentNo, name: row.name, gender: row.gender || '男',
    classId: row.classId, phone: row.phone, email: row.email, status: row.status
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await request.put('/admin/students', form)
      ElMessage.success('学生信息已更新')
    } else {
      await request.post('/admin/students', form)
      ElMessage.success('学生添加成功，初始密码 123456')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function resetPwd(row) {
  try {
    const { value } = await ElMessageBox.prompt(`请输入「${row.name}（${row.studentNo}）」的新密码`, '重置密码', {
      inputPattern: /^.{6,20}$/,
      inputErrorMessage: '密码长度须为 6-20 位',
      inputValue: '123456',
      confirmButtonText: '确认重置',
      cancelButtonText: '取消'
    })
    await request.put(`/admin/users/${row.userId}/reset-password`, { newPassword: value })
    ElMessage.success('密码已重置')
  } catch (e) {
    // 取消
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除学生「${row.name}（${row.studentNo}）」吗？删除后其登录账号将一并移除。`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/students/${row.id}`)
    ElMessage.success('学生已删除')
    if (list.value.length === 1 && query.page > 1) query.page--
    load()
  } catch (e) {
    // 取消或接口报错
  }
}

onMounted(async () => {
  load()
  const [c, cl] = await Promise.all([request.get('/common/colleges'), request.get('/common/classes')])
  colleges.value = c.data
  allClasses.value = cl.data
})
</script>

<style scoped>
.tip-line {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  color: #0d8579;
  background: #e9f6f4;
  border-radius: 8px;
  padding: 9px 12px;
}
</style>