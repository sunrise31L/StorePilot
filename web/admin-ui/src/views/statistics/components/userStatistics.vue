<template>
  <el-card class="chart-card">
    <template #header><span class="card-title">用户统计</span></template>
    <div id="usermain" style="width:100%;height:320px"></div>
    <ul class="legend-line user">
      <li class="one"><span></span>用户总量（个）</li>
      <li class="three"><span></span>新增用户（个）</li>
    </ul>
  </el-card>
</template>

<script setup lang="ts">
import { watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{ userdata: any }>()

watch(() => props.userdata, () => { nextTick(() => initChart()) })

function initChart() {
  const dom = document.getElementById('usermain')
  if (!dom) return
  const chart = echarts.init(dom)
  chart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: '#fff', borderRadius: 2, textStyle: { color: '#333', fontSize: 12, fontWeight: 300 } },
    grid: { top: '5%', left: '20', right: '50', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category', boundaryGap: false,
      axisLabel: { textStyle: { color: '#666', fontSize: '12px' } },
      axisLine: { lineStyle: { color: '#E5E4E4', width: 1 } },
      data: props.userdata.dateList,
    },
    yAxis: [{ type: 'value', min: 0, axisLabel: { textStyle: { color: '#666', fontSize: '12px' } } }],
    series: [
      {
        name: '用户总量', type: 'line', smooth: false, showSymbol: false, symbolSize: 10,
        itemStyle: { normal: { color: '#635BFF', lineStyle: { color: '#635BFF' } }, emphasis: { color: '#fff', borderWidth: 5, borderColor: '#635BFF' } },
        data: props.userdata.totalUserList,
      },
      {
        name: '新增用户', type: 'line', smooth: false, showSymbol: false, symbolSize: 10,
        itemStyle: { normal: { color: '#EF4444', lineStyle: { color: '#EF4444' } }, emphasis: { color: '#fff', borderWidth: 5, borderColor: '#EF4444' } },
        data: props.userdata.newUserList,
      },
    ],
  })
}
</script>

<style lang="scss" scoped>
.chart-card { margin-bottom: 0; }
.card-title { font-size: 15px; font-weight: 600; }
.legend-line {
  width: 260px; margin: -10px auto 0; display: flex; justify-content: center;
  li { font-size: 12px; color: #666; padding: 0 6px; display: flex; align-items: center;
    span { display: inline-block; width: 12px; height: 2px; margin-right: 8px; }
    &.one span { background: #635BFF; }
    &.three span { background: #EF4444; }
  }
}
</style>
