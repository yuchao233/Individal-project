<template>
  <div class="dashboard-page">
    <div class="stats-row">
      <div class="stat-card" @click="handleNav('user')">
        <div class="stat-icon primary">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.userStats?.total || 0 }}</div>
          <div class="stat-label">注册用户</div>
        </div>
      </div>
      <div class="stat-card" @click="handleNav('lost')">
        <div class="stat-icon warning">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.lostStats?.total || 0 }}</div>
          <div class="stat-label">失物信息</div>
        </div>
      </div>
      <div class="stat-card" @click="handleNav('found')">
        <div class="stat-icon success">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.foundStats?.total || 0 }}</div>
          <div class="stat-label">招领信息</div>
        </div>
      </div>
      <div class="stat-card" @click="handleNav('pending')">
        <div class="stat-icon danger">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ (stats.lostStats?.pending || 0) + (stats.foundStats?.pending || 0) }}</div>
          <div class="stat-label">待审核</div>
        </div>
      </div>
      <div class="stat-card" @click="handleNav('foundItem')">
        <div class="stat-icon primary">
          <el-icon><Check /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.lostStats?.found || 0 }}</div>
          <div class="stat-label">已找回</div>
        </div>
      </div>
      <div class="stat-card" @click="handleNav('claimed')">
        <div class="stat-icon success">
          <el-icon><Finished /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.foundStats?.claimed || 0 }}</div>
          <div class="stat-label">已认领</div>
        </div>
      </div>
    </div>
    
    <div class="charts-row">
      <div class="chart-container">
        <div class="chart-header">
          <span class="chart-title">近30天发布趋势</span>
        </div>
        <div class="chart-body" ref="trendChartRef"></div>
      </div>
      <div class="chart-container">
        <div class="chart-header">
          <span class="chart-title">失物分类统计</span>
        </div>
        <div class="chart-body" ref="lostPieChartRef"></div>
      </div>
    </div>
    
    <div class="charts-row">
      <div class="chart-container">
        <div class="chart-header">
          <span class="chart-title">招领分类统计</span>
        </div>
        <div class="chart-body" ref="foundPieChartRef"></div>
      </div>
      <div class="chart-container">
        <div class="chart-header">
          <span class="chart-title">分类对比柱状图</span>
        </div>
        <div class="chart-body" ref="barChartRef"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getDashboardStats, getTrendStats, getCategoryStats } from '@/api/stats'

const router = useRouter()
const stats = ref({})
const trendChartRef = ref()
const lostPieChartRef = ref()
const foundPieChartRef = ref()
const barChartRef = ref()

let trendChart = null
let lostPieChart = null
let foundPieChart = null
let barChart = null

const handleNav = (type) => {
  switch (type) {
    case 'user':
      router.push('/admin/user')
      break
    case 'lost':
      router.push('/admin/lost')
      break
    case 'found':
      router.push('/admin/found')
      break
    case 'pending':
      router.push({ path: '/admin/lost', query: { auditStatus: 0 } })
      break
    case 'foundItem':
      router.push({ path: '/admin/lost', query: { status: 2 } })
      break
    case 'claimed':
      router.push({ path: '/admin/found', query: { status: 2 } })
      break
    case 'pendingFound':
      router.push({ path: '/admin/found', query: { auditStatus: 0 } })
      break
  }
}

const loadStats = async () => {
  try {
    const res = await getDashboardStats()
    stats.value = res.data
  } catch (error) {
    console.error(error)
  }
}

const initTrendChart = async () => {
  try {
    const res = await getTrendStats()
    trendChart = echarts.init(trendChartRef.value)
    
    const lostData = res.data.lostTrend || []
    const foundData = res.data.foundTrend || []
    
    const allDates = [...lostData.map(d => String(d.date)), ...foundData.map(d => String(d.date))]
    const dates = [...new Set(allDates)].sort()
    
    const xAxisData = dates.map(d => {
      const dateStr = String(d)
      return dateStr.length > 5 ? dateStr.slice(5) : dateStr
    })
    
    const option = {
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(0, 30, 60, 0.9)',
        borderColor: 'rgba(0, 212, 255, 0.3)',
        textStyle: { color: '#e0e8f0' }
      },
      legend: {
        data: ['失物', '招领'],
        textStyle: { color: '#a0b0c0' },
        top: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: xAxisData,
        axisLine: { lineStyle: { color: 'rgba(0, 212, 255, 0.3)' } },
        axisLabel: { color: '#a0b0c0' }
      },
      yAxis: {
        type: 'value',
        axisLine: { lineStyle: { color: 'rgba(0, 212, 255, 0.3)' } },
        axisLabel: { color: '#a0b0c0' },
        splitLine: { lineStyle: { color: 'rgba(0, 212, 255, 0.1)' } }
      },
      series: [
        {
          name: '失物',
          type: 'line',
          smooth: true,
          data: dates.map(d => {
            const item = lostData.find(l => String(l.date) === d)
            return item ? item.count : 0
          }),
          lineStyle: { color: '#ffc800', width: 2 },
          itemStyle: { color: '#ffc800' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(255, 200, 0, 0.3)' },
              { offset: 1, color: 'rgba(255, 200, 0, 0)' }
            ])
          }
        },
        {
          name: '招领',
          type: 'line',
          smooth: true,
          data: dates.map(d => {
            const item = foundData.find(f => String(f.date) === d)
            return item ? item.count : 0
          }),
          lineStyle: { color: '#00d4ff', width: 2 },
          itemStyle: { color: '#00d4ff' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(0, 212, 255, 0.3)' },
              { offset: 1, color: 'rgba(0, 212, 255, 0)' }
            ])
          }
        }
      ]
    }
    
    trendChart.setOption(option)
  } catch (error) {
    console.error(error)
  }
}

const initLostPieChart = async () => {
  try {
    const res = await getCategoryStats()
    lostPieChart = echarts.init(lostPieChartRef.value)
    
    const data = res.data.lostCategory || []
    
    const option = {
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'item',
        backgroundColor: 'rgba(0, 30, 60, 0.9)',
        borderColor: 'rgba(0, 212, 255, 0.3)',
        textStyle: { color: '#e0e8f0' }
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        textStyle: { color: '#a0b0c0' }
      },
      series: [
        {
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['40%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 8,
            borderColor: 'rgba(0, 20, 40, 0.8)',
            borderWidth: 2
          },
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#e0e8f0' }
          },
          data: data.map((item, index) => ({
            ...item,
            itemStyle: {
              color: ['#00d4ff', '#00ff88', '#ffc800', '#ff5050', '#a855f7', '#ec4899', '#06b6d4', '#84cc16', '#f97316', '#6366f1'][index % 10]
            }
          }))
        }
      ]
    }
    
    lostPieChart.setOption(option)
  } catch (error) {
    console.error(error)
  }
}

const initFoundPieChart = async () => {
  try {
    const res = await getCategoryStats()
    foundPieChart = echarts.init(foundPieChartRef.value)
    
    const data = res.data.foundCategory || []
    
    const option = {
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'item',
        backgroundColor: 'rgba(0, 30, 60, 0.9)',
        borderColor: 'rgba(0, 212, 255, 0.3)',
        textStyle: { color: '#e0e8f0' }
      },
      legend: {
        orient: 'vertical',
        right: '5%',
        top: 'center',
        textStyle: { color: '#a0b0c0' }
      },
      series: [
        {
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['40%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 8,
            borderColor: 'rgba(0, 20, 40, 0.8)',
            borderWidth: 2
          },
          label: { show: false },
          emphasis: {
            label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#e0e8f0' }
          },
          data: data.map((item, index) => ({
            ...item,
            itemStyle: {
              color: ['#00ff88', '#00d4ff', '#ffc800', '#ff5050', '#a855f7', '#ec4899', '#06b6d4', '#84cc16', '#f97316', '#6366f1'][index % 10]
            }
          }))
        }
      ]
    }
    
    foundPieChart.setOption(option)
  } catch (error) {
    console.error(error)
  }
}

const initBarChart = async () => {
  try {
    const res = await getCategoryStats()
    barChart = echarts.init(barChartRef.value)
    
    const lostData = res.data.lostCategory || []
    const foundData = res.data.foundCategory || []
    
    const categories = [...new Set([...lostData.map(d => d.name), ...foundData.map(d => d.name)])]
    
    const option = {
      backgroundColor: 'transparent',
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(0, 30, 60, 0.9)',
        borderColor: 'rgba(0, 212, 255, 0.3)',
        textStyle: { color: '#e0e8f0' }
      },
      legend: {
        data: ['失物', '招领'],
        textStyle: { color: '#a0b0c0' },
        top: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: categories,
        axisLine: { lineStyle: { color: 'rgba(0, 212, 255, 0.3)' } },
        axisLabel: { color: '#a0b0c0', rotate: 30 }
      },
      yAxis: {
        type: 'value',
        axisLine: { lineStyle: { color: 'rgba(0, 212, 255, 0.3)' } },
        axisLabel: { color: '#a0b0c0' },
        splitLine: { lineStyle: { color: 'rgba(0, 212, 255, 0.1)' } }
      },
      series: [
        {
          name: '失物',
          type: 'bar',
          barWidth: '35%',
          data: categories.map(c => {
            const item = lostData.find(d => d.name === c)
            return item ? item.value : 0
          }),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#ffc800' },
              { offset: 1, color: '#ff8800' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        },
        {
          name: '招领',
          type: 'bar',
          barWidth: '35%',
          data: categories.map(c => {
            const item = foundData.find(d => d.name === c)
            return item ? item.value : 0
          }),
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#00d4ff' },
              { offset: 1, color: '#0099cc' }
            ]),
            borderRadius: [4, 4, 0, 0]
          }
        }
      ]
    }
    
    barChart.setOption(option)
  } catch (error) {
    console.error(error)
  }
}

const handleResize = () => {
  trendChart?.resize()
  lostPieChart?.resize()
  foundPieChart?.resize()
  barChart?.resize()
}

onMounted(() => {
  loadStats()
  initTrendChart()
  initLostPieChart()
  initFoundPieChart()
  initBarChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  lostPieChart?.dispose()
  foundPieChart?.dispose()
  barChart?.dispose()
})
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.dashboard-page {
  .stats-row {
    display: grid;
    grid-template-columns: repeat(6, 1fr);
    gap: 20px;
    margin-bottom: 24px;
    
    .stat-card {
      background: linear-gradient(145deg, rgba(0, 40, 80, 0.6), rgba(0, 20, 40, 0.8));
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 12px;
      padding: 20px;
      display: flex;
      align-items: center;
      gap: 16px;
      position: relative;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        height: 2px;
        background: linear-gradient(90deg, transparent, $primary-color, transparent);
      }
      
      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 10px 30px rgba(0, 212, 255, 0.2);
      }
      
      .stat-icon {
        width: 56px;
        height: 56px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 12px;
        font-size: 26px;
        
        &.primary {
          background: linear-gradient(135deg, rgba(0, 212, 255, 0.2), rgba(0, 150, 200, 0.1));
          color: $primary-color;
        }
        
        &.success {
          background: linear-gradient(135deg, rgba(0, 255, 136, 0.2), rgba(0, 200, 100, 0.1));
          color: $success-color;
        }
        
        &.warning {
          background: linear-gradient(135deg, rgba(255, 200, 0, 0.2), rgba(200, 150, 0, 0.1));
          color: $warning-color;
        }
        
        &.danger {
          background: linear-gradient(135deg, rgba(255, 80, 80, 0.2), rgba(200, 50, 50, 0.1));
          color: $danger-color;
        }
      }
      
      .stat-content {
        flex: 1;
        
        .stat-value {
          font-size: 28px;
          font-weight: 700;
          color: $text-primary;
          line-height: 1.2;
        }
        
        .stat-label {
          font-size: 14px;
          color: $text-muted;
          margin-top: 4px;
        }
      }
    }
  }
  
  .charts-row {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    margin-bottom: 24px;
    
    .chart-container {
      background: linear-gradient(145deg, rgba(0, 40, 80, 0.6), rgba(0, 20, 40, 0.8));
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 12px;
      padding: 20px;
      position: relative;
      
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        height: 2px;
        background: linear-gradient(90deg, transparent, $primary-color, transparent);
      }
      
      .chart-header {
        margin-bottom: 16px;
        
        .chart-title {
          font-size: 16px;
          font-weight: 600;
          color: $primary-color;
        }
      }
      
      .chart-body {
        height: 300px;
      }
    }
  }
}

@media (max-width: 1400px) {
  .dashboard-page .stats-row {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1000px) {
  .dashboard-page .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .dashboard-page .charts-row {
    grid-template-columns: 1fr;
  }
}
</style>
