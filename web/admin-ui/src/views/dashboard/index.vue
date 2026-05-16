<template>
  <div class="page-container">
    <div class="page-header"><h2>工作台</h2><p>欢迎回来，{{ userName }}</p></div>

    <!-- Stats overview -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in statsData" :key="stat.label">
        <div class="stat-icon" :style="{ background: stat.bg }">{{ stat.icon }}</div>
        <div class="stat-info">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value">{{ stat.value }}</div>
        </div>
      </div>
    </div>

    <!-- Order overview -->
    <div class="section-grid">
      <el-card class="section-card">
        <template #header><span class="card-title">今日订单概览</span></template>
        <div class="order-stats">
          <div class="order-stat" v-for="o in orderStats" :key="o.label">
            <span class="order-stat-value">{{ o.value }}</span>
            <span class="order-stat-label">{{ o.label }}</span>
          </div>
        </div>
      </el-card>

      <el-card class="section-card">
        <template #header><span class="card-title">菜品与套餐总览</span></template>
        <div class="menu-overview">
          <div class="menu-stat">
            <span class="menu-label">已启售菜品</span>
            <span class="menu-value">{{ dishesData?.sold || 0 }}</span>
          </div>
          <div class="menu-stat">
            <span class="menu-label">已停售菜品</span>
            <span class="menu-value">{{ dishesData?.discontinued || 0 }}</span>
          </div>
          <el-divider />
          <div class="menu-stat">
            <span class="menu-label">已启售套餐</span>
            <span class="menu-value">{{ setMealData?.sold || 0 }}</span>
          </div>
          <div class="menu-stat">
            <span class="menu-label">已停售套餐</span>
            <span class="menu-value">{{ setMealData?.discontinued || 0 }}</span>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Recent orders -->
    <el-card>
      <template #header><span class="card-title">近期订单</span></template>
      <el-table :data="recentOrders" stripe>
        <el-table-column prop="number" label="订单号" />
        <el-table-column prop="consignee" label="客户" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="amount" label="金额" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="orderStatusType(row.status)" effect="light" size="small">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderTime" label="下单时间" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getBusinessData, getOrderData, getOverviewDishes, getSetMealStatistics } from '@/api/index'
import { getOrderDetailPage } from '@/api/order'

const userStore = useUserStore()
const userName = ref(userStore.userInfo?.name || userStore.userInfo?.userName || '管理员')

const statsData = ref<any[]>([])
const orderStats = ref<any[]>([])
const dishesData = ref<any>({})
const setMealData = ref<any>({})
const recentOrders = ref<any[]>([])

async function fetchData() {
  try {
    const [bizRes, orderRes, dishRes, setMealRes] = await Promise.all([
      getBusinessData(), getOrderData(), getOverviewDishes(), getSetMealStatistics()
    ])
    const biz = bizRes.data?.data || {}
    statsData.value = [
      { label: '今日营业额', value: '￥' + (biz.turnover || 0), icon: '💰', bg: 'linear-gradient(135deg, #EEF2FF, #E0E7FF)' },
      { label: '有效订单', value: biz.validOrderCount || 0, icon: '📋', bg: 'linear-gradient(135deg, #F0FDF4, #DCFCE7)' },
      { label: '订单完成率', value: (biz.orderCompletionRate || 0) + '%', icon: '✅', bg: 'linear-gradient(135deg, #FEF3C7, #FDE68A)' },
      { label: '新增用户', value: biz.newUsers || 0, icon: '👤', bg: 'linear-gradient(135deg, #FCE7F3, #FBCFE8)' },
    ]
    orderStats.value = [
      { label: '待接单', value: orderRes.data?.data?.toBeConfirmed || 0 },
      { label: '已接单', value: orderRes.data?.data?.confirmed || 0 },
      { label: '派送中', value: orderRes.data?.data?.deliveryInProgress || 0 },
      { label: '已完成', value: orderRes.data?.data?.completed || 0 },
      { label: '已取消', value: orderRes.data?.data?.cancelled || 0 },
    ]
    dishesData.value = dishRes.data?.data || {}
    setMealData.value = setMealRes.data?.data || {}

    // Recent orders
    const orderRes2 = await getOrderDetailPage({ page: 1, pageSize: 5 })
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
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-label { font-size: 12px; color: #64748B; margin-bottom: 4px; }
.stat-value { font-size: 22px; font-weight: 700; color: #1E293B; }

.section-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.card-title { font-size: 15px; font-weight: 600; }

.order-stats { display: flex; justify-content: space-around; }
.order-stat { text-align: center; }
.order-stat-value { font-size: 24px; font-weight: 700; color: #1E293B; display: block; }
.order-stat-label { font-size: 12px; color: #64748B; margin-top: 4px; }

.menu-overview { display: flex; flex-direction: column; gap: 12px; }
.menu-stat { display: flex; justify-content: space-between; align-items: center; }
.menu-label { font-size: 13px; color: #64748B; }
.menu-value { font-size: 16px; font-weight: 600; color: #1E293B; }

@media (max-width: 1024px) { .stats-grid { grid-template-columns: repeat(2, 1fr); } .section-grid { grid-template-columns: 1fr; } }
</style>
