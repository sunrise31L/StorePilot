<template>
  <el-card class="chart-card">
    <template #header><span class="card-title">销量排名TOP10</span></template>
    <div id="top" style="width:100%;height:380px"></div>
  </el-card>
</template>

<script setup lang="ts">
import { watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{ top10data: any }>()

watch(() => props.top10data, () => { nextTick(() => initChart()) })

function initChart() {
  const dom = document.getElementById('top')
  if (!dom) return
  const chart = echarts.init(dom)
  chart.setOption({
    tooltip: { trigger: 'axis', backgroundColor: '#fff', borderRadius: 2, textStyle: { color: '#333', fontSize: 12, fontWeight: 300 } },
    grid: { top: '-10px', left: '0', right: '0', bottom: '0', containLabel: true },
    xAxis: { show: false },
    yAxis: {
      axisLine: { show: false }, axisTick: { show: false, alignWithLabel: true },
      type: 'category', axisLabel: { textStyle: { color: '#666', fontSize: '12px' } },
      data: props.top10data.nameList,
    },
    series: [{
      data: props.top10data.numberList, type: 'bar', showBackground: true,
      backgroundStyle: { color: '#F8FAFC' },
      barWidth: 20, barGap: '80%', barCategoryGap: '80%',
      itemStyle: {
        emphasis: { barBorderRadius: 30 },
        normal: {
          barBorderRadius: [0, 10, 10, 0],
          color: new echarts.graphic.LinearGradient(1, 0, 0, 0, [
            { offset: 0, color: '#635BFF' },
            { offset: 1, color: '#8B5CF6' },
          ]),
          label: { show: true, formatter: '{@score}', color: '#1E293B', position: ['8', '5'] },
        },
      },
    }],
  })
}
</script>

<style lang="scss" scoped>
.chart-card { margin-bottom: 0; }
.card-title { font-size: 15px; font-weight: 600; }
</style>
