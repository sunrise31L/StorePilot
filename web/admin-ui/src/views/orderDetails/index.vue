<template>
  <div class="page-container">
    <div class="page-header"><h2>订单管理</h2><p>处理所有订单，查看订单状态</p></div>
    <div class="table-bar">
      <label>订单号：</label>
      <el-input v-model="input" placeholder="请填写订单号" style="width:200px" clearable @clear="init" @keyup.enter="init" />
      <label style="margin-left:16px">手机号：</label>
      <el-input v-model="phone" placeholder="请填写手机号" style="width:200px" clearable @clear="init" @keyup.enter="init" />
      <label style="margin-left:16px">下单时间：</label>
      <el-date-picker v-model="valueTime" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD HH:mm:ss" style="width:260px" @clear="init" />
      <el-button type="default" class="search-btn" @click="init">查询</el-button>
    </div>

    <el-tabs v-model="orderStatus" @tab-change="tabChange">
      <el-tab-pane v-for="tab in tabs" :key="tab.value" :label="`${tab.label} (${tab.count||0})`" :name="tab.value" />
    </el-tabs>

    <el-card>
      <el-table :data="tableData" stripe>
        <el-table-column prop="number" label="订单号" />
        <el-table-column prop="consignee" label="用户名" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="orderTime" label="下单时间" />
        <el-table-column prop="amount" label="金额">
          <template #default="{ row }">￥{{ row.amount }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.status===2" type="success" link size="small" @click="acceptOrder(row)">接单</el-button>
            <el-button v-if="row.status===3" type="warning" link size="small" @click="deliveryOrderFn(row)">派送</el-button>
            <el-button v-if="row.status===4" type="primary" link size="small" @click="completeOrderFn(row)">完成</el-button>
            <el-button v-if="[2,3].includes(row.status)" type="danger" link size="small" @click="rejectOrder(row)">拒单</el-button>
            <el-button v-if="[2,3].includes(row.status)" type="danger" link size="small" @click="cancelOrder(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="counts > 10" class="pagination-wrapper">
        <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :page-sizes="[10,20,30,40]" :total="counts" layout="total,sizes,prev,pager,next,jumper" @size-change="init" @current-change="init" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetailPage, orderAccept, deliveryOrder, completeOrder, orderCancel, orderReject, getOrderListBy } from '@/api/order'

const input = ref('')
const phone = ref('')
const valueTime = ref<any[]>([])
const orderStatus = ref('2')
const page = ref(1)
const pageSize = ref(10)
const counts = ref(0)
const tableData = ref<any[]>([])
const tabs = ref<any[]>([])

async function init() {
  try {
    const params: any = { page: page.value, pageSize: pageSize.value, status: Number(orderStatus.value) || undefined }
    if (input.value) params.number = input.value
    if (phone.value) params.phone = phone.value
    if (valueTime.value?.length === 2) {
      params.beginTime = valueTime.value[0]
      params.endTime = valueTime.value[1]
    }
    const res = await getOrderDetailPage(params)
    if (res.data.code === 1) {
      tableData.value = res.data.data?.records || []
      counts.value = Number(res.data.data?.total || 0)
    }
  } catch (err: any) { ElMessage.error('请求出错：' + err.message) }
}

async function fetchStatistics() {
  try {
    const res = await getOrderListBy({})
    if (res.data.code === 1) {
      const d = res.data.data
      tabs.value = [
        { label: '待接单', value: '2', count: d.toBeConfirmed },
        { label: '已接单', value: '3', count: d.confirmed },
        { label: '派送中', value: '4', count: d.deliveryInProgress },
        { label: '已完成', value: '5', count: 0 },
        { label: '已取消', value: '6', count: 0 },
        { label: '全部', value: '0', count: 0 },
      ]
    }
  } catch { /* ignore */ }
}

function tabChange() { page.value = 1; init() }
async function acceptOrder(row: any) { try { await orderAccept({ id: row.id }); ElMessage.success('已接单'); init(); fetchStatistics() } catch {} }
async function deliveryOrderFn(row: any) { try { await deliveryOrder({ id: row.id }); ElMessage.success('已派送'); init(); fetchStatistics() } catch {} }
async function completeOrderFn(row: any) { try { await completeOrder({ id: row.id }); ElMessage.success('已完成'); init(); fetchStatistics() } catch {} }
async function rejectOrder(row: any) {
  try { await ElMessageBox.confirm('确认拒单？', '提示', { type: 'warning' }); await orderReject({ id: row.id }); ElMessage.success('已拒单'); init(); fetchStatistics() } catch {}
}
async function cancelOrder(row: any) {
  try { await ElMessageBox.confirm('确认取消订单？', '提示', { type: 'warning' }); await orderCancel({ id: row.id }); ElMessage.success('已取消'); init(); fetchStatistics() } catch {}
}
function showDetail(_row: any) { ElMessage.info('详情功能') }

onMounted(() => { init(); fetchStatistics() })
</script>

<style lang="scss" scoped>
.search-btn { background:#1E293B; color:white; &:hover { opacity:0.85; color:white; } }
.pagination-wrapper { display:flex; justify-content:center; margin-top:24px; }
</style>
