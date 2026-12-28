<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>我的教学班</h2>
        <p>{{ greeting }}，这里汇总了您承担的全部教学班与成绩录入进度</p>
      </div>
    </div>

    <!-- 概览 -->
    <div class="overview-row">
      <div class="ov-card">
        <span>教学班总数</span>
        <b>{{ overview.classCount ?? 0 }}</b>
      </div>
      <div class="ov-card">
        <span>授课学生（去重）</span>
        <b>{{ overview.studentCount ?? 0 }}</b>
      </div>
      <div class="ov-card">
        <span>待录入 / 待修改</span>
        <b class="amber">{{ overview.todoCount ?? 0 }}</b>
      </div>
      <div class="ov-card">
        <span>审核中</span>
        <b class="blue">{{ overview.auditingCount ?? 0 }}</b>
      </div>
      <div class="ov-card">
        <span>被驳回</span>
        <b class="danger">{{ overview.rejectedCount ?? 0 }}</b>
      </div>
      <div class="ov-card">
        <span>已发布成绩平均分</span>
        <b class="teal">{{ overview.avgScore ?? '-' }}</b>
      </div>
    </div>

    <div class="gms-card">
      <div class="table-toolbar">
        <div class="filter-bar">
          <el-input v-model="query.keyword" placeholder="课程 / 教学班名称" clearable :prefix-icon="Search" style="width: 220px" @keyup.enter="search" />
          <el-select v-model="query.semesterId" placeholder="全部学期" clearable style="width: 210px" @change="search">
            <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
          <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px" @change="search">
            <el-option label="选课中" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已结课" :value="3" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        </div>
      </div>

      <div v-loading="loading" class="tc-grid" v-if="list.length">
        <div class="tc-card" v-for="item in list" :key="item.info.id">
          <div class="tc-top">
            <div class="tc-title">
              <h4>{{ item.info.courseName }}</h4>
              <span class="tc-name">{{ item.info.className }}</span>
            </div>
            <el-tag :type="statusTag(item.info.status)" effect="light" round>{{ statusText(item.info.status) }}</el-tag>
          </div>
          <div class="tc-tags">
            <el-tag size="small" effect="plain">{{ item.info.courseType }}</el-tag>
            <el-tag size="small" effect="plain" type="info">{{ item.info.credit }} 学分</el-tag>
            <el-tag size="small" effect="plain" type="info">{{ item.info.semesterName }}</el-tag>
          </div>
          <div class="tc-meta">
            <div><el-icon><Clock /></el-icon>{{ item.info.scheduleText }}</div>
            <div><el-icon><Location /></el-icon>{{ item.info.location || '地点待定' }}</div>
          </div>

          <div class="progress-block">
            <div class="progress-head">
              <span>成绩录入进度</span>
              <b>{{ item.counts.entered }} / {{ item.counts.total }}</b>
            </div>
            <el-progress :percentage="percent(item.counts)" :stroke-width="8" :color="percentColor(item.counts)" :show-text="false" />
            <div class="count-chips">
              <span class="chip draft">草稿 {{ item.counts.draft }}</span>
              <span class="chip pending">待审核 {{ item.counts.pending }}</span>
              <span class="chip approved">已通过 {{ item.counts.approved }}</span>
              <span class="chip rejected">已驳回 {{ item.counts.rejected }}</span>
            </div>
          </div>

          <div class="tc-actions">
            <el-button type="primary" :icon="EditPen" @click="router.push(`/teacher/classes/${item.info.id}/scores`)">
              {{ canEdit(item.counts) ? '录入 / 修改成绩' : '查看成绩名单' }}
            </el-button>
            <el-button :icon="DataAnalysis" @click="openAnalysis(item)">成绩分析</el-button>
            <el-button :icon="Download" @click="exportRoster(item)">导出</el-button>
          </div>
        </div>
      </div>
      <el-empty v-else-if="!loading" description="暂无教学班数据" />

      <div class="pagination-wrap" v-if="total > query.size">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[9, 12, 24]"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <!-- 成绩分析弹窗 -->
    <el-dialog v-model="analysisVisible" :title="`成绩分析 · ${analysisTitle}`" width="760px" align-center destroy-on-close>
      <div v-loading="analysisLoading">
        <div class="analysis-kpis" v-if="analysisSummary">
          <div><span>已发布人数</span><b>{{ analysisSummary.count ?? 0 }}</b></div>
          <div><span>平均分</span><b class="blue">{{ analysisSummary.avgScore ?? '-' }}</b></div>
          <div><span>最高分</span><b class="teal">{{ analysisSummary.maxScore ?? '-' }}</b></div>
          <div><span>最低分</span><b class="amber">{{ analysisSummary.minScore ?? '-' }}</b></div>
          <div><span>及格率</span><b class="teal">{{ analysisSummary.passRate ?? '-' }}%</b></div>
          <div><span>优秀率</span><b class="blue">{{ analysisSummary.excellentRate ?? '-' }}%</b></div>
          <div><span>不及格</span><b class="danger">{{ analysisSummary.failCount ?? 0 }} 人</b></div>
        </div>
        <el-empty v-if="analysisSummary && Number(analysisSummary.count) === 0" description="该教学班尚无审核通过的成绩，暂无法分析" :image-size="80" />
        <BaseChart v-else :option="analysisOption" height="300px" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Clock, DataAnalysis, Download, EditPen, Location, Search } from '@element-plus/icons-vue'
import request, { downloadFile } from '@/api/request'
import { useUserStore } from '@/stores/user'
import BaseChart from '@/components/BaseChart.vue'

const router = useRouter()
const userStore = useUserStore()
const greeting = computed(() => `${userStore.displayName || '老师'}老师`)

const loading = ref(false)
const overview = ref({})
const list = ref([])
const total = ref(0)
const semesters = ref([])
const query = reactive({ keyword: '', semesterId: null, status: null, page: 1, size: 12 })

const DIST_COLORS = { '优秀(90-100)': '#0f9b8e', '良好(80-89)': '#2f8fd8', '中等(70-79)': '#6aa9de', '及格(60-69)': '#d98b1f', '不及格(<60)': '#d64545' }

function statusText(s) {
  return { 1: '选课中', 2: '进行中', 3: '已结课' }[s] || '未知'
}

function statusTag(s) {
  return { 1: 'success', 2: 'primary', 3: 'info' }[s] || 'info'
}

function percent(counts) {
  if (!counts.total) return 0
  return Math.round((counts.entered / counts.total) * 100)
}

function percentColor(counts) {
  const p = percent(counts)
  if (p >= 100) return '#0f9b8e'
  if (p >= 50) return '#2f8fd8'
  return '#d98b1f'
}

function canEdit(counts) {
  return counts.draft > 0 || counts.rejected > 0 || counts.notEntered > 0
}

async function loadOverview() {
  const res = await request.get('/teacher/dashboard')
  overview.value = res.data.overview || {}
}

async function load() {
  loading.value = true
  try {
    const res = await request.get('/teacher/classes', { params: query })
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function exportRoster(item) {
  downloadFile(`/teacher/classes/${item.info.id}/export`, {}, `${item.info.className}_成绩单.csv`)
}

// ---------------- 成绩分析 ----------------
const analysisVisible = ref(false)
const analysisLoading = ref(false)
const analysisTitle = ref('')
const analysisSummary = ref(null)
const analysisDistribution = ref([])

async function openAnalysis(item) {
  analysisTitle.value = `${item.info.courseName}（${item.info.className}）`
  analysisVisible.value = true
  analysisLoading.value = true
  analysisSummary.value = null
  analysisDistribution.value = []
  try {
    const res = await request.get(`/teacher/classes/${item.info.id}/analysis`)
    analysisSummary.value = res.data.summary || {}
    analysisDistribution.value = res.data.distribution || []
  } finally {
    analysisLoading.value = false
  }
}

const analysisOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 16, right: 20, top: 30, bottom: 10, containLabel: true },
  xAxis: { type: 'category', data: analysisDistribution.value.map((d) => d.name), axisLabel: { color: '#5c6b7e', interval: 0, fontSize: 11 }, axisLine: { lineStyle: { color: '#d9e2ec' } } },
  yAxis: { type: 'value', name: '人数', minInterval: 1, splitLine: { lineStyle: { color: '#eef2f7' } }, axisLabel: { color: '#8a97a8' } },
  series: [
    {
      type: 'bar',
      barWidth: 38,
      data: analysisDistribution.value.map((d) => ({
        value: Number(d.value),
        itemStyle: { borderRadius: [8, 8, 0, 0], color: DIST_COLORS[d.name] || '#2f8fd8' }
      })),
      label: { show: true, position: 'top', formatter: '{c} 人', color: '#1c2a3a', fontWeight: 600 }
    }
  ]
}))

onMounted(async () => {
  loadOverview()
  load()
  const res = await request.get('/common/semesters')
  semesters.value = res.data
})
</script>

<style scoped>
.overview-row {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 12px;
}

.ov-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid #e9eef5;
  box-shadow: 0 2px 10px rgba(20, 50, 90, 0.04);
}

.ov-card span {
  font-size: 12.5px;
  color: #5c6b7e;
}

.ov-card b {
  font-size: 24px;
  font-weight: 800;
  color: #1c2a3a;
}

.ov-card b.amber { color: #d98b1f; }
.ov-card b.blue { color: #1f6fb2; }
.ov-card b.danger { color: #d64545; }
.ov-card b.teal { color: #0f9b8e; }

.tc-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(330px, 1fr));
  gap: 16px;
  min-height: 120px;
}

.tc-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 18px;
  border-radius: 16px;
  background: linear-gradient(180deg, #fbfdff, #f5f8fc);
  border: 1px solid #e6edf5;
  transition: box-shadow 0.2s, transform 0.2s;
}

.tc-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 24px rgba(20, 60, 110, 0.1);
}

.tc-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
}

.tc-title h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #1c2a3a;
}

.tc-name {
  font-size: 12.5px;
  color: #5c6b7e;
}

.tc-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.tc-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: #5c6b7e;
}

.tc-meta div {
  display: flex;
  align-items: center;
  gap: 6px;
}

.progress-block {
  padding: 12px;
  border-radius: 10px;
  background: #fff;
  border: 1px solid #edf1f6;
}

.progress-head {
  display: flex;
  justify-content: space-between;
  font-size: 12.5px;
  color: #5c6b7e;
  margin-bottom: 8px;
}

.progress-head b {
  color: #1c2a3a;
}

.count-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}

.chip {
  font-size: 11.5px;
  padding: 2px 8px;
  border-radius: 999px;
}

.chip.draft { background: #eef2f6; color: #5c6b7e; }
.chip.pending { background: #fdf3e1; color: #b8741a; }
.chip.approved { background: #e6f6f4; color: #0d8579; }
.chip.rejected { background: #fbe9e9; color: #c43c3c; }

.tc-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tc-actions .el-button + .el-button {
  margin-left: 0;
}

.analysis-kpis {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 8px;
  margin-bottom: 16px;
}

.analysis-kpis div {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px;
  border-radius: 10px;
  background: #f5f8fc;
  border: 1px solid #edf1f6;
  text-align: center;
}

.analysis-kpis span {
  font-size: 11.5px;
  color: #5c6b7e;
}

.analysis-kpis b {
  font-size: 17px;
  font-weight: 800;
}

.analysis-kpis b.blue { color: #1f6fb2; }
.analysis-kpis b.teal { color: #0f9b8e; }
.analysis-kpis b.amber { color: #d98b1f; }
.analysis-kpis b.danger { color: #d64545; }

@media (max-width: 1200px) {
  .overview-row {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .overview-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .analysis-kpis {
    grid-template-columns: repeat(4, 1fr);
  }
}
</style>