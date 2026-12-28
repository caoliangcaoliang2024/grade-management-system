<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <h2>成绩查询</h2>
        <p>仅展示任课教师提交且经管理员审核通过后正式发布的成绩</p>
      </div>
      <div class="head-actions">
        <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 220px" @change="loadScores">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-button :icon="Tickets" type="primary" plain @click="router.push('/student/transcript')">查看成绩单</el-button>
      </div>
    </div>

    <!-- 学业概况 -->
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">已修读课程</div>
        <div class="kpi-value">{{ overall.courseCount ?? 0 }} <small>门</small></div>
        <div class="kpi-sub">累计已发布成绩</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">已获学分</div>
        <div class="kpi-value teal">{{ overall.earnedCredits ?? 0 }} <small>/ {{ overall.totalCredits ?? 0 }} 学分</small></div>
        <div class="kpi-sub">总评 ≥ 60 分计入获得学分</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">平均绩点（GPA）</div>
        <div class="kpi-value blue">{{ overall.gpa ?? '-' }}</div>
        <div class="kpi-sub">按学分加权，5 分制</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">班级排名</div>
        <div class="kpi-value amber">{{ rankText }}</div>
        <div class="kpi-sub">按 GPA 在行政班内排名（并列同名次）</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">平均分</div>
        <div class="kpi-value">{{ overall.avgScore ?? '-' }}</div>
        <div class="kpi-sub">全部已发布课程总评均值</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">不及格课程</div>
        <div class="kpi-value danger">{{ overall.failCount ?? 0 }} <small>门</small></div>
        <div class="kpi-sub">总评低于 60 分</div>
      </div>
    </div>

    <div class="gms-card">
      <div class="card-head">
        <h3>{{ semesterTitle }} 成绩</h3>
        <span class="card-sub">共 {{ scores.length }} 门课程 · 合计 {{ semesterCredits }} 学分</span>
      </div>
      <el-table :data="scores" stripe empty-text="该学期暂无已发布成绩">
        <el-table-column prop="courseNo" label="课程编号" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="任课教师" width="96" />
        <el-table-column prop="credit" label="学分" width="70" align="center" />
        <el-table-column prop="courseType" label="课程性质" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="light" round :type="typeTag(row.courseType)">{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="usualScore" label="平时(30%)" width="96" align="center">
          <template #default="{ row }">{{ row.usualScore ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="examScore" label="期末(70%)" width="96" align="center">
          <template #default="{ row }">{{ row.examScore ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="总评" width="86" align="center">
          <template #default="{ row }">
            <span class="total" :class="Number(row.totalScore) < 60 ? 'score-fail' : 'score-pass'">{{ row.totalScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="76" align="center">
          <template #default="{ row }">{{ row.gradePoint }}</template>
        </el-table-column>
        <el-table-column label="结果" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="Number(row.totalScore) >= 60 ? 'success' : 'danger'" effect="light" round size="small">
              {{ Number(row.totalScore) >= 60 ? '通过' : '不及格' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Tickets } from '@element-plus/icons-vue'
import request from '@/api/request'

const router = useRouter()
const loading = ref(false)
const semesters = ref([])
const semesterId = ref(null)
const scores = ref([])
const dashboard = ref({})

const overall = computed(() => dashboard.value.overall || {})

const rankText = computed(() => {
  const rank = dashboard.value.classRank
  const size = dashboard.value.classSize
  if (!rank || !size) return '-'
  return `第 ${rank} 名 / ${size} 人`
})

const semesterTitle = computed(() => {
  if (!semesterId.value) return '全部学期'
  return semesters.value.find((s) => s.id === semesterId.value)?.name || '全部学期'
})

const semesterCredits = computed(() => scores.value.reduce((sum, s) => sum + Number(s.credit || 0), 0))

function typeTag(t) {
  return { 公共基础: 'info', 专业必修: 'primary', 专业选修: 'success' }[t] || 'info'
}

async function loadScores() {
  loading.value = true
  try {
    const res = await request.get('/student/scores', { params: { semesterId: semesterId.value || null } })
    scores.value = res.data
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const [dash, se] = await Promise.all([request.get('/student/dashboard'), request.get('/common/semesters')])
  dashboard.value = dash.data
  semesters.value = se.data
  const current = semesters.value.find((s) => s.isCurrent === 1)
  semesterId.value = current ? current.id : null
  loadScores()
})
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 12px;
}

.kpi-card {
  padding: 16px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid #e9eef5;
  box-shadow: 0 2px 10px rgba(20, 50, 90, 0.04);
}

.kpi-label {
  font-size: 12.5px;
  color: #5c6b7e;
}

.kpi-value {
  font-size: 26px;
  font-weight: 800;
  color: #1c2a3a;
  margin: 6px 0 4px;
  line-height: 1.2;
}

.kpi-value small {
  font-size: 12px;
  font-weight: 500;
  color: #8a97a8;
}

.kpi-value.teal { color: #0f9b8e; }
.kpi-value.blue { color: #1f6fb2; }
.kpi-value.amber { color: #d98b1f; }
.kpi-value.danger { color: #d64545; }

.kpi-sub {
  font-size: 11.5px;
  color: #8a97a8;
  line-height: 1.4;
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

.total {
  font-size: 15px;
  font-weight: 700;
}

@media (max-width: 1200px) {
  .kpi-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>