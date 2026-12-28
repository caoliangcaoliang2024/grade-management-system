<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>成绩审核</h2>
        <p>审核教师提交的教学班成绩：通过后成绩正式发布并计入绩点统计，驳回后退回教师修改</p>
      </div>
      <div class="head-actions">
        <el-button :icon="Download" @click="exportCsv">导出当前筛选结果</el-button>
        <el-button type="success" :icon="CircleCheck" :disabled="!pendingSelection.length" @click="batchAudit(true)">
          批量通过（{{ pendingSelection.length }}）
        </el-button>
        <el-button type="danger" :icon="CircleClose" :disabled="!pendingSelection.length" @click="batchAudit(false)">
          批量驳回
        </el-button>
      </div>
    </div>

    <div class="gms-card">
      <div class="audit-summary">
        <div class="sum-item" :class="{ active: query.status === 1 }" @click="quickStatus(1)">
          <span class="dot pending"></span>待审核 <b>{{ pendingCount }}</b>
        </div>
        <div class="sum-item" :class="{ active: query.status === 2 }" @click="quickStatus(2)">
          <span class="dot approved"></span>已通过
        </div>
        <div class="sum-item" :class="{ active: query.status === 3 }" @click="quickStatus(3)">
          <span class="dot rejected"></span>已驳回
        </div>
        <div class="sum-item" :class="{ active: query.status === 0 }" @click="quickStatus(0)">
          <span class="dot draft"></span>草稿
        </div>
        <div class="sum-item" :class="{ active: query.status === null }" @click="quickStatus(null)">
          全部
        </div>
      </div>

      <div class="table-toolbar">
        <div class="filter-bar">
          <el-input v-model="query.keyword" placeholder="学号 / 姓名 / 课程 / 教学班" clearable :prefix-icon="Search" style="width: 220px" @keyup.enter="search" />
          <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 210px" @change="search">
            <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
          <el-select v-model="query.collegeId" placeholder="全部学院" clearable style="width: 160px" @change="search">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
          <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
        </div>
      </div>

      <el-table ref="tableRef" :data="list" v-loading="loading" stripe row-key="scoreId" empty-text="暂无成绩记录"
        @selection-change="onSelectionChange">
        <el-table-column type="selection" width="46" :selectable="(row) => row.status === 1" />
        <el-table-column label="学生" width="150" fixed="left">
          <template #default="{ row }">
            <div class="stu-cell">
              <b>{{ row.studentName }}</b>
              <small>{{ row.studentNo }} · {{ row.studentClass }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="课程 / 教学班" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="stu-cell">
              <b>{{ row.courseName }}</b>
              <small>{{ row.tcName }} · {{ row.teacherName }} · {{ row.credit }}学分</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="semesterName" label="学期" width="190" show-overflow-tooltip />
        <el-table-column prop="usualScore" label="平时" width="66" align="center">
          <template #default="{ row }">{{ row.usualScore ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="examScore" label="期末" width="66" align="center">
          <template #default="{ row }">{{ row.examScore ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="总评" width="76" align="center">
          <template #default="{ row }">
            <span :class="row.totalScore != null && Number(row.totalScore) < 60 ? 'score-fail' : 'score-pass'">
              {{ row.totalScore ?? '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="70" align="center">
          <template #default="{ row }">{{ row.gradePoint ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="92" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" effect="light" round>{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="150">
          <template #default="{ row }">{{ row.submitTime || '-' }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="审核意见" min-width="130" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-button link type="success" :icon="Check" @click="singleAudit(row, true)">通过</el-button>
              <el-button link type="danger" :icon="Close" @click="singleAudit(row, false)">驳回</el-button>
            </template>
            <span v-else class="text-muted">已处理</span>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, CircleCheck, CircleClose, Close, Download, RefreshLeft, Search } from '@element-plus/icons-vue'
import request, { downloadFile } from '@/api/request'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pendingCount = ref(0)
const semesters = ref([])
const colleges = ref([])
const tableRef = ref(null)
const selection = ref([])
const pendingSelection = ref([])

const query = reactive({ keyword: '', semesterId: null, collegeId: null, status: 1, page: 1, size: 10 })

function statusText(s) {
  return { 0: '草稿', 1: '待审核', 2: '已通过', 3: '已驳回' }[s] || '未知'
}

function statusTag(s) {
  return { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[s] || 'info'
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/scores', { params: query })
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function loadPendingCount() {
  const res = await request.get('/admin/scores/pending-count')
  pendingCount.value = res.data.count
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.keyword = ''
  query.semesterId = null
  query.collegeId = null
  query.status = 1
  query.page = 1
  load()
}

function quickStatus(status) {
  query.status = status
  query.page = 1
  load()
}

function onSelectionChange(rows) {
  selection.value = rows
  pendingSelection.value = rows.filter((r) => r.status === 1)
}

async function singleAudit(row, approve) {
  const name = `${row.studentName}（${row.studentNo}）《${row.courseName}》`
  let remark = ''
  if (!approve) {
    try {
      const { value } = await ElMessageBox.prompt(`请填写驳回「${name}」成绩的原因，教师将据此修改后重新提交：`, '驳回成绩', {
        inputPlaceholder: '例如：期末成绩录入有误，请核对后重新提交',
        inputValidator: (v) => (v && v.trim().length > 0) || '驳回原因不能为空',
        confirmButtonText: '确认驳回',
        cancelButtonText: '取消',
        type: 'warning'
      })
      remark = value.trim()
    } catch (e) {
      return
    }
  } else {
    try {
      await ElMessageBox.confirm(`确认通过「${name}」的成绩吗？总评 ${row.totalScore} 分，绩点 ${row.gradePoint}。通过后成绩将正式发布并计入统计。`, '审核通过', { type: 'success' })
    } catch (e) {
      return
    }
  }
  await request.post('/admin/scores/audit', { scoreIds: [row.scoreId], approve, remark })
  ElMessage.success(approve ? '已通过该条成绩' : '已驳回该条成绩')
  load()
  loadPendingCount()
}

async function batchAudit(approve) {
  const rows = pendingSelection.value
  if (!rows.length) return
  let remark = ''
  if (!approve) {
    try {
      const { value } = await ElMessageBox.prompt(`确定驳回选中的 ${rows.length} 条待审核成绩吗？请填写统一的驳回原因：`, '批量驳回', {
        inputPlaceholder: '例如：成绩录入有误，请核对后重新提交',
        inputValidator: (v) => (v && v.trim().length > 0) || '驳回原因不能为空',
        confirmButtonText: '确认驳回',
        cancelButtonText: '取消',
        type: 'warning'
      })
      remark = value.trim()
    } catch (e) {
      return
    }
  } else {
    try {
      await ElMessageBox.confirm(`确定通过选中的 ${rows.length} 条待审核成绩吗？通过后将正式发布并计入统计。`, '批量通过', { type: 'success' })
    } catch (e) {
      return
    }
  }
  const res = await request.post('/admin/scores/audit', { scoreIds: rows.map((r) => r.scoreId), approve, remark })
  ElMessage.success(res.msg || '操作成功')
  load()
  loadPendingCount()
}

function exportCsv() {
  const { keyword, semesterId, collegeId, status } = query
  downloadFile('/admin/scores/export', { keyword, semesterId, collegeId, status }, '成绩汇总表.csv')
}

onMounted(async () => {
  load()
  loadPendingCount()
  const [se, co] = await Promise.all([request.get('/common/semesters'), request.get('/common/colleges')])
  semesters.value = se.data
  colleges.value = co.data
})
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.audit-summary {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 14px;
}

.sum-item {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 8px 16px;
  border-radius: 999px;
  background: #f4f7fb;
  border: 1px solid #e6edf5;
  font-size: 13px;
  color: #33465c;
  cursor: pointer;
  user-select: none;
  transition: all 0.2s;
}

.sum-item:hover {
  border-color: #9cc4e8;
}

.sum-item.active {
  background: #e8f2fc;
  border-color: #2f8fd8;
  color: #1f6fb2;
  font-weight: 600;
}

.sum-item b {
  font-size: 15px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

.dot.pending { background: #e8a23d; }
.dot.approved { background: #19b3a4; }
.dot.rejected { background: #d64545; }
.dot.draft { background: #8a97a8; }

.stu-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.5;
}

.stu-cell small {
  font-size: 12px;
  color: #8a97a8;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

@media (max-width: 768px) {
  .head-actions {
    width: 100%;
  }
}
</style>