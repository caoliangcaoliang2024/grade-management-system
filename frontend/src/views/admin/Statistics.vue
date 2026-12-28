<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <h2>统计分析</h2>
        <p>基于已审核通过并发布的成绩，多维度透视学院、课程与学期表现</p>
      </div>
      <div class="head-actions">
        <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 220px" @change="load">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="gms-card kpi-row">
      <div class="kpi">
        <span>统计范围</span>
        <b>{{ semesterName }}</b>
      </div>
      <div class="kpi">
        <span>已发布成绩条数</span>
        <b>{{ totalScores }}</b>
      </div>
      <div class="kpi">
        <span>及格率（≥60）</span>
        <b class="teal">{{ passRate }}%</b>
      </div>
      <div class="kpi">
        <span>优秀率（≥90）</span>
        <b class="amber">{{ excellentRate }}%</b>
      </div>
      <div class="kpi">
        <span>不及格人次</span>
        <b class="danger">{{ failCount }}</b>
      </div>
    </div>

    <div class="grid-2">
      <div class="gms-card">
        <div class="card-head">
          <h3>各学院平均分与及格率</h3>
          <span class="card-sub">按开课学院归属统计</span>
        </div>
        <BaseChart :option="collegeOption" height="310px" />
      </div>
      <div class="gms-card">
        <div class="card-head">
          <h3>成绩等级分布</h3>
          <span class="card-sub">优秀 / 良好 / 中等 / 及格 / 不及格</span>
        </div>
        <BaseChart :option="distributionOption" height="310px" />
      </div>
    </div>

    <div class="grid-2">
      <div class="gms-card">
        <div class="card-head">
          <h3>课程平均分排行 TOP 10</h3>
          <span class="card-sub">全部学期已发布成绩</span>
        </div>
        <BaseChart :option="topOption" height="360px" />
      </div>
      <div class="gms-card">
        <div class="card-head">
          <h3>各学期成绩趋势</h3>
          <span class="card-sub">平均分与及格率变化</span>
        </div>
        <BaseChart :option="trendOption" height="360px" />
      </div>
    </div>

    <div class="gms-card">
      <div class="card-head">
        <h3>学院成绩明细</h3>
        <span class="card-sub">{{ semesterName }}</span>
      </div>
      <el-table :data="collegeStats" stripe empty-text="该学期暂无已发布成绩">
        <el-table-column prop="name" label="学院" min-width="180" />
        <el-table-column prop="count" label="成绩条数" width="110" align="center" />
        <el-table-column label="平均分" min-width="220">
          <template #default="{ row }">
            <div class="bar-cell">
              <el-progress :percentage="Number(row.avgScore)" :stroke-width="10" :show-text="false" :color="scoreColor(row.avgScore)" />
              <span>{{ row.avgScore }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="及格率" min-width="220">
          <template #default="{ row }">
            <div class="bar-cell">
              <el-progress :percentage="Number(row.passRate)" :stroke-width="10" :show-text="false" color="#19b3a4" />
              <span>{{ row.passRate }}%</span>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import request from '@/api/request'
import BaseChart from '@/components/BaseChart.vue'

const loading = ref(false)
const semesterId = ref(null)
const semesters = ref([])
const collegeStats = ref([])
const distribution = ref([])
const trend = ref([])
const topCourses = ref([])

const DIST_NAMES = ['优秀(90-100)', '良好(80-89)', '中等(70-79)', '及格(60-69)', '不及格(<60)']
const DIST_COLORS = { '优秀(90-100)': '#0f9b8e', '良好(80-89)': '#2f8fd8', '中等(70-79)': '#6aa9de', '及格(60-69)': '#d98b1f', '不及格(<60)': '#d64545' }

const semesterName = computed(() => {
  if (!semesterId.value) return '全部学期'
  return semesters.value.find((s) => s.id === semesterId.value)?.name || '全部学期'
})

const distMap = computed(() => {
  const m = {}
  distribution.value.forEach((d) => { m[d.name] = Number(d.value) })
  return m
})

const totalScores = computed(() => distribution.value.reduce((sum, d) => sum + Number(d.value), 0))
const passRate = computed(() => {
  const t = totalScores.value
  if (!t) return '-'
  return (((t - (distMap.value[DIST_NAMES[4]] || 0)) / t) * 100).toFixed(1)
})
const excellentRate = computed(() => {
  const t = totalScores.value
  if (!t) return '-'
  return (((distMap.value[DIST_NAMES[0]] || 0) / t) * 100).toFixed(1)
})
const failCount = computed(() => distMap.value[DIST_NAMES[4]] || 0)

function scoreColor(v) {
  const n = Number(v)
  if (n >= 85) return '#0f9b8e'
  if (n >= 75) return '#2f8fd8'
  return '#d98b1f'
}

const collegeOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  legend: { top: 0, textStyle: { color: '#5c6b7e' } },
  grid: { left: 10, right: 16, top: 36, bottom: 6, containLabel: true },
  xAxis: { type: 'category', data: collegeStats.value.map((d) => d.name), axisLabel: { color: '#5c6b7e', interval: 0, fontSize: 11 }, axisLine: { lineStyle: { color: '#d9e2ec' } } },
  yAxis: { type: 'value', name: '分数 / %', min: 50, max: 100, splitLine: { lineStyle: { color: '#eef2f7' } }, axisLabel: { color: '#8a97a8' } },
  series: [
    {
      name: '平均分', type: 'bar', barWidth: 26,
      data: collegeStats.value.map((d) => Number(d.avgScore)),
      itemStyle: { borderRadius: [8, 8, 0, 0], color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#2f8fd8' }, { offset: 1, color: '#1f6fb2' }] } },
      label: { show: true, position: 'top', color: '#1c2a3a', fontWeight: 600 }
    },
    {
      name: '及格率(%)', type: 'line', smooth: true, symbolSize: 9,
      data: collegeStats.value.map((d) => Number(d.passRate)),
      lineStyle: { color: '#0f9b8e', width: 2.5 }, itemStyle: { color: '#0f9b8e' }
    }
  ]
}))

const distributionOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}<br/>人数：{c}（{d}%）' },
  legend: { bottom: 0, icon: 'circle', textStyle: { color: '#5c6b7e', fontSize: 12 } },
  series: [
    {
      type: 'pie', radius: ['46%', '70%'], center: ['50%', '44%'], avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b|{b}}\n{d|{c} 人 · {d}%}', rich: { b: { fontSize: 11, color: '#5c6b7e', lineHeight: 18 }, d: { fontSize: 13, fontWeight: 700, color: '#1c2a3a' } } },
      data: distribution.value.map((d) => ({ name: d.name, value: Number(d.value), itemStyle: { color: DIST_COLORS[d.name] || '#8fb7d8' } }))
    }
  ]
}))

const topOption = computed(() => {
  const data = [...topCourses.value].reverse()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 10, right: 46, top: 10, bottom: 6, containLabel: true },
    xAxis: { type: 'value', min: 60, max: 100, splitLine: { lineStyle: { color: '#eef2f7' } }, axisLabel: { color: '#8a97a8' } },
    yAxis: { type: 'category', data: data.map((d) => d.name), axisLabel: { color: '#33465c', fontSize: 12 }, axisLine: { lineStyle: { color: '#d9e2ec' } } },
    series: [
      {
        type: 'bar', barWidth: 16,
        data: data.map((d) => Number(d.avgScore)),
        itemStyle: { borderRadius: [0, 8, 8, 0], color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#1f6fb2' }, { offset: 1, color: '#19b3a4' }] } },
        label: { show: true, position: 'right', formatter: '{c} 分', color: '#1c2a3a', fontWeight: 600 },
        showBackground: true, backgroundStyle: { color: '#f1f5fa', borderRadius: 8 }
      }
    ]
  }
})

const trendOption = computed(() => {
  const data = trend.value
  return {
    tooltip: { trigger: 'axis' },
    legend: { top: 0, textStyle: { color: '#5c6b7e' } },
    grid: { left: 10, right: 16, top: 36, bottom: 6, containLabel: true },
    xAxis: { type: 'category', data: data.map((d) => d.semester.replace('学年', '\n')), axisLabel: { color: '#5c6b7e', fontSize: 11, lineHeight: 15 }, axisLine: { lineStyle: { color: '#d9e2ec' } } },
    yAxis: [
      { type: 'value', name: '平均分', min: 60, max: 100, splitLine: { lineStyle: { color: '#eef2f7' } }, axisLabel: { color: '#8a97a8' } },
      { type: 'value', name: '及格率%', min: 70, max: 100, splitLine: { show: false }, axisLabel: { color: '#8a97a8' } }
    ],
    series: [
      {
        name: '平均分', type: 'line', smooth: true, symbolSize: 9,
        data: data.map((d) => Number(d.avgScore)),
        lineStyle: { width: 3, color: '#1f6fb2' }, itemStyle: { color: '#1f6fb2', borderWidth: 3, borderColor: '#fff' },
        areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(47,143,216,0.28)' }, { offset: 1, color: 'rgba(47,143,216,0.02)' }] } },
        label: { show: true, color: '#1f6fb2', fontWeight: 700 }
      },
      {
        name: '及格率(%)', type: 'line', yAxisIndex: 1, smooth: true, symbolSize: 8,
        data: data.map((d) => Number(d.passRate)),
        lineStyle: { width: 2.5, type: 'dashed', color: '#0f9b8e' }, itemStyle: { color: '#0f9b8e' }
      }
    ]
  }
})

async function load() {
  loading.value = true
  try {
    const params = { semesterId: semesterId.value || null }
    const [co, di, tr, top] = await Promise.all([
      request.get('/admin/stats/college', { params }),
      request.get('/admin/stats/distribution', { params }),
      request.get('/admin/stats/trend'),
      request.get('/admin/stats/top-courses', { params: { limit: 10 } })
    ])
    collegeStats.value = co.data
    distribution.value = di.data
    trend.value = tr.data
    topCourses.value = top.data.filter((c) => Number(c.count) >= 5)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const res = await request.get('/common/semesters')
  semesters.value = res.data
  const current = semesters.value.find((s) => s.isCurrent === 1)
  semesterId.value = current ? current.id : null
  load()
})
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.kpi-row {
  display: grid;
  grid-template-columns: 1.6fr repeat(4, 1fr);
  gap: 12px;
}

.kpi {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 12px 16px;
  border-radius: 12px;
  background: #f7f9fc;
  border: 1px solid #edf1f6;
  min-width: 0;
}

.kpi span {
  font-size: 12.5px;
  color: #5c6b7e;
}

.kpi b {
  font-size: 18px;
  font-weight: 800;
  color: #1c2a3a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.kpi b.teal { color: #0f9b8e; }
.kpi b.amber { color: #d98b1f; }
.kpi b.danger { color: #d64545; }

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

.bar-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bar-cell :deep(.el-progress) {
  flex: 1;
}

.bar-cell span {
  width: 46px;
  text-align: right;
  font-weight: 600;
  color: #1c2a3a;
  font-size: 13px;
}

@media (max-width: 1024px) {
  .kpi-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .kpi-row {
    grid-template-columns: 1fr;
  }

  .head-actions {
    width: 100%;
    flex-wrap: wrap;
  }
}
</style>