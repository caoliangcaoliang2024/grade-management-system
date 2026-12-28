<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>学期管理</h2>
        <p>维护学年学期并设置当前学期；选课与统计默认围绕"当前学期"展开</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增学期</el-button>
    </div>

    <div class="gms-card">
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 14px"
        title="当前学期决定了学生可选的教学班与看板默认统计范围，同一时间仅有一个当前学期。" />
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="code" label="学期编码" width="150" />
        <el-table-column prop="name" label="学期名称" min-width="200" />
        <el-table-column prop="startDate" label="开学日期" width="130" align="center" />
        <el-table-column prop="endDate" label="结束日期" width="130" align="center" />
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isCurrent === 1" type="success" effect="dark" round>当前学期</el-tag>
            <span v-else class="text-muted">历史学期</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.isCurrent !== 1" link type="success" :icon="Check" @click="setCurrent(row)">设为当前</el-button>
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学期' : '新增学期'" width="480px" align-center destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="学期编码" prop="code">
          <el-input v-model="form.code" placeholder="如 2026-2027-2" />
        </el-form-item>
        <el-form-item label="学期名称" prop="name">
          <el-input v-model="form.name" placeholder="如 2026-2027学年第二学期" />
        </el-form-item>
        <el-form-item label="开学日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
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
import { Check, Delete, Edit, Plus } from '@element-plus/icons-vue'
import request from '@/api/request'

const loading = ref(false)
const saving = ref(false)
const list = ref([])

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, code: '', name: '', startDate: '', endDate: '' })

const rules = {
  code: [{ required: true, message: '请输入学期编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入学期名称', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开学日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/semesters')
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, code: '', name: '', startDate: '', endDate: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { id: row.id, code: row.code, name: row.name, startDate: row.startDate, endDate: row.endDate })
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate()
  if (form.startDate >= form.endDate) {
    ElMessage.warning('结束日期必须晚于开学日期')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await request.put('/admin/semesters', form)
      ElMessage.success('学期已更新')
    } else {
      await request.post('/admin/semesters', form)
      ElMessage.success('学期添加成功')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function setCurrent(row) {
  try {
    await ElMessageBox.confirm(`确定将「${row.name}」设为当前学期吗？学生选课、教师录入与看板统计将切换到该学期。`, '设置当前学期', { type: 'warning' })
    await request.put(`/admin/semesters/${row.id}/current`)
    ElMessage.success(`已将「${row.name}」设为当前学期`)
    load()
  } catch (e) {}
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除学期「${row.name}」吗？已有教学班或选课记录的学期不可删除。`, '删除确认', { type: 'warning' })
    await request.delete(`/admin/semesters/${row.id}`)
    ElMessage.success('学期已删除')
    load()
  } catch (e) {}
}

onMounted(load)
</script>