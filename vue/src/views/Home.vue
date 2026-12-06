<!-- 首页：真实数据概览（数据来自 /overview、/lineData，都不需要管理员权限） -->
<template>
  <div class="dashboard">
    <!-- 欢迎条 -->
    <div class="card banner">
      <div class="banner-left">
        <div class="hello">{{ greeting }}，{{ user.name || user.username }}</div>
        <div class="sub">{{ todayText }} · 当前身份：{{ roleText }}</div>
      </div>
      <div class="banner-right">
        <el-button v-for="q in quickLinks" :key="q.path" size="small" round @click="router.push(q.path)">
          {{ q.label }}
        </el-button>
        <el-button size="small" type="primary" round :icon="Refresh" :loading="data.loading" @click="loadAll">
          刷新
        </el-button>
      </div>
    </div>

    <!-- 统计卡 -->
    <div class="stat-row">
      <div v-for="c in cards" :key="c.key" class="card stat" :class="{clickable: c.path}"
           @click="c.path && router.push(c.path)">
        <div class="stat-icon" :style="{ backgroundColor: c.bg, color: c.color }">
          <el-icon :size="22"><component :is="c.icon"/></el-icon>
        </div>
        <div class="stat-body">
          <div class="stat-value">{{ c.value }}</div>
          <div class="stat-label">{{ c.label }}</div>
        </div>
      </div>
    </div>

    <!-- 图表 -->
    <div class="chart-row">
      <div class="card chart-card">
        <div class="card-title">
          <span>各部门员工数量</span>
          <span class="tip">共 {{ show(data.overview.employeeCount) }} 人</span>
        </div>
        <div ref="barRef" class="chart"></div>
      </div>
      <div class="card chart-card">
        <div class="card-title">
          <span>近七天发布文章</span>
          <span class="tip">合计 {{ lineTotal }} 篇</span>
        </div>
        <div ref="lineRef" class="chart"></div>
      </div>
    </div>

    <!-- 本周热榜 + 最新文章（两种角色都能看，点进去才会计阅读量） -->
    <div class="board-row">
      <div class="card board">
        <div class="card-title">
          <span>本周热文</span>
          <span class="tip">每周一 0 点重置</span>
        </div>
        <div v-if="!data.hot.length" class="empty">
          {{ data.loading ? '加载中…' : '本周还没有阅读数据，去文章广场看看' }}
        </div>
        <div v-for="h in data.hot" :key="h.id" class="hot-row" @click="openPost(h.id)">
          <span class="rank" :class="'rank-' + h.rank">{{ h.rank }}</span>
          <div class="hot-main">
            <div class="hot-title">{{ h.title }}</div>
            <div class="hot-meta">{{ h.authorName || '—' }} · 本周 {{ h.weekPv }} 次阅读</div>
          </div>
        </div>
      </div>

      <div class="card board">
        <div class="card-title">
          <span>最新文章</span>
          <el-button link type="primary" size="small"
                     @click="router.push(isAdmin ? '/manage/article' : '/manage/postList')">
            全部文章
          </el-button>
        </div>
        <div v-if="!data.latest.length" class="empty">暂无文章</div>
        <div v-for="a in data.latest" :key="a.id" class="article-row" @click="openPost(a.id)">
          <el-image v-if="a.img" :src="a.img" class="thumb" fit="cover"/>
          <div class="article-main">
            <div class="article-title">{{ a.title }}</div>
            <div class="article-time">{{ a.authorName || '—' }} · {{ a.time }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {computed, onBeforeUnmount, onMounted, reactive, ref, shallowRef} from "vue";
import {Avatar, Document, EditPen, OfficeBuilding, Refresh, User} from "@element-plus/icons-vue";
import * as echarts from 'echarts'
import router from "@/router/index.js";
import request from "@/utils/request.js";

const user = JSON.parse(localStorage.getItem('xm-pro-user') || '{}')
const isAdmin = user.role === 'ADMIN'

const data = reactive({
  overview: {},
  latest: [],
  hot: [],
  bar: [],
  line: {date: [], count: []},
  loading: false
})

const barRef = ref(null)
const lineRef = ref(null)
// echarts 实例用 shallowRef，避免被 vue 深度代理拖慢渲染
const barChart = shallowRef(null)
const lineChart = shallowRef(null)

const greeting = (() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 9) return '早上好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})()

const todayText = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
})

const roleText = isAdmin ? '管理员' : '员工'

// 数据没回来之前显示 —，避免先闪一个 0
const show = (v) => (v === undefined || v === null) ? '—' : v

// 统计卡；管理员多一张“管理员数量”和“待审核”（可点击跳审核列表）
const cards = computed(() => {
  const o = data.overview
  const list = [
    {key: 'employee', label: '员工总数', value: show(o.employeeCount), icon: User, color: '#1fb698', bg: '#e8f8f5'},
    {key: 'department', label: '部门数量', value: show(o.departmentCount), icon: OfficeBuilding, color: '#409eff', bg: '#ecf5ff'},
    {key: 'article', label: '文章总数', value: show(o.articleCount), icon: Document, color: '#e6a23c', bg: '#fdf6ec'}
  ]
  if (isAdmin) {
    list.push({
      key: 'pending',
      label: o.pendingCount > 0 ? '待审核（点击去审核）' : '待审核',
      value: show(o.pendingCount),
      icon: EditPen,
      color: o.pendingCount > 0 ? '#f56c6c' : '#909399',
      bg: o.pendingCount > 0 ? '#fef0f0' : '#f4f4f5',
      path: '/manage/article?status=0'
    })
    list.push({key: 'admin', label: '管理员数量', value: show(o.adminCount), icon: Avatar, color: '#909399', bg: '#f4f4f5'})
  }
  return list
})

const quickLinks = computed(() => isAdmin
    ? [
      {label: '员工信息', path: '/manage/employee'},
      {label: '部门管理', path: '/manage/department'},
      {label: '文章管理', path: '/manage/article'},
      {label: '文章广场', path: '/manage/postList'},
      {label: '数据统计', path: '/manage/data'},
      {label: '个人信息', path: '/manage/person'}
    ]
    : [
      {label: '我的文章', path: '/manage/myArticle'},
      {label: '文章广场', path: '/manage/postList'},
      {label: '数据统计', path: '/manage/data'},
      {label: '个人信息', path: '/manage/person'},
      {label: '修改密码', path: '/manage/password'}
    ])

const lineTotal = computed(() => (data.line.count || []).reduce((a, b) => a + Number(b || 0), 0))

const renderBar = () => {
  if (!barChart.value) return
  barChart.value.setOption({
    grid: {left: 44, right: 16, top: 28, bottom: 32},
    tooltip: {trigger: 'axis', axisPointer: {type: 'shadow'}},
    xAxis: {
      type: 'category',
      data: data.bar.map(item => item.name),
      axisTick: {show: false},
      axisLine: {lineStyle: {color: '#e5e5e5'}},
      axisLabel: {color: '#606266'}
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: {lineStyle: {color: '#f2f2f2'}},
      axisLabel: {color: '#909399'}
    },
    series: [{
      name: '人数',
      type: 'bar',
      barWidth: '45%',
      data: data.bar.map(item => item.count),
      itemStyle: {color: '#1fb698', borderRadius: [4, 4, 0, 0]},
      label: {show: true, position: 'top', color: '#1fb698'}
    }]
  }, true)
}

const renderLine = () => {
  if (!lineChart.value) return
  lineChart.value.setOption({
    grid: {left: 40, right: 16, top: 28, bottom: 32},
    tooltip: {trigger: 'axis'},
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.line.date,
      axisTick: {show: false},
      axisLine: {lineStyle: {color: '#e5e5e5'}},
      axisLabel: {color: '#606266'}
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: {lineStyle: {color: '#f2f2f2'}},
      axisLabel: {color: '#909399'}
    },
    series: [{
      name: '发布文章数',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      data: data.line.count,
      lineStyle: {width: 3, color: '#409eff'},
      itemStyle: {color: '#409eff'},
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          {offset: 0, color: 'rgba(64,158,255,0.26)'},
          {offset: 1, color: 'rgba(64,158,255,0)'}
        ])
      }
    }]
  }, true)
}

const loadAll = () => {
  data.loading = true
  const tasks = [
    request.get('/overview').then(res => {
      data.overview = res.data || {}
      data.latest = res.data?.latestArticles || []
      data.bar = res.data?.departmentStats || []
      renderBar()
    }),
    request.get('/lineData').then(res => {
      data.line = res.data || data.line
      renderLine()
    }),
    // 热榜来自 Redis ZSet；Redis 出问题时后端返回空数组，不影响首页其余部分
    request.get('/post/hot', {params: {limit: 6}}).then(res => {
      data.hot = res.data || []
    })
  ]
  Promise.allSettled(tasks).finally(() => {
    data.loading = false
  })
}

// 进详情页才算一次阅读（列表只展示数字，不计数）
const openPost = (id) => router.push('/manage/post/' + id)

const handleResize = () => {
  barChart.value?.resize()
  lineChart.value?.resize()
}

onMounted(() => {
  barChart.value = echarts.init(barRef.value)
  lineChart.value = echarts.init(lineRef.value)
  renderBar()
  renderLine()
  window.addEventListener('resize', handleResize)
  loadAll()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  barChart.value?.dispose()
  lineChart.value?.dispose()
  // 不置空的话，重新进入首页时两个变量里还留着已经销毁的旧实例
  barChart.value = null
  lineChart.value = null
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px 20px;
}

.hello {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.sub {
  margin-top: 6px;
  font-size: 13px;
  color: #909399;
}

.banner-right {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: flex-end;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 10px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
}

.clickable {
  cursor: pointer;
  transition: box-shadow .2s;
}

.clickable:hover {
  box-shadow: 0 0 12px rgba(0, 0, 0, .18);
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  line-height: 1.2;
  color: #303133;
}

.stat-label {
  margin-top: 2px;
  font-size: 13px;
  color: #909399;
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1.4fr;
  gap: 10px;
}

.chart-card {
  padding: 16px 16px 6px;
}

.card-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.tip {
  font-size: 12px;
  font-weight: 400;
  color: #909399;
}

.chart {
  height: 250px;
}

.board-row {
  display: grid;
  grid-template-columns: 1fr 1.4fr;
  gap: 10px;
}

.board {
  padding: 16px 20px 10px;
}

.hot-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-top: 1px solid #f2f2f2;
  cursor: pointer;
}

.hot-row:hover .hot-title {
  color: #1fb698;
}

.rank {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #909399;
  background: #f4f4f5;
  flex-shrink: 0;
}

/* 前三名单独配色，一眼看出榜单头部 */
.rank-1 {
  color: #fff;
  background: #f56c6c;
}

.rank-2 {
  color: #fff;
  background: #e6a23c;
}

.rank-3 {
  color: #fff;
  background: #409eff;
}

.hot-main {
  min-width: 0;
  flex: 1;
}

.hot-title {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color .2s;
}

.hot-meta {
  margin-top: 4px;
  font-size: 12px;
  color: #a8abb2;
}

.article-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-top: 1px solid #f2f2f2;
  cursor: pointer;
}

.article-row:hover .article-title {
  color: #1fb698;
}

.thumb {
  width: 60px;
  height: 40px;
  border-radius: 4px;
  flex-shrink: 0;
}

.article-main {
  min-width: 0;
  flex: 1;
}

.article-title {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color .2s;
}

.article-time {
  margin-top: 4px;
  font-size: 12px;
  color: #a8abb2;
}

.empty {
  padding: 20px;
  text-align: center;
  font-size: 13px;
  color: #a8abb2;
}

@media (max-width: 1100px) {
  .chart-row {
    grid-template-columns: 1fr;
  }

  .board-row {
    grid-template-columns: 1fr;
  }
}
</style>
