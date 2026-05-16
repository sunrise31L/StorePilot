<template>
  <el-card class="chart-card">
    <template #header><span class="card-title">营业额统计</span></template>
    <div id="main" style="width:100%;height:320px"></div>
    <ul class="legend-line turnover">
      <li>营业额(元)</li>
    </ul>
  </el-card>
</template>

<script setup lang="ts">
import { watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{ turnoverdata: any }>()

watch(() => props.turnoverdata, () => {
  nextTick(() => initChart())
})

function initChart() {
  const dom = document.getElementById('main')
  if (!dom) return
  const chart = echarts.init(dom)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { top: '5%', left: '10', right: '50', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category', boundaryGap: false,
      axisLabel: { textStyle: { color: '#666', fontSize: '12px' } },
      axisLine: { lineStyle: { color: '#E5E4E4', width: 1 } },
      data: props.turnoverdata.dateList,
    },
    yAxis: [{ type: 'value', min: 0, axisLabel: { textStyle: { color: '#666', fontSize: '12px' } } }],
    series: [{
      name: '营业额', type: 'line', smooth: false, showSymbol: false, symbolSize: 10,
      itemStyle: { normal: { color: '#635BFF', lineStyle: { color: '#635BFF' } }, emphasis: { color: '#fff', borderWidth: 5, borderColor: '#635BFF' } },
      data: props.turnoverdata.turnoverList,
    }],
  })
}
</script>

<style lang="scss" scoped>
.chart-card { margin-bottom: 0; }
.card-title { font-size: 15px; font-weight: 600; }
.legend-line {
  width: 70px; margin: -10px auto 0; display: flex; justify-content: center;
  li { font-size: 12px; color: #666; display: flex; align-items: center;
    &::before { content: ''; display: inline-block; width: 12px; height: 2px; background: #635BFF; margin-right: 8px; }
  }
}
</style>
