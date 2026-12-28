<template>
  <div class="page">
    <div class="entry-head">
      <el-button :icon="ArrowLeft" @click="router.push('/teacher/classes')">返回教学班</el-button>
      <div class="title-block" v-if="info">
        <h2>{{ info.courseName }} <small>{{ info.className }}</small></h2>
        <p>
          <el-tag :type="statusTag(info.status)" effect="light" round size="small">{{ statusText(info.status) }}</el-tag>
          <span>{{ info.semesterName }}</span>
          <span>{{ info.scheduleText }}</span>
          <span>{{ info.location || '地点待定' }}</span>
          <span>{{ info.credit }} 学分 · {{ info.courseType }}</span>
        </p>
      </div>
      <div class="head-actions">
        <el-button :icon="Download" @click="exportRoster">导出名单</el-button>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <!-- 进度统计 -->
    <div class="chips-row">
      <div class="chip-card"><span>选课人数</span><b>{{ counts.total }}</b></div>
      <div class="chip-card"><span>已录入</span><b class="blue">{{ counts.entered }}</b></div>
      <div class="chip-card"><span>未录入</span><b class="amber">{{ counts.notEntered }}</b></div>
      <div class="chip-card"><span>草稿</span><b>{{ counts.draft }}</b></div>
      <div class="chip-card"><span>待审核</span><b class="amber">{{ counts.pending }}</b></div>
      <div class="chip-card"><span>已通过</span><b class="teal">{{ counts.approved }}</b></div>
      <div class="chip-card"><span>已驳回</span><b class="danger">{{ counts.rejected }}</b></div>
    </div>

    <div class="gms-card" v-loading="loading">
      <div class="table-toolbar">
        <div class="calc-tip">
          <el-icon><InfoFilled /></el-icon>
          总评成绩 = 平时成绩 × 30% + 期末成绩 × 70%（四舍五入保留 1 位小数）；总评 ≥ 60 时绩点 = 总评 ÷ 10 − 5（5 分制），否则绩点为 0。
          <b>仅"草稿"或"已驳回"的成绩可修改；已提交待审核、已通过的成绩锁定只读。</b>
        </div>
        <div class="action-btns">
          <el-button type="primary" plain :icon="DocumentChecked" :loading="saving" :disabled="!hasEditable || !dirty" @click="save(false)">
            保存草稿
          </el-button>
          <el-button type="primary" :icon="Upload" :loading="submitting" :disabled="!hasEditable" @click="save(true)">
            保存并提交审核
          </el-button>
        </div>
      </div>

      <el-table :data="rows" stripe row-key="enrollmentId" empty-text="该教学班暂无选课学生">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="studentName" label="姓名" width="96" />
        <el-table-column prop="studentClass" label="行政班" width="110" />
        <el-table-column label="平时成绩 (30%)" width="150" align="center">
          <template #default="{ row }">
            <el-input-number v-if="isEditable(row.status)" v-model="row.usualScore" :min="0" :max="100" :precision="1" :step="1"
              controls-position="right" size="small" style="width: 112px" placeholder="0-100" @change="dirty = true" />
            <span v-else>{{ row.usualScore ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="期末成绩 (70%)" width="150" align="center">
          <template #default="{ row }">
            <el-input-number v-if="isEditable(row.status)" v-model="row.examScore" :min="0" :max="100" :precision="1" :step="1"
              controls-position="right" size="small" style="width: 112px" placeholder="0-100" @change="dirty = true" />
            <span v-else>{{ row.examScore ?? '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="总评成绩" width="100" align="center">
          <template #default="{ row }">
            <span v-if="previewTotal(row) != null" class="total-num" :class="previewTotal(row) < 60 ? 'score-fail' : 'score-pass'">
              {{ previewTotal(row) }}
            </span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="绩点" width="80" align="center">
          <template #default="{ row }">
            <span v-if="previewPoint(row) != null">{{ previewPoint(row) }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="94" align="center">
          <template #default="{ row }">
            <el-tag :type="scoreStatusTag(row.status)" effect="light" round size="small">{{ scoreStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="备注 / 反馈" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.status === 3" class="reject-reason">{{ row.remark || '未填写驳回原因' }}</span>
            <span v-else-if="row.submitTime" class="text-muted">提交于 {{ row.submitTime }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, DocumentChecked, Download, InfoFilled, Refresh, Upload } from '@element-plus/icons-vue'
import request, { downloadFile } from '@/api/request'

const route = useRoute()
const router = useRouter()
const classId = Number(route.params.id)

const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const dirty = ref(false)
const info = ref(null)
const rows = ref([])

function isEditable(status) {
  return status === 0 || status === 3 || status === null || status === undefined
}

function statusText(s) {
  return { 1: '选课中', 2: '进行中', 3: '已结课' }[s] || '未知'
}

function statusTag(s) {
  return { 1: 'success', 2: 'primary', 3: 'info' }[s] || 'info'
}

function scoreStatusText(s) {
  return { 0: '草稿', 1: '待审核', 2: '已通过', 3: '已驳回' }[s] || '草稿'
}

function scoreStatusTag(s) {
  return { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[s] || 'info'
}

// 前端实时预览（与后端 ScoreUtil 规则一致）
function previewTotal(row) {
  const u = row.usualScore
  const e = row.examScore
  if (u === null || u === undefined || u === '' || e === null || e === undefined || e === '') {
    return row.status === 1 || row.status === 2 ? row.totalScore : null
  }
  return Math.round(Number(u) * 3 + Number(e) * 7) / 10
}

function previewPoint(row) {
  const t = previewTotal(row)
  if (t === null || t === undefined) return null
  if (t < 60) return '0.0'
  return Math.min(5, t / 10 - 5).toFixed(1)
}

const counts = computed(() => {
  const c = { total: rows.value.length, entered: 0, notEntered: 0, draft: 0, pending: 0, approved: 0, rejected: 0 }
  for (const r of rows.value) {
    const filled = r.usualScore !== null && r.usualScore !== undefined && r.examScore !== null && r.examScore !== undefined
    if (filled) c.entered++
    else c.notEntered++
    if (r.status === 1) c.pending++
    else if (r.status === 2) c.approved++
    else if (r.status === 3) c.rejected++
    else c.draft++
  }
  return c
})

const hasEditable = computed(() => rows.value.some((r) => isEditable(r.status)))

async function loadInfo() {
  const res = await request.get('/teacher/classes', { params: { page: 1, size: 100 } })
  const found = res.data.list.find((item) => item.info.id === classId)
  info.value = found ? found.info : null
}

async function load() {
  loading.value = true
  try {
    const res = await request.get(`/teacher/classes/${classId}/roster`)
    rows.value = (res.data || []).map((r) => ({
      ...r,
      usualScore: r.usualScore === null || r.usualScore === undefined ? null : Number(r.usualScore),
      examScore: r.examScore === null || r.examScore === undefined ? null : Number(r.examScore)
    }))
    dirty.value = false
  } finally {
    loading.value = false
  }
}

function validateEditable() {
  const invalid = []
  for (const r of rows.value) {
    if (!isEditable(r.status)) continue
    const u = r.usualScore
    const e = r.examScore
    const uFilled = u !== null && u !== undefined
    const eFilled = e !== null && e !== undefined
    if ((uFilled && (u < 0 || u > 100)) || (eFilled && (e < 0 || e > 100))) {
      invalid.push(`${r.studentName}：成绩须在 0-100 之间`)
    } else if (uFilled !== eFilled) {
      invalid.push(`${r.studentName}：平时成绩与期末成绩需同时填写`)
    }
  }
  return invalid
}

function buildItems() {
  return rows.value
    .filter((r) => isEditable(r.status))
    .filter((r) => r.usualScore !== null && r.usualScore !== undefined && r.examScore !== null && r.examScore !== undefined)
    .map((r) => ({ scoreId: r.scoreId, enrollmentId: r.enrollmentId, usualScore: r.usualScore, examScore: r.examScore }))
}

async function save(andSubmit) {
  const invalid = validateEditable()
  if (invalid.length) {
    ElMessage.warning(invalid[0])
    return
  }
  const items = buildItems()
  if (!items.length) {
    ElMessage.warning('请至少完整录入一名学生的平时与期末成绩')
    return
  }
  if (andSubmit) {
    const incomplete = rows.value.filter((r) => isEditable(r.status) &&
      (r.usualScore === null || r.usualScore === undefined || r.examScore === null || r.examScore === undefined))
    if (incomplete.length) {
      ElMessage.warning(`尚有 ${incomplete.length} 名学生未录入完整成绩（如 ${incomplete[0].studentName}），请全部录入后再提交审核`)
      return
    }
    try {
      await ElMessageBox.confirm(`确定保存并提交「${info.value?.className || ''}」全部 ${rows.value.length} 名学生的成绩吗？提交后将进入管理员审核流程，审核期间成绩不可修改。`, '提交审核', { type: 'warning' })
    } catch (e) {
      return
    }
    submitting.value = true
  } else {
    saving.value = true
  }
  try {
    if (dirty.value || andSubmit) {
      await request.put('/teacher/scores/save', { teachingClassId: classId, items })
    }
    if (andSubmit) {
      const res = await request.post(`/teacher/scores/${classId}/submit`)
      ElMessage.success(res.msg || '已提交审核')
    } else {
      ElMessage.success(`已保存 ${items.length} 条成绩（草稿）`)
    }
    await load()
  } finally {
    saving.value = false
    submitting.value = false
  }
}

function exportRoster() {
  downloadFile(`/teacher/classes/${classId}/export`, {}, `${info.value?.className || '教学班'}_成绩单.csv`)
}

onMounted(async () => {
  await Promise.all([loadInfo(), load()])
})
</script>

<style scoped>
.entry-head {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.title-block {
  flex: 1;
  min-width: 240px;
}

.title-block h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #1c2a3a;
}

.title-block h2 small {
  font-size: 14px;
  font-weight: 500;
  color: #5c6b7e;
  margin-left: 6px;
}

.title-block p {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin: 6px 0 0;
  font-size: 12.5px;
  color: #5c6b7e;
}

.head-actions {
  display: flex;
  gap: 8px;
}

.chips-row {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 10px;
}

.chip-card {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 14px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid #e9eef5;
}

.chip-card span {
  font-size: 12px;
  color: #5c6b7e;
}

.chip-card b {
  font-size: 20px;
  font-weight: 800;
  color: #1c2a3a;
}

.chip-card b.blue { color: #1f6fb2; }
.chip-card b.teal { color: #0f9b8e; }
.chip-card b.amber { color: #d98b1f; }
.chip-card b.danger { color: #d64545; }

.calc-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  color: #5c6b7e;
  line-height: 1.7;
  flex: 1;
  min-width: 280px;
}

.calc-tip b {
  color: #0d8579;
  font-weight: 600;
}

.action-btns {
  display: flex;
  gap: 8px;
}

.total-num {
  font-size: 15px;
  font-weight: 700;
}

.reject-reason {
  color: #c43c3c;
}

@media (max-width: 1024px) {
  .chips-row {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .chips-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .action-btns {
    width: 100%;
  }
}
</style>