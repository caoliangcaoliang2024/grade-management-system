<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <h2>教务数据看板</h2>
        <p>当前学期：{{ dashboard.currentSemester?.name || '-' }} · 数据实时汇总自选课与成绩库</p>
      </div>
      <div class="head-actions">
        <el-button :icon="Refresh" @click="load">刷新数据</el-button>
        <el-button type="primary" :icon="Finished" @click="router.push('/score-audit')">
          待审核成绩（{{ dashboard.pendingAudit ?? 0 }}）
        </el-button>
      </div>
    </div>

    <!-- 核心规模指标 -->
    <div class="stat-grid">
      <div class="stat-card" v-for="card in statCards" :key="card.label">
        <div class="icon-wrap" :style="{ background: card.bg }">
          <el-icon><component :is="card.icon" /></el-icon>
        </div>
        <div class="meta">
          <div class="label">{{ card.label }}</div>
          <div class="value">{{ card.value }}</div>
          <div class="sub">{{ card.sub }}</div>
        </div>
      </div>
    </div>

    <!-- 成绩概览 + 分数段分布 -->
    <div class="grid-2">
      <div class="gms-card">
        <div class="card-head">
          <h3>成绩核心指标</h3>
          <el-tag effect="plain" round>全部已发布成绩</el-tag>
        </div>
        <div class="metric-grid">
          <div class="metric">
            <div class="m-value">{{ fmt(overall.avgScore, '分') }}</div>
            <div class="m-label">总评平均分</div>
            <div class="m-bar"><span :style="{ width: scorePercent(overall.avgScore) + '%' }"></span></div>
          </div>
          <div class="metric">
            <div class="m-value teal">{{ fmt(overall.passRate, '%') }}</div>
            <div class="m-label">及格率（≥60分）</div>
            <div class="m-bar teal"><span :style="{ width: (overall.passRate || 0) + '%' }"></span></div>
          </div>
          <div class="metric">
            <div class="m-value amber">{{ fmt(overall.excellentRate, '%') }}</div>
            <div class="m-label">优秀率（≥90分）</div>
            <div class="m-bar amber"><span :style="{ width: (overall.excellentRate || 0) + '%' }"></span></div>
          </div>
          <div class="metric">
            <div class="m-value">{{ overall.scoreCount ?? 0 }}</div>
            <div class="m-label">已发布成绩记录数</div>
            <div class="m-sub">最高 {{ overall.maxScore ?? '-' }} 分 / 最低 {{ overall.minScore ?? '-' }} 分</div>
          </div>
        </div>
        <div class="current-strip">
          <div class="strip-title">本学期概况</div>
          <div class="strip-items">
            <div><span>已发布</span><b>{{ currentOverview.scoreCount || 0 }}</b></div>
            <div><span>平均分</span><b>{{ currentOverview.avgScore ?? '-' }}</b></div>
            <div><span>及格率</span><b>{{ currentOverview.passRate ?? '-' }}%</b></div>
            <div><span>待审核</span><b class="warn">{{ dashboard.pendingAudit ?? 0 }}</b></div>
            <div><span>已驳回</span><b class="danger">{{ dashboard.rejectedCount ?? 0 }}</b></div>
          </div>
        </div>
      </div>

      <div class="gms-card">
        <div class="card-head">
          <h3>本学期成绩分布</h3>
          <span class="card-sub">按总评成绩五级分段统计</span>
        </div>
        <BaseChart :option="distributionOption" height="290px" />
      </div>
    </div>

    <!-- 学院平均分 + 学期趋势 -->
    <div class="grid-2">
      <div class="gms-card">
        <div class="card-head">
          <h3>各学院成绩对比</h3>
          <span class="card-sub">平均分与及格率</span>
        </div>
        <BaseChart :option="collegeOption" height="300px" />
      </div>
      <div class="gms-card">
        <div class="card-head">
          <h3>学期成绩趋势</h3>
          <span class="card-sub">平均分 / 及格率</span>
        </div>
        <BaseChart :option="trendOption" height="300px" />
      </div>
    </div>

    <!-- 课程排行 -->
    <div class="gms-card">
      <div class="card-head">
        <h3>课程平均分排行 TOP {{ topCourses.length }}</h3>
        <span class="card-sub">基于全部已发布成绩，仅统计选课人数 ≥ 5 的课程</span>
      </div>
      <BaseChart :option="topOption" height="320px" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Finished, Refresh } from '@element-plus/icons-vue'
import request from '@/api/request'
import BaseChart from '@/components/BaseChart.vue'

const router = useRouter()
const loading = ref(false)
const dashboard = reactive({})

const overall = computed(() => dashboard.overall || {})
const currentOverview = computed(() => dashboard.currentOverview || {})
const topCourses = computed(() => (dashboard.topCourses || []).filter((c) => Number(c.count) >= 5))

const statCards = computed(() => {
  const c = dashboard.counts || {}
  return [
    { label: '在籍学生', value: c.studentCount ?? '-', sub: `${c.classCount ?? 0} 个行政班 · ${c.majorCount ?? 0} 个专业`, icon: 'User', bg: 'linear-gradient(135deg,#2f8fd8,#1f6fb2)' },
    { label: '授课教师', value: c.teacherCount ?? '-', sub: `${c.collegeCount ?? 0} 个学院`, icon: 'Avatar', bg: 'linear-gradient(135deg,#19b3a4,#0f8f84)' },
    { label: '课程总数', value: c.courseCount ?? '-', sub: '公共基础 / 必修 / 选修', icon: 'Reading', bg: 'linear-gradient(135deg,#e8a23d,#d98b1f)' },
    { label: '教学班', value: c.teachingClassCount ?? '-', sub: '含历史学期开课', icon: 'Collection', bg: 'linear-gradient(135deg,#5b8fd9,#3d6fc0)' },
    { label: '选课人次', value: c.enrollmentCount ?? '-', sub: '有效选课记录', icon: 'Tickets', bg: 'linear-gradient(135deg,#e07a5f,#c95f45)' }
  ]
})

function fmt(v, unit = '') {
  return v === null || v === undefined ? '-' : `${v}${unit}`
}

function scorePercent(v) {
  if (!v) return 0
  return Math.min(100, Number(v))
}

const distributionOption = computed(() => {
  const data = dashboard.distribution || []
  const palette = { '优秀(90-100)': '#0f9b8e', '良好(80-89)': '#2f8fd8', '中等(70-79)': '#6aa9de', '及格(60-69)': '#d98b1f', '不及格(<60)': '#d64545' }
  return {
    tooltip: { trigger: 'item', formatter: '{b}<br/>人数：{c}（{d}%）' },
    legend: { bottom: 0, icon: 'circle', textStyle: { color: '#5c6b7e', fontSize: 12 } },
    series: [
      {
        type: 'pie',
        radius: ['48%', '72%'],
        center: ['50%', '44%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { formatter: '{b|{b}}\n{d|{d}%}', rich: { b: { fontSize: 11, color: '#5c6b7e', lineHeight: 18 }, d: { fontSize: 13, fontWeight: 700, color: '#1c2a3a' } } },
        data: data.map((d) => ({ name: d.name, value: Number(d.value), itemStyle: { color: palette[d.name] || '#8fb7d8' } }))
      }
    ]
  }
})

const collegeOption = computed(() => {
  const data = dashboard.collegeStats || []
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { top: 0, textStyle: { color: '#5c6b7e' } },
    grid: { left: 10, right: 16, top: 36, bottom: 6, containLabel: true },
    xAxis: { type: 'category', data: data.map((d) => d.name), axisLabel: { color: '#5c6b7e', interval: 0, fontSize: 11 }, axisLine: { lineStyle: { color: '#d9e2ec' } } },
    yAxis: [
      { type: 'value', name: '平均分', min: 60, max: 100, splitLine: { lineStyle: { color: '#eef2f7' } }, axisLabel: { color: '#8a97a8' } }
    ],
    series: [
      {
        name: '平均分',
        type: 'bar',
        barWidth: 26,
        data: data.map((d) => Number(d.avgScore)),
        itemStyle: { borderRadius: [8, 8, 0, 0], color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#2f8fd8' }, { offset: 1, color: '#1f6fb2' }] } },
        label: { show: true, position: 'top', color: '#1c2a3a', fontWeight: 600 }
      },
      {
        name: '及格率(%)',
        type: 'line',
        yAxisIndex: 0,
        smooth: true,
        symbolSize: 8,
        data: data.map((d) => Number(d.passRate)),
        lineStyle: { color: '#0f9b8e', width: 2.5 },
        itemStyle: { color: '#0f9b8e' }
      }
    ]
  }
})

const trendOption = computed(() => {
  const data = dashboard.trend || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { top: 0, textStyle: { color: '#5c6b7e' } },
    grid: { left: 10, right: 20, top: 36, bottom: 6, containLabel: true },
    xAxis: { type: 'category', data: data.map((d) => d.semester.replace('学年', '\n')), axisLabel: { color: '#5c6b7e', fontSize: 11, lineHeight: 15 }, axisLine: { lineStyle: { color: '#d9e2ec' } } },
    yAxis: [
      { type: 'value', name: '平均分', min: 60, max: 100, splitLine: { lineStyle: { color: '#eef2f7' } }, axisLabel: { color: '#8a97a8' } },
      { type: 'value', name: '及格率%', min: 70, max: 100, splitLine: { show: false }, axisLabel: { color: '#8a97a8' } }
    ],
    series: [
      {
        name: '平均分',
        type: 'line',
        smooth: true,
        symbolSize: 9,
        data: data.map((d) => Number(d.avgScore)),
        lineStyle: { width: 3, color: '#1f6fb2' },
        itemStyle: { color: '#1f6fb2', borderWidth: 3, borderColor: '#fff' },
        areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(47,143,216,0.28)' }, { offset: 1, color: 'rgba(47,143,216,0.02)' }] } },
        label: { show: true, color: '#1f6fb2', fontWeight: 700 }
      },
      {
        name: '及格率(%)',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbolSize: 8,
        data: data.map((d) => Number(d.passRate)),
        lineStyle: { width: 2.5, type: 'dashed', color: '#0f9b8e' },
        itemStyle: { color: '#0f9b8e' }
      }
    ]
  }
})

const topOption = computed(() => {
  const data = [...topCourses.value].reverse()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 10, right: 48, top: 10, bottom: 6, containLabel: true },
    xAxis: { type: 'value', min: 60, max: 100, splitLine: { lineStyle: { color: '#eef2f7' } }, axisLabel: { color: '#8a97a8' } },
    yAxis: { type: 'category', data: data.map((d) => d.name), axisLabel: { color: '#33465c', fontSize: 12 }, axisLine: { lineStyle: { color: '#d9e2ec' } } },
    series: [
      {
        type: 'bar',
        barWidth: 16,
        data: data.map((d) => Number(d.avgScore)),
        itemStyle: { borderRadius: [0, 8, 8, 0], color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#1f6fb2' }, { offset: 1, color: '#19b3a4' }] } },
        label: { show: true, position: 'right', formatter: '{c} 分', color: '#1c2a3a', fontWeight: 600 },
        showBackground: true,
        backgroundStyle: { color: '#f1f5fa', borderRadius: 8 }
      }
    ]
  }
})

async function load() {
  loading.value = true
  try {
    const res = await request.get('/admin/dashboard')
    Object.assign(dashboard, res.data)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 10px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  gap: 10px;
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

.grid-2 {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.metric {
  padding: 14px 16px;
  border-radius: 12px;
  background: #f7f9fc;
  border: 1px solid #edf1f6;
}

.m-value {
  font-size: 26px;
  font-weight: 800;
  color: #1f6fb2;
}

.m-value.teal { color: #0f9b8e; }
.m-value.amber { color: #d98b1f; }

.m-label {
  font-size: 12.5px;
  color: #5c6b7e;
  margin-top: 2px;
}

.m-sub {
  font-size: 12px;
  color: #8a97a8;
  margin-top: 8px;
}

.m-bar {
  margin-top: 10px;
  height: 6px;
  border-radius: 4px;
  background: #e3ebf4;
  overflow: hidden;
}

.m-bar span {
  display: block;
  height: 100%;
  border-radius: 4px;
  background: linear-gradient(90deg, #2f8fd8, #1f6fb2);
}

.m-bar.teal span { background: linear-gradient(90deg, #19b3a4, #0f9b8e); }
.m-bar.amber span { background: linear-gradient(90deg, #e8a23d, #d98b1f); }

.current-strip {
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 12px;
  background: linear-gradient(120deg, #0d2a47, #12506e);
  color: #fff;
}

.strip-title {
  font-size: 12px;
  color: #9fc1dd;
  margin-bottom: 10px;
  letter-spacing: 1px;
}

.strip-items {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 8px;
}

.strip-items div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.strip-items span {
  font-size: 11.5px;
  color: #9fc1dd;
}

.strip-items b {
  font-size: 18px;
  font-weight: 700;
}

.strip-items b.warn { color: #ffd166; }
.strip-items b.danger { color: #ff8f8f; }

@media (max-width: 1024px) {
  .grid-2 {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .metric-grid {
    grid-template-columns: 1fr;
  }

  .strip-items {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    row-gap: 12px;
  }

  .head-actions {
    width: 100%;
  }
}
</style>