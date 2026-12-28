<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>选课中心</h2>
        <p>
          当前学期：{{ currentSemester?.name || '-' }} · 已选 {{ myCount }} 门课程（{{ myCredits }} 学分）
        </p>
      </div>
      <div class="head-actions">
        <el-input v-model="keyword" placeholder="搜索课程名称 / 编号 / 教师" clearable :prefix-icon="Search" style="width: 260px" @keyup.enter="loadAvailable" @clear="loadAvailable" />
        <el-button type="primary" :icon="Search" @click="loadAvailable">搜索</el-button>
      </div>
    </div>

    <el-alert type="info" :closable="false" show-icon class="rule-tip"
      title="选课规则：仅可选择当前学期处于“选课中”的教学班；不可重复选择同一课程（含已修读通过的课程）；上课时间冲突、名额已满的教学班不可选；成绩已录入或进入审核流程的课程不可退课。" />

    <!-- 已选课程（本学期） -->
    <div class="gms-card">
      <div class="card-head">
        <h3>本学期已选课程</h3>
        <span class="card-sub">退课需在选课阶段且成绩尚未录入</span>
      </div>
      <el-table :data="myCourses" stripe empty-text="本学期尚未选课，快去下方挑选吧">
        <el-table-column prop="courseNo" label="课程编号" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="170" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="教师" width="86" />
        <el-table-column label="学分/性质" width="130" align="center">
          <template #default="{ row }">{{ row.credit }} 学分 · {{ row.courseType }}</template>
        </el-table-column>
        <el-table-column label="上课时间地点" min-width="210">
          <template #default="{ row }">
            <div class="schedule-cell"><span>{{ row.scheduleText }}</span><small>{{ row.location || '地点待定' }}</small></div>
          </template>
        </el-table-column>
        <el-table-column label="成绩状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="scoreTag(row.scoreStatus)" effect="light" round size="small">{{ scoreText(row.scoreStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="danger" :icon="Delete" @click="drop(row)">退课</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 可选教学班 -->
    <div class="gms-card" v-loading="loading">
      <div class="card-head">
        <h3>可选教学班</h3>
        <div class="seg">
          <span :class="{ active: filter === 'all' }" @click="filter = 'all'">全部 ({{ available.length }})</span>
          <span :class="{ active: filter === 'open' }" @click="filter = 'open'">可选 ({{ openCount }})</span>
          <span :class="{ active: filter === 'enrolled' }" @click="filter = 'enrolled'">已选 ({{ myCount }})</span>
        </div>
      </div>

      <div class="course-grid" v-if="filteredList.length">
        <div class="course-card" v-for="c in filteredList" :key="c.teachingClassId" :class="{ disabled: !canEnroll(c) && !c.enrolled }">
          <div class="cc-head">
            <div>
              <div class="cc-no">{{ c.courseNo }}</div>
              <h4>{{ c.courseName }}</h4>
            </div>
            <el-tag size="small" :type="typeTag(c.courseType)" effect="light" round>{{ c.courseType }}</el-tag>
          </div>
          <div class="cc-meta">
            <div><el-icon><User /></el-icon>{{ c.teacherName }} · {{ c.tcName }}</div>
            <div><el-icon><Clock /></el-icon>{{ c.scheduleText }}</div>
            <div><el-icon><Location /></el-icon>{{ c.location || '地点待定' }}</div>
            <div><el-icon><Medal /></el-icon>{{ c.credit }} 学分</div>
          </div>
          <div class="cc-progress">
            <div class="cc-progress-head">
              <span>容量</span>
              <span :class="{ full: c.full }">{{ c.enrolledCount }} / {{ c.capacity }}</span>
            </div>
            <el-progress :percentage="Math.min(100, Math.round((c.enrolledCount / c.capacity) * 100))" :stroke-width="6" :show-text="false"
              :color="c.full ? '#d64545' : '#2f8fd8'" />
          </div>
          <div class="cc-foot">
            <div class="cc-status">
              <template v-if="c.enrolled"><el-tag size="small" type="success" effect="light" round>已选</el-tag></template>
              <template v-else-if="c.sameCourse"><el-tag size="small" type="info" effect="light" round>已修读 / 本学期已选该课程</el-tag></template>
              <template v-else-if="c.conflict"><el-tag size="small" type="danger" effect="light" round>时间冲突</el-tag></template>
              <template v-else-if="c.full"><el-tag size="small" type="warning" effect="light" round>名额已满</el-tag></template>
              <template v-else><el-tag size="small" type="primary" effect="light" round>可选</el-tag></template>
            </div>
            <el-button v-if="c.enrolled" type="danger" plain size="small" :loading="acting === c.teachingClassId" @click="dropByTc(c)">退课</el-button>
            <el-button v-else type="primary" size="small" :disabled="!canEnroll(c)" :loading="acting === c.teachingClassId" @click="enroll(c)">选课</el-button>
          </div>
          <div v-if="c.conflict && c.conflictWith && !c.enrolled" class="conflict-note">与 {{ c.conflictWith }} 冲突</div>
        </div>
      </div>
      <el-empty v-else :description="filter === 'enrolled' ? '尚未选择任何教学班' : '没有符合条件的教学班'" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, Delete, Location, Medal, Search, User } from '@element-plus/icons-vue'
import request from '@/api/request'

const loading = ref(false)
const acting = ref(null)
const keyword = ref('')
const filter = ref('all')
const currentSemester = ref(null)
const available = ref([])
const myCourses = ref([])

const myCount = computed(() => myCourses.value.length)
const myCredits = computed(() => myCourses.value.reduce((s, c) => s + Number(c.credit || 0), 0))

function canEnroll(c) {
  return !c.enrolled && !c.sameCourse && !c.conflict && !c.full
}

const openCount = computed(() => available.value.filter(canEnroll).length)

const filteredList = computed(() => {
  if (filter.value === 'open') return available.value.filter(canEnroll)
  if (filter.value === 'enrolled') return available.value.filter((c) => c.enrolled)
  return available.value
})

function typeTag(t) {
  return { 公共基础: 'info', 专业必修: 'primary', 专业选修: 'success' }[t] || 'info'
}

function scoreText(s) {
  return { 0: '未录入', 1: '待审核', 2: '已发布', 3: '已驳回' }[s] || '未录入'
}

function scoreTag(s) {
  return { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[s] || 'info'
}

async function loadCurrent() {
  const res = await request.get('/common/current-semester')
  currentSemester.value = res.data
}

async function loadAvailable() {
  loading.value = true
  try {
    const res = await request.get('/student/available-courses', { params: { keyword: keyword.value || null } })
    available.value = res.data
  } finally {
    loading.value = false
  }
}

async function loadMine() {
  const res = await request.get('/student/courses')
  myCourses.value = res.data
}

async function refreshAll() {
  await Promise.all([loadAvailable(), loadMine()])
}

async function enroll(c) {
  acting.value = c.teachingClassId
  try {
    await request.post('/student/enrollments', { teachingClassId: c.teachingClassId })
    ElMessage.success(`选课成功：《${c.courseName}》`)
    await refreshAll()
  } finally {
    acting.value = null
  }
}

async function drop(row) {
  try {
    await ElMessageBox.confirm(`确定退选《${row.courseName}》（${row.tcName}）吗？退课后名额将释放给其他同学。`, '退课确认', { type: 'warning' })
    await request.delete(`/student/enrollments/${row.enrollmentId}`)
    ElMessage.success('退课成功')
    await refreshAll()
  } catch (e) {
    // 取消或失败
  }
}

async function dropByTc(c) {
  const mine = myCourses.value.find((m) => m.teachingClassId === c.teachingClassId)
  if (!mine) {
    ElMessage.warning('未找到对应选课记录，请刷新后重试')
    return
  }
  acting.value = c.teachingClassId
  try {
    await drop(mine)
  } finally {
    acting.value = null
  }
}

onMounted(() => {
  loadCurrent()
  refreshAll()
})
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.rule-tip {
  border-radius: 12px;
  background: #eef5fb;
  border: 1px solid #d6e6f5;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  gap: 10px;
  flex-wrap: wrap;
}

.card-head h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #1c2a3a;
}

.card-sub {
  font-size: 12px;
  color: #8a97a8;
}

.seg {
  display: flex;
  gap: 4px;
  padding: 3px;
  border-radius: 10px;
  background: #f1f5fa;
}

.seg span {
  padding: 5px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: #5c6b7e;
  cursor: pointer;
  user-select: none;
  transition: all 0.15s;
}

.seg span.active {
  background: #fff;
  color: #1f6fb2;
  font-weight: 600;
  box-shadow: 0 1px 4px rgba(20, 60, 110, 0.12);
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(310px, 1fr));
  gap: 16px;
}

.course-card {
  display: flex;
  flex-direction: column;
  gap: 11px;
  padding: 18px;
  border-radius: 16px;
  background: linear-gradient(180deg, #ffffff, #f7fafd);
  border: 1px solid #e3ebf4;
  transition: box-shadow 0.2s, transform 0.2s;
}

.course-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 24px rgba(20, 60, 110, 0.1);
}

.course-card.disabled {
  background: #fafbfc;
  opacity: 0.88;
}

.cc-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
}

.cc-no {
  font-size: 12px;
  color: #8a97a8;
  letter-spacing: 0.5px;
}

.cc-head h4 {
  margin: 2px 0 0;
  font-size: 16px;
  font-weight: 700;
  color: #1c2a3a;
}

.cc-meta {
  display: grid;
  grid-template-columns: 1fr;
  gap: 6px;
  font-size: 13px;
  color: #5c6b7e;
}

.cc-meta div {
  display: flex;
  align-items: center;
  gap: 6px;
}

.cc-progress-head {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #5c6b7e;
  margin-bottom: 5px;
}

.cc-progress-head .full {
  color: #d64545;
  font-weight: 600;
}

.cc-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 2px;
}

.conflict-note {
  font-size: 12px;
  color: #c43c3c;
  background: #fbe9e9;
  padding: 6px 10px;
  border-radius: 8px;
  line-height: 1.5;
}

.schedule-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.5;
}

.schedule-cell small {
  font-size: 12px;
  color: #8a97a8;
}

@media (max-width: 768px) {
  .head-actions {
    width: 100%;
    flex-wrap: wrap;
  }
}
</style>