<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>教师管理</h2>
        <p>维护教师档案与登录账号，教师工号即登录账号</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增教师</el-button>
    </div>

    <div class="gms-card">
      <div class="table-toolbar">
        <div class="filter-bar">
          <el-input v-model="query.keyword" placeholder="工号 / 姓名" clearable :prefix-icon="Search" @keyup.enter="load" />
          <el-select v-model="query.collegeId" placeholder="全部学院" clearable @change="load">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="load">查询</el-button>
          <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" stripe empty-text="暂无教师数据">
        <el-table-column prop="teacherNo" label="工号" width="110" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="70" align="center" />
        <el-table-column prop="title" label="职称" width="100">
          <template #default="{ row }">
            <el-tag effect="plain" round :type="titleType(row.title)">{{ row.title || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="collegeName" label="所属学院" min-width="150" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" :icon="Key" @click="resetPwd(row)">重置密码</el-button>
            <el-button link type="danger" :icon="Delete" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教师' : '新增教师'" width="560px" align-center destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="86px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工号" prop="teacherNo">
              <el-input v-model="form.teacherNo" :disabled="!!form.id" placeholder="如 T1011" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="教师姓名" />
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
            <el-form-item label="职称" prop="title">
              <el-select v-model="form.title" style="width: 100%">
                <el-option v-for="t in ['教授', '副教授', '讲师', '助教']" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="所属学院" prop="collegeId">
              <el-select v-model="form.collegeId" placeholder="请选择学院" style="width: 100%">
                <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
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
          <el-col :span="12" v-if="form.id">
            <el-form-item label="账号状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="启用" :value="1" />
                <el-option label="禁用" :value="0" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <div v-if="!form.id" class="tip-line">
          <el-icon><InfoFilled /></el-icon> 新教师登录账号默认为工号，初始密码为 123456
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
const colleges = ref([])
const query = reactive({ keyword: '', collegeId: null })

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, teacherNo: '', name: '', gender: '男', title: '讲师', collegeId: null, phone: '', email: '', status: 1 })

const rules = {
  teacherNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

function titleType(title) {
  return { 教授: 'danger', 副教授: 'warning', 讲师: 'primary', 助教: 'success' }[title] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/teachers', { params: query })
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function reset() {
  query.keyword = ''
  query.collegeId = null
  load()
}

function openCreate() {
  Object.assign(form, { id: null, teacherNo: '', name: '', gender: '男', title: '讲师', collegeId: null, phone: '', email: '', status: 1 })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id, teacherNo: row.teacherNo, name: row.name, gender: row.gender || '男', title: row.title,
    collegeId: row.collegeId, phone: row.phone, email: row.email, status: 1
  })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await request.put('/admin/teachers', form)
      ElMessage.success('教师信息已更新')
    } else {
      await request.post('/admin/teachers', form)
      ElMessage.success('教师添加成功，初始密码 123456')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function resetPwd(row) {
  try {
    const { value } = await ElMessageBox.prompt(`请输入「${row.name}（${row.teacherNo}）」的新密码`, '重置密码', {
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
    await ElMessageBox.confirm(`确定删除教师「${row.name}（${row.teacherNo}）」吗？有授课安排的教师不可删除。`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/teachers/${row.id}`)
    ElMessage.success('教师已删除')
    load()
  } catch (e) {
    // 取消或接口报错
  }
}

onMounted(async () => {
  load()
  const res = await request.get('/common/colleges')
  colleges.value = res.data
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