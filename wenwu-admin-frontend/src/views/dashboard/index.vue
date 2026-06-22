<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="18" class="stats-row">
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-body">
            <div class="stat-info">
              <div class="stat-num">{{ stats.overview?.totalArtifacts || 0 }}</div>
              <div class="stat-label">文物总量</div>
              <div class="stat-trend up">↑ 本月新增 {{ stats.overview?.monthlyNew || 0 }}</div>
            </div>
            <div class="stat-icon blue">🏺</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-body">
            <div class="stat-info">
              <div class="stat-num">{{ stats.overview?.pendingReview || 0 }}</div>
              <div class="stat-label">待审核文物</div>
            </div>
            <div class="stat-icon orange">📝</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="stat-card">
          <div class="stat-body">
            <div class="stat-info">
              <div class="stat-num">最新动态</div>
              <div class="activity-list">
                <div v-for="act in stats.activities?.slice(0, 3)" :key="act.time" class="activity-item">
                  <span class="act-time">{{ formatTime(act.time) }}</span>
                  <span class="act-text">{{ act.operator }} {{ act.type }}「{{ act.target }}」</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表 -->
    <el-row :gutter="18" class="charts-row">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>🏺 文物类型占比</template>
          <v-chart :option="pieOption" style="height: 300px" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>📈 月度新增趋势</template>
          <v-chart :option="lineOption" style="height: 300px" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, LineChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import request from '@/utils/request'

use([CanvasRenderer, PieChart, LineChart, TooltipComponent, LegendComponent, GridComponent])

const stats = ref<any>({
  overview: { totalArtifacts: 0, monthlyNew: 0, pendingReview: 0 },
  categoryStats: [],
  monthlyTrend: [],
  activities: [],
})

const pieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '65%'],
    center: ['50%', '45%'],
    data: stats.value.categoryStats?.length
      ? stats.value.categoryStats.map((item: any) => ({
          name: item.name || '未知',
          value: item.value || 0,
        }))
      : [{ name: '暂无数据', value: 1 }],
    label: { show: true, formatter: '{b}' },
  }],
}))

const lineOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: stats.value.monthlyTrend?.map((m: any) => m.month) || [],
  },
  yAxis: { type: 'value' },
  series: [{
    type: 'line',
    data: stats.value.monthlyTrend?.map((m: any) => m.value) || [],
    smooth: true,
    lineStyle: { color: '#c5a55a' },
    areaStyle: {
      color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [{ offset: 0, color: 'rgba(197,165,90,0.3)' }, { offset: 1, color: 'rgba(197,165,90,0.05)' }] },
    },
  }],
  grid: { left: 50, right: 20, bottom: 30 },
}))

function formatTime(t: string) {
  if (!t) return ''
  return t.substring(11, 16)
}

onMounted(async () => {
  try {
    const res = await request.get('/dashboard/stats')
    stats.value = res.data.data
  } catch {
    // 使用空数据
  }
})
</script>

<style scoped lang="scss">
.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  .stat-body {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}

.stat-num {
  font-size: 28px;
  font-weight: 700;
  color: #1a365d;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #8899aa;
  margin-top: 4px;
}

.stat-trend.up {
  font-size: 12px;
  color: #38a169;
  margin-top: 6px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;

  &.blue { background: #ebf4ff; }
  &.orange { background: #fffaf0; }
}

.activity-list {
  margin-top: 8px;
}

.activity-item {
  font-size: 12px;
  color: #555;
  line-height: 1.8;
}

.act-time {
  color: #b0b8c4;
  margin-right: 8px;
}

.charts-row {
  margin-bottom: 24px;
}
</style>
