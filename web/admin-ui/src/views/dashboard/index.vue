<template>
  <div class="page-container">
    <div class="page-header">
      <h2>工作台</h2>
      <p>欢迎回来，{{ userName }}</p>
    </div>

    <!-- Stats cards -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in statsData" :key="stat.label">
        <div class="stat-icon" :style="{ background: stat.bg }">{{ stat.icon }}</div>
        <div class="stat-info">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value">{{ stat.value }}</div>
        </div>
      </div>
    </div>

    <!-- Charts row -->
    <div class="charts-grid">
      <div class="chart-card">
        <div class="chart-header"><span>近 7 日营业额趋势</span></div>
        <v-chart :option="turnoverOption" autoresize style="height:220px" />
      </div>
      <div class="chart-card">
        <div class="chart-header"><span>今日订单分布</span></div>
        <v-chart :option="orderPieOption" autoresize style="height:220px" />
      </div>
    </div>

    <!-- Bottom row: product/combo overview + recent orders -->
    <div class="bottom-grid">
      <div class="chart-card">
        <div class="chart-header"><span>商品与组合</span></div>
        <div class="overview-bars">
          <div class="overview-row">
            <span class="overview-label">已上架商品</span>
            <div class="bar-track"><div class="bar-fill green" :style="{ width: productPercent('sold') }" /></div>
            <span class="overview-num">{{ productsData?.sold || 0 }}</span>
          </div>
          <div class="overview-row">
            <span class="overview-label">已下架商品</span>
            <div class="bar-track"><div class="bar-fill gray" :style="{ width: productPercent('discontinued') }" /></div>
            <span class="overview-num">{{ productsData?.discontinued || 0 }}</span>
          </div>
          <div class="overview-row">
            <span class="overview-label">已上架组合</span>
            <div class="bar-track"><div class="bar-fill blue" :style="{ width: comboPercent('sold') }" /></div>
            <span class="overview-num">{{ comboData?.sold || 0 }}</span>
          </div>
          <div class="overview-row">
            <span class="overview-label">已下架组合</span>
            <div class="bar-track"><div class="bar-fill gray" :style="{ width: comboPercent('discontinued') }" /></div>
            <span class="overview-num">{{ comboData?.discontinued || 0 }}</span>
          </div>
        </div>
      </div>

      <div class="chart-card">
        <div class="chart-header"><span>近期订单</span></div>
        <div class="recent-orders">
          <div class="order-item" v-for="o in recentOrders" :key="o.number">
            <span class="order-num">#{{ o.number }}</span>
            <span class="order-customer">{{ o.consignee }}</span>
            <span class="order-amount">￥{{ o.amount }}</span>
            <el-tag :type="orderStatusType(o.status)" effect="light" size="small">{{ orderStatusText(o.status) }}</el-tag>
          </div>
          <div v-if="!recentOrders.length" class="empty-hint">暂无订单</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getBusinessData, getOrderData, getOverviewProducts, getComboStatistics, getTurnoverStatistics } from '@/api/index'
import { getOrderDetailPage } from '@/api/order'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

use([LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent, CanvasRenderer])

const userStore = useUserStore()
const userName = ref(userStore.userInfo?.name || userStore.userInfo?.userName || '管理员')

const statsData = ref<any[]>([])
const productsData = ref<any>({})
const comboData = ref<any>({})
const recentOrders = ref<any[]>([])
const turnoverData = ref<number[]>([])

const turnoverOption = computed(() => ({
  grid: { top: 8, right: 8, bottom: 0, left: 36 },
  xAxis: { data: ['6天前','5天前','4天前','3天前','2天前','昨天','今天'], axisLabel: { fontSize: 11, color: '#94A3B8' }, axisLine: { show: false }, axisTick: { show: false } },
  yAxis: { axisLabel: { fontSize: 11, color: '#94A3B8' }, splitLine: { lineStyle: { color: '#F1F5F9' } } },
  series: [{ data: turnoverData.value, type: 'line', smooth: true, symbol: 'circle', symbolSize: 4, lineStyle: { color: '#635BFF', width: 2 }, itemStyle: { color: '#635BFF' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(99,91,255,0.12)' }, { offset: 1, color: 'rgba(99,91,255,0)' }] } } }],
  tooltip: { trigger: 'axis' },
}))

const orderPieOption = ref<any>({})

function productPercent(k: string) {
  const total = (productsData.value?.sold || 0) + (productsData.value?.discontinued || 0)
  if (!total) return '0%'
  return ((productsData.value?.[k] || 0) / total * 100).toFixed(0) + '%'
}
function comboPercent(k: string) {
  const total = (comboData.value?.sold || 0) + (comboData.value?.discontinued || 0)
  if (!total) return '0%'
  return ((comboData.value?.[k] || 0) / total * 100).toFixed(0) + '%'
}

async function fetchData() {
  try {
    const [bizRes, orderRes, productRes, comboRes] = await Promise.all([
      getBusinessData(), getOrderData(), getOverviewProducts(), getComboStatistics()
    ])
    const biz = bizRes.data?.data || {}
    statsData.value = [
      { label: '今日营业额', value: '￥' + (biz.turnover || 0), icon: '💰', bg: 'linear-gradient(135deg, #EEF2FF, #E0E7FF)' },
      { label: '有效订单', value: biz.validOrderCount || 0, icon: '📋', bg: 'linear-gradient(135deg, #F0FDF4, #DCFCE7)' },
      { label: '订单完成率', value: (biz.orderCompletionRate || 0) + '%', icon: '✅', bg: 'linear-gradient(135deg, #FEF3C7, #FDE68A)' },
      { label: '新增用户', value: biz.newUsers || 0, icon: '👤', bg: 'linear-gradient(135deg, #FCE7F3, #FBCFE8)' },
    ]
    orderPieOption.value = {
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, textStyle: { fontSize: 11 } },
      series: [{
        type: 'pie', radius: ['55%', '80%'], center: ['50%', '45%'], avoidLabelOverlap: false,
        label: { show: false },
        itemStyle: { borderColor: '#fff', borderWidth: 2 },
        data: [
          { value: orderRes.data?.data?.toBeConfirmed || 0, name: '待接单', itemStyle: { color: '#F59E0B' } },
          { value: orderRes.data?.data?.confirmed || 0, name: '已接单', itemStyle: { color: '#3B82F6' } },
          { value: orderRes.data?.data?.deliveryInProgress || 0, name: '派送中', itemStyle: { color: '#8B5CF6' } },
          { value: orderRes.data?.data?.completed || 0, name: '已完成', itemStyle: { color: '#10B981' } },
          { value: orderRes.data?.data?.cancelled || 0, name: '已取消', itemStyle: { color: '#EF4444' } },
        ].filter(d => d.value > 0),
      }],
    }
    productsData.value = productRes.data?.data || {}
    comboData.value = comboRes.data?.data || {}

    // Turnover
    try {
      const tRes = await getTurnoverStatistics({ begin: '', end: '' })
      turnoverData.value = tRes.data?.data || []
    } catch { turnoverData.value = [] }

    // Recent orders
    const orderRes2 = await getOrderDetailPage({ page: 1, pageSize: 6 })
    recentOrders.value = orderRes2.data?.data?.records || []
  } catch { /* ignore */ }
}

function orderStatusType(s: number) { const map: any = { 1:'warning',2:'warning',3:'primary',4:'primary',5:'success',6:'info' }; return map[s] || 'info' }
function orderStatusText(s: number) { const map: any = { 1:'待付款',2:'待接单',3:'已接单',4:'派送中',5:'已完成',6:'已取消' }; return map[s] || '未知' }

onMounted(() => fetchData())
</script>

<style lang="scss" scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  border: 1px solid #F1F5F9;
  transition: box-shadow 0.2s;
  &:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.06); }
}

.stat-icon {
  width: 48px; height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-label { font-size: 12px; color: #64748B; margin-bottom: 4px; }
.stat-value { font-size: 22px; font-weight: 700; color: #1E293B; }

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #F1F5F9;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.chart-header {
  font-size: 14px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 12px;
}

.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

// Progress bars
.overview-bars { display: flex; flex-direction: column; gap: 16px; }
.overview-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.overview-label { width: 80px; font-size: 13px; color: #64748B; flex-shrink: 0; }
.bar-track { flex: 1; height: 8px; background: #F1F5F9; border-radius: 4px; overflow: hidden; }
.bar-fill { height: 100%; border-radius: 4px; transition: width 0.6s ease; }
.bar-fill.green { background: #10B981; }
.bar-fill.blue { background: #635BFF; }
.bar-fill.gray { background: #94A3B8; }
.overview-num { width: 32px; text-align: right; font-size: 14px; font-weight: 600; color: #1E293B; }

// Recent orders
.recent-orders { display: flex; flex-direction: column; }
.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 0;
  border-bottom: 1px solid #F1F5F9;
  &:last-child { border-bottom: none; }
}
.order-num { font-size: 12px; color: #94A3B8; width: 100px; flex-shrink: 0; }
.order-customer { font-size: 13px; color: #1E293B; flex: 1; }
.order-amount { font-size: 13px; font-weight: 600; color: #1E293B; }
.empty-hint { text-align: center; color: #94A3B8; padding: 20px; font-size: 13px; }

@media (max-width: 1024px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .charts-grid, .bottom-grid { grid-template-columns: 1fr; }
}
</style>
