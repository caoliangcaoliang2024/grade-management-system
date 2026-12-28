<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <h2>我的课表</h2>
        <p>{{ semesterName }} · 共 {{ list.length }} 门课程，合计 {{ totalCredits }} 学分</p>
      </div>
      <div class="head-actions">
        <el-select v-model="semesterId" placeholder="选择学期" style="width: 220px" @change="load">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name + (s.isCurrent === 1 ? '（当前学期）' : '')" :value="s.id" />
        </el-select>
        <div class="seg">
          <span :class="{ active: view === 'timetable' }" @click="view = 'timetable'">周课表</span>
          <span :class="{ active: view === 'list' }" @click="view = 'list'">课程清单</span>
        </div>
      </div>
    </div>

    <!-- 周课表视图 -->
    <div v-if="view === 'timetable'" class="gms-card">
      <div class="card-head">
        <h3>周课表</h3>
        <span class="card-sub">按上课星期排列，卡片内标注周次与节次</span>
      </div>
      <div class="timetable">
        <div class="tt-col" v-for="(day, idx) in DAYS" :key="idx">
          <div class="tt-head" :class="{ today: isToday(idx + 1) }">{{ day }}</div>
          <div class="tt-body">
            <div v-if="!byDay[idx + 1] || !byDay[idx + 1].length" class="tt-empty">无课</div>
            <div v-for="c in byDay[idx + 1]" :key="c.enrollmentId" class="tt-course" :style="{ borderLeftColor: colorOf(c.courseName) }">
              <div class="tt-course-name">{{ c.courseName }}</div>
              <div class="tt-line">{{ periodText(c) }} · {{ weekText(c) }}</div>
              <div class="tt-line">{{ c.teacherName }} · {{ c.location || '地点待定' }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 清单视图 -->
    <div v-else class="gms-card">
      <el-table :data="list" stripe empty-text="该学期暂无选课记录">
        <el-table-column prop="courseNo" label="课程编号" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="任课教师" width="96" />
        <el-table-column prop="credit" label="学分" width="70" align="center" />
        <el-table-column prop="courseType" label="课程性质" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="light" round :type="typeTag(row.courseType)">{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tcName" label="教学班" min-width="170" show-overflow-tooltip />
        <el-table-column label="上课时间" min-width="200">
          <template #default="{ row }">
            <div class="schedule-cell"><span>{{ row.scheduleText }}</span><small>{{ row.location || '地点待定' }}</small></div>
          </template>
        </el-table-column>
        <el-table-column label="选课状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.published === 1 ? 'success' : 'info'" effect="light" round size="small">
              {{ row.published === 1 ? '已完成' : '修读中' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import request from '@/api/request'

const DAYS = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const PALETTE = ['#2f8fd8', '#19b3a4', '#e8a23d', '#e07a5f', '#5b8fd9', '#7c9c4a', '#b07fd6', '#d98b1f']

const loading = ref(false)
const view = ref('timetable')
const semesters = ref([])
const semesterId = ref(null)
const list = ref([])

const semesterName = computed(() => {
  const s = semesters.value.find((x) => x.id === semesterId.value)
  return s ? s.name : '本学期'
})

const totalCredits = computed(() => list.value.reduce((sum, c) => sum + Number(c.credit || 0), 0))

const byDay = computed(() => {
  const map = {}
  for (const c of list.value) {
    const day = c.scheduleDay || 0
    if (!map[day]) map[day] = []
    map[day].push(c)
  }
  Object.values(map).forEach((arr) => arr.sort((a, b) => (a.startSection || 0) - (b.startSection || 0)))
  return map
})

function isToday(dayIdx) {
  // JS: 0=周日...6=周六 → 转成 周一=1
  const jsDay = new Date().getDay()
  const today = jsDay === 0 ? 7 : jsDay
  return today === dayIdx
}

function periodText(c) {
  return `第${c.startSection}-${c.endSection}节`
}

function weekText(c) {
  return `第${c.startWeek ?? 1}-${c.endWeek ?? 16}周`
}

function colorOf(name) {
  let hash = 0
  for (let i = 0; i < name.length; i++) hash = (hash * 31 + name.charCodeAt(i)) % 9973
  return PALETTE[hash % PALETTE.length]
}

function typeTag(t) {
  return { 公共基础: 'info', 专业必修: 'primary', 专业选修: 'success' }[t] || 'info'
}

async function load() {
  if (!semesterId.value) return
  loading.value = true
  try {
    const res = await request.get('/student/courses', { params: { semesterId: semesterId.value } })
    list.value = res.data
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const res = await request.get('/common/semesters')
  semesters.value = res.data
  const current = semesters.value.find((s) => s.isCurrent === 1) || semesters.value[0]
  semesterId.value = current ? current.id : null
  load()
})
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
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
  padding: 6px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: #5c6b7e;
  cursor: pointer;
  user-select: none;
}

.seg span.active {
  background: #fff;
  color: #1f6fb2;
  font-weight: 600;
  box-shadow: 0 1px 4px rgba(20, 60, 110, 0.12);
}

.timetable {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 10px;
}

.tt-col {
  border-radius: 12px;
  background: #f7f9fc;
  border: 1px solid #e9eef5;
  overflow: hidden;
  min-height: 180px;
}

.tt-head {
  text-align: center;
  padding: 9px 0;
  font-size: 13.5px;
  font-weight: 700;
  color: #33465c;
  background: #eef3f9;
}

.tt-head.today {
  background: linear-gradient(90deg, #2f8fd8, #1f6fb2);
  color: #fff;
}

.tt-body {
  padding: 10px 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tt-empty {
  text-align: center;
  font-size: 12px;
  color: #b1bccb;
  padding: 16px 0;
}

.tt-course {
  background: #fff;
  border-radius: 8px;
  border-left: 4px solid #2f8fd8;
  padding: 8px 9px;
  box-shadow: 0 1px 4px rgba(20, 50, 90, 0.06);
}

.tt-course-name {
  font-size: 13px;
  font-weight: 700;
  color: #1c2a3a;
  line-height: 1.4;
  margin-bottom: 3px;
}

.tt-line {
  font-size: 11.5px;
  color: #6b7a8d;
  line-height: 1.55;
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

@media (max-width: 1024px) {
  .timetable {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .timetable {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>