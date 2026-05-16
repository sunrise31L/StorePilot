<template>
  <el-card class="chart-card">
    <template #header><span class="card-title">订单统计</span></template>
    <div class="order-proportion">
      <div>
        <p>订单完成率</p>
        <p>{{ ((orderdata.orderCompletionRate || 0) * 100).toFixed(1) }}%</p>
      </div>
      <div class="symbol">=</div>
      <div>
        <p>有效订单</p>
        <p>{{ orderdata.validOrderCount || 0 }}</p>
      </div>
      <div class="symbol">/</div>
      <div>
        <p>订单总数</p>
        <p>{{ orderdata.totalOrderCount || 0 }}</p>
      </div>
    </div>
    <div id="ordermain" style="width:100%;height:300px"></div>
    <ul class="legend-line">
      <li class="one"><span></span>订单总数（个）</li>
      <li class="three"><span></span>有效订单（个）</li>
    </ul>
  </el-card>
</template>

<script setup lang="ts">
import { watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{ orderdata: any; overviewData: any }>()

watch(() => props.orderdata, () => { nextTick(() => initChart()) })

function initChart() {
  const dom = document.getElementById('ordermain')
  if (!dom) return
  const chart = echarts.init(dom)
  chart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: '#fff', borderRadius: 2, textStyle: { color: '#333', fontSize: 12, fontWeight: 300 } },
    grid: { top: '5%', left: '20', right: '50', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category', boundaryGap: false,
      axisLabel: { textStyle: { color: '#666', fontSize: '12px' } },
      axisLine: { lineStyle: { color: '#E5E4E4', width: 1 } },
      data: props.orderdata.data.dateList,
    },
    yAxis: [{ type: 'value', min: 0, interval: 50, axisLabel: { textStyle: { color: '#666', fontSize: '12px' } } }],
    series: [
      {
        name: '订单总数', type: 'line', smooth: false, showSymbol: false, symbolSize: 10,
        itemStyle: { normal: { color: '#635BFF', lineStyle: { color: '#635BFF' } }, emphasis: { color: '#fff', borderWidth: 5, borderColor: '#635BFF' } },
        data: props.orderdata.data.orderCountList,
      },
      {
        name: '有效订单', type: 'line', smooth: false, showSymbol: false, symbolSize: 10,
        itemStyle: { normal: { color: '#EF4444', lineStyle: { color: '#EF4444' } }, emphasis: { color: '#fff', borderWidth: 5, borderColor: '#EF4444' } },
        data: props.orderdata.data.validOrderCountList,
      },
    ],
  })
}
</script>

<style lang="scss" scoped>
.chart-card { margin-bottom: 0; }
.card-title { font-size: 15px; font-weight: 600; }
.order-proportion {
  display: flex; padding-bottom: 10px; color: #64748B; font-size: 12px; gap: 20px; align-items: flex-end;
  & > div p:last-child { font-size: 16px; font-weight: 700; color: #1E293B; padding-top: 5px; }
  .symbol { padding: 10px 0 0; font-size: 16px; }
}
.legend-line {
  width: 360px; margin: -10px auto 0; display: flex; justify-content: center;
  li { font-size: 12px; color: #666; padding: 0 6px; display: flex; align-items: center;
    span { display: inline-block; width: 12px; height: 2px; margin-right: 8px; }
    &.one span { background: #635BFF; }
    &.three span { background: #EF4444; }
  }
}
</style>
