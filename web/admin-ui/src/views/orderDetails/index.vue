<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-title">
        <h2>订单</h2>
        <span class="header-count">共 {{ counts }} 单</span>
      </div>
    </div>

    <div class="filter-bar">
      <el-input v-model="input" placeholder="搜索订单号" style="width:180px" clearable @clear="init" @keyup.enter="init">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-input v-model="phone" placeholder="搜索手机号" style="width:160px" clearable @clear="init" @keyup.enter="init">
        <template #prefix><el-icon><Phone /></el-icon></template>
      </el-input>
      <el-date-picker v-model="valueTime" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD HH:mm:ss" style="width:260px" @clear="init" />
      <el-button type="default" class="search-btn" @click="init">查询</el-button>
    </div>

    <div class="kanban-board">
      <div class="kanban-col" v-for="col in columns" :key="col.status">
        <div class="col-header" :style="{ borderTopColor: col.color }">
          <span class="col-label">{{ col.label }}</span>
          <span class="col-count" :style="{ background: col.color }">{{ col.count }}</span>
        </div>
        <div class="col-body" v-if="col.orders.length">
          <div class="order-card" v-for="o in col.orders" :key="o.id">
            <div class="oc-top">
              <span class="oc-num">#{{ o.number }}</span>
              <span class="oc-amount">￥{{ o.amount }}</span>
            </div>
            <div class="oc-info">
              <span>{{ o.consignee }}</span>
              <span>{{ o.phone }}</span>
            </div>
            <div class="oc-time">{{ o.orderTime }}</div>
            <div class="oc-actions">
              <el-button v-if="o.status===2" type="primary" size="small" @click="acceptOrder(o)">接单</el-button>
              <el-button v-if="o.status===3" type="warning" size="small" @click="deliveryOrderFn(o)">派送</el-button>
              <el-button v-if="o.status===4" type="success" size="small" @click="completeOrderFn(o)">完成</el-button>
              <el-button v-if="[2,3].includes(o.status)" type="danger" size="small" plain @click="rejectOrder(o)">拒单</el-button>
              <el-button v-if="[2,3].includes(o.status)" size="small" plain @click="cancelOrder(o)">取消</el-button>
            </div>
          </div>
          <div v-if="col.hasMore" class="col-more" @click="openDetail(col.status)">
            查看全部 {{ col.count }} 单 →
          </div>
        </div>
        <div class="col-empty" v-else>暂无订单</div>
      </div>
    </div>

    <!-- Detail dialog -->
    <el-dialog v-model="detailVisible" :title="detailTitle" width="900px" top="60px" @close="detailPage=1">
      <div class="detail-filter">
        <el-input v-model="detailInput" placeholder="搜索订单号" style="width:180px" clearable @keyup.enter="fetchDetailOrders">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="default" class="search-btn" @click="fetchDetailOrders(true)">查询</el-button>
      </div>
      <el-table :data="detailOrders" stripe max-height="55vh">
        <el-table-column prop="number" label="订单号" width="160" />
        <el-table-column prop="consignee" label="客户" width="80" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="amount" label="金额" width="90">
          <template #default="{ row }">￥{{ row.amount }}</template>
        </el-table-column>
        <el-table-column prop="orderTime" label="下单时间" width="160" />
        <el-table-column label="操作" min-width="260">
          <template #default="{ row }">
            <el-button v-if="row.status===2" type="primary" size="small" @click="acceptOrder(row)">接单</el-button>
            <el-button v-if="row.status===3" type="warning" size="small" @click="deliveryOrderFn(row)">派送</el-button>
            <el-button v-if="row.status===4" type="success" size="small" @click="completeOrderFn(row)">完成</el-button>
            <el-button v-if="[2,3].includes(row.status)" type="danger" size="small" plain @click="rejectOrder(row)">拒单</el-button>
            <el-button v-if="[2,3].includes(row.status)" size="small" plain @click="cancelOrder(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="detail-pagination">
        <el-pagination
          v-model:current-page="detailPage" v-model:page-size="detailPageSize"
          :page-sizes="[20,50,100]" :total="detailTotal"
          layout="total,sizes,prev,pager,next,jumper"
          @size-change="fetchDetailOrders" @current-change="fetchDetailOrders"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetailPage, orderAccept, deliveryOrder, completeOrder, orderCancel, orderReject, getOrderListBy } from '@/api/order'

const KANBAN_LIMIT = 20
const input = ref('')
const phone = ref('')
const valueTime = ref<any[]>([])
const counts = ref(0)

interface OrderCard { id: number; number: string; consignee: string; phone: string; amount: number; orderTime: string; status: number }
const allOrders = ref<OrderCard[]>([])
const tabCounts = ref<Record<number, number>>({})

// Detail dialog
const detailVisible = ref(false)
const detailStatus = ref(0)
const detailInput = ref('')
const detailOrders = ref<OrderCard[]>([])
const detailTotal = ref(0)
const detailPage = ref(1)
const detailPageSize = ref(20)

const columnDefs = [
  { status: 1, label: '待付款', color: '#F59E0B' },
  { status: 2, label: '待接单', color: '#F97316' },
  { status: 3, label: '已接单', color: '#3B82F6' },
  { status: 4, label: '派送中', color: '#8B5CF6' },
  { status: 5, label: '已完成', color: '#10B981' },
  { status: 6, label: '已取消', color: '#EF4444' },
]

const columns = computed(() =>
  columnDefs.map(col => {
    const matched = allOrders.value.filter(o => o.status === col.status)
    const statCount = tabCounts.value[col.status] || 0
    const displayCount = statCount || matched.length
    return {
      ...col,
      count: displayCount,
      orders: matched.slice(0, KANBAN_LIMIT),
      hasMore: displayCount > KANBAN_LIMIT,
    }
  })
)

const detailTitle = computed(() => {
  const col = columnDefs.find(c => c.status === detailStatus.value)
  return `${col?.label || ''} - 共 ${detailTotal.value} 单`
})

async function init() {
  try {
    const params: any = { page: 1, pageSize: 500 }
    if (input.value) params.number = input.value
    if (phone.value) params.phone = phone.value
    if (valueTime.value?.length === 2) {
      params.beginTime = valueTime.value[0]
      params.endTime = valueTime.value[1]
    }
    const res = await getOrderDetailPage(params)
    if (res.data.code === 1) {
      allOrders.value = res.data.data?.records || []
      counts.value = Number(res.data.data?.total || 0)
    }
  } catch (err: any) { ElMessage.error('请求出错：' + err.message) }
}

async function fetchStatistics() {
  try {
    const res = await getOrderListBy({})
    if (res.data.code === 1) {
      const d = res.data.data
      tabCounts.value = { 1: d.pendingPayment || 0, 2: d.toBeConfirmed || 0, 3: d.confirmed || 0, 4: d.deliveryInProgress || 0, 5: d.completed || 0, 6: d.cancelled || 0 }
    }
  } catch { /* ignore */ }
}

function openDetail(status: number) {
  detailStatus.value = status
  detailInput.value = ''
  detailVisible.value = true
  fetchDetailOrders(true)
}

async function fetchDetailOrders(resetPage?: any) {
  if (resetPage === true) detailPage.value = 1
  try {
    const params: any = {
      page: detailPage.value,
      pageSize: detailPageSize.value,
      status: detailStatus.value,
    }
    if (detailInput.value) params.number = detailInput.value
    const res = await getOrderDetailPage(params)
    if (res.data.code === 1) {
      detailOrders.value = res.data.data?.records || []
      detailTotal.value = Number(res.data.data?.total || 0)
    }
  } catch (err: any) { ElMessage.error('请求出错：' + err.message) }
}

async function acceptOrder(row: any) { try { await orderAccept({ id: row.id }); ElMessage.success('已接单'); refreshAll() } catch {} }
async function deliveryOrderFn(row: any) { try { await deliveryOrder({ id: row.id }); ElMessage.success('已派送'); refreshAll() } catch {} }
async function completeOrderFn(row: any) { try { await completeOrder({ id: row.id }); ElMessage.success('已完成'); refreshAll() } catch {} }
async function rejectOrder(row: any) {
  try { await ElMessageBox.confirm('确认拒单？', '提示', { type: 'warning' }); await orderReject({ id: row.id }); ElMessage.success('已拒单'); refreshAll() } catch {}
}
async function cancelOrder(row: any) {
  try { await ElMessageBox.confirm('确认取消订单？', '提示', { type: 'warning' }); await orderCancel({ id: row.id }); ElMessage.success('已取消'); refreshAll() } catch {}
}

function refreshAll() { init(); fetchStatistics(); if (detailVisible.value) fetchDetailOrders() }

onMounted(() => { init(); fetchStatistics() })
</script>

<style lang="scss" scoped>
.filter-bar {
  display: flex; align-items: center; gap: 12px; margin-bottom: 20px; flex-wrap: wrap;
}
.search-btn { background: #1E293B; color: white; &:hover { opacity: 0.85; color: white; } }

.kanban-board {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
  height: calc(100vh - 220px);
  min-height: 400px;
}

.kanban-col {
  flex: 1;
  min-width: 220px;
  max-width: 280px;
  background: #F8FAFC;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
}

.col-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px 10px;
  border-top: 3px solid;
  border-radius: 12px 12px 0 0;
  flex-shrink: 0;
}
.col-label { font-size: 14px; font-weight: 600; color: #1E293B; }
.col-count {
  min-width: 22px; height: 22px;
  border-radius: 9999px;
  color: white; font-size: 12px; font-weight: 600;
  display: flex; align-items: center; justify-content: center;
  padding: 0 6px;
}

.col-body {
  flex: 1;
  padding: 0 12px 12px;
  display: flex; flex-direction: column; gap: 10px;
  overflow-y: auto;
}

.order-card {
  background: white;
  border-radius: 10px;
  padding: 12px;
  border: 1px solid #F1F5F9;
  box-shadow: 0 1px 2px rgba(0,0,0,0.03);
  transition: box-shadow 0.15s;
  flex-shrink: 0;
  &:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
}

.oc-top {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;
}
.oc-num { font-size: 13px; font-weight: 600; color: #1E293B; }
.oc-amount { font-size: 14px; font-weight: 700; color: #1E293B; }

.oc-info {
  display: flex; gap: 12px; font-size: 12px; color: #64748B; margin-bottom: 4px;
}
.oc-time { font-size: 11px; color: #94A3B8; margin-bottom: 10px; }
.oc-actions { display: flex; gap: 6px; flex-wrap: wrap; }

.col-empty {
  padding: 24px;
  text-align: center;
  color: #94A3B8;
  font-size: 13px;
}

.col-more {
  text-align: center;
  padding: 10px;
  color: #635BFF;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.15s;
  &:hover { background: rgba(99, 91, 255, 0.06); }
}

// Detail dialog
.detail-filter {
  display: flex; gap: 8px; margin-bottom: 16px;
}
.detail-pagination {
  display: flex; justify-content: flex-end; margin-top: 16px;
}

@media (max-width: 1400px) { .kanban-col { min-width: 180px; } }
@media (max-width: 900px) {
  .kanban-board { flex-wrap: wrap; height: auto; }
  .kanban-col { min-width: 100%; max-width: 100%; }
}
</style>
