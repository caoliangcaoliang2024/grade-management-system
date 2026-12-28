<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <h2>我的成绩单</h2>
        <p>汇总全部已发布成绩，按学期展示修读课程、学分、总评与绩点</p>
      </div>
      <div class="head-actions">
        <el-button type="primary" :icon="Download" @click="exportCsv">导出成绩单 (CSV)</el-button>
      </div>
    </div>

    <!-- 学生信息抬头 -->
    <div class="gms-card sheet-head">
      <div class="stu-info">
        <div class="avatar">{{ (student.name || '同').slice(0, 1) }}</div>
        <div>
          <h3>{{ student.name || '-' }} <span>{{ student.studentNo || '' }}</span></h3>
          <p>{{ student.collegeName }} · {{ student.majorName }} · {{ student.className }}（{{ student.grade }} 级）</p>
        </div>
      </div>
      <div class="head-stats">
        <div><span>已修课程</span><b>{{ overall.courseCount ?? 0 }} 门</b></div>
        <div><span>已获学分</span><b class="teal">{{ overall.earnedCredits ?? 0 }} / {{ overall.totalCredits ?? 0 }}</b></div>
        <div><span>平均绩点</span><b class="blue">{{ overall.gpa ?? '-' }}</b></div>
        <div><span>平均分</span><b>{{ overall.avgScore ?? '-' }}</b></div>
        <div><span>班级排名</span><b class="amber">{{ rankText }}</b></div>
      </div>
    </div>

    <!-- 学期汇总 -->
    <div class="gms-card">
      <div class="card-head">
        <h3>学期汇总</h3>
        <span class="card-sub">各学期平均分、获得学分与绩点</span>
      </div>
      <div class="sem-grid" v-if="semesters.length">
        <div class="sem-card" v-for="s in semesters" :key="s.semesterId">
          <div class="sem-name">{{ s.semesterName }}</div>
          <div class="sem-items">
            <div><span>修读课程</span><b>{{ s.courseCount }} 门</b></div>
            <div><span>平均分</span><b>{{ s.avgScore ?? '-' }}</b></div>
            <div><span>获得学分</span><b>{{ s.earnedCredits ?? 0 }}</b></div>
            <div><span>学期绩点</span><b class="blue">{{ s.gpa ?? '-' }}</b></div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无已发布成绩" :image-size="70" />
    </div>

    <!-- 分学期成绩明细 -->
    <div class="gms-card" v-for="group in groupedItems" :key="group.code">
      <div class="card-head">
        <h3>{{ group.name }}</h3>
        <span class="card-sub">共 {{ group.rows.length }} 门 · {{ groupCredits(group.rows) }} 学分 · 平均分 {{ groupAvg(group.rows) }}</span>
      </div>
      <el-table :data="group.rows" stripe>
        <el-table-column prop="courseNo" label="课程编号" width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="teacherName" label="任课教师" width="96" />
        <el-table-column prop="courseType" label="课程性质" width="100" align="center" />
        <el-table-column prop="credit" label="学分" width="70" align="center" />
        <el-table-column prop="usualScore" label="平时" width="74" align="center" />
        <el-table-column prop="examScore" label="期末" width="74" align="center" />
        <el-table-column label="总评" width="80" align="center">
          <template #default="{ row }">
            <span class="total" :class="Number(row.totalScore) < 60 ? 'score-fail' : 'score-pass'">{{ row.totalScore }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="74" align="center" />
        <el-table-column label="结果" width="86" align="center">
          <template #default="{ row }">
            <el-tag :type="Number(row.totalScore) >= 60 ? 'success' : 'danger'" effect="light" round size="small">
              {{ Number(row.totalScore) >= 60 ? '通过' : '不及格' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-empty v-if="!groupedItems.length && !loading" description="暂无成绩单数据" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import request, { downloadFile } from '@/api/request'

const loading = ref(false)
const transcript = ref({})

const student = computed(() => transcript.value.student || {})
const overall = computed(() => transcript.value.overall || {})
const semesters = computed(() => transcript.value.semesters || [])
const items = computed(() => transcript.value.items || [])

const rankText = computed(() => {
  const rank = transcript.value.rank
  const size = transcript.value.classSize
  if (!rank || !size) return '-'
  return `${rank} / ${size}`
})

const groupedItems = computed(() => {
  const map = new Map()
  for (const it of items.value) {
    const code = it.semesterCode || 'other'
    if (!map.has(code)) map.set(code, { code, name: it.semesterCode || '其他学期', rows: [] })
    map.get(code).rows.push(it)
  }
  return [...map.values()].sort((a, b) => a.code.localeCompare(b.code))
})

function groupCredits(rows) {
  return rows.reduce((sum, r) => sum + Number(r.credit || 0), 0)
}

function groupAvg(rows) {
  if (!rows.length) return '-'
  return (rows.reduce((sum, r) => sum + Number(r.totalScore || 0), 0) / rows.length).toFixed(1)
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/student/transcript')
    transcript.value = res.data
  } finally {
    loading.value = false
  }
}

function exportCsv() {
  downloadFile('/student/transcript/export', {}, '成绩单.csv')
  ElMessage.success('成绩单导出成功')
}

onMounted(load)
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 10px;
}

.sheet-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  background: linear-gradient(120deg, #0d2a47 0%, #12506e 100%);
  color: #fff;
  border: none;
}

.stu-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 800;
}

.stu-info h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
}

.stu-info h3 span {
  font-size: 13px;
  font-weight: 500;
  color: #a9c9e3;
  margin-left: 8px;
}

.stu-info p {
  margin: 6px 0 0;
  font-size: 13px;
  color: #c3daee;
}

.head-stats {
  display: flex;
  gap: 22px;
  flex-wrap: wrap;
}

.head-stats div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.head-stats span {
  font-size: 12px;
  color: #a9c9e3;
}

.head-stats b {
  font-size: 18px;
  font-weight: 800;
}

.head-stats b.teal { color: #6fe3d6; }
.head-stats b.blue { color: #8fc6ff; }
.head-stats b.amber { color: #ffd166; }

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  gap: 8px;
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

.sem-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}

.sem-card {
  padding: 16px;
  border-radius: 14px;
  background: linear-gradient(180deg, #fbfdff, #f4f8fc);
  border: 1px solid #e3ebf4;
}

.sem-name {
  font-size: 14px;
  font-weight: 700;
  color: #1c2a3a;
  margin-bottom: 12px;
}

.sem-items {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.sem-items div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.sem-items span {
  font-size: 12px;
  color: #8a97a8;
}

.sem-items b {
  font-size: 16px;
  font-weight: 700;
  color: #1c2a3a;
}

.sem-items b.blue { color: #1f6fb2; }

.total {
  font-size: 15px;
  font-weight: 700;
}

@media (max-width: 768px) {
  .head-stats {
    gap: 14px;
  }
}
</style>