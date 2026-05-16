<template>
  <el-card class="chart-card">
    <template #header><span class="card-title">数据概览</span></template>
    <div class="overview-grid">
      <div class="overview-item" v-for="item in items" :key="item.label">
        <p class="item-label">{{ item.label }}</p>
        <p class="item-value">{{ item.value }}</p>
        <p class="item-growth" v-if="item.growth !== undefined">
          同比增长
          <span :class="item.growth > 0 ? 'up' : item.growth < 0 ? 'down' : ''">
            {{ item.growth > 0 ? '+' : '' }}{{ item.growth }}%
          </span>
        </p>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{ overviewData: any }>()

const items = computed(() => {
  const d = props.overviewData
  if (!d) return []
  return [
    { label: '营业额', value: d.turnover || 0, growth: d.turnoverGrowth },
    { label: '有效订单', value: d.validOrderCount || 0, growth: d.validOrderCountGrowth },
    { label: '订单完成率', value: ((d.orderCompletionRate || 0) * 100).toFixed(2) + '%', growth: d.orderCompletionRateGrowth },
    { label: '平均客单价', value: (d.unitPrice || 0).toFixed(2), growth: d.unitPriceGrowth },
    { label: '用户总量', value: d.totalUsers || 0, growth: undefined },
    { label: '新增用户', value: d.newUsers || 0, growth: d.newUsersGrowth },
  ]
})
</script>

<style lang="scss" scoped>
.chart-card { margin-bottom: 0; }
.card-title { font-size: 15px; font-weight: 600; }
.overview-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
.overview-item {
  background: #F8FAFC;
  border-radius: 8px;
  padding: 20px;
  .item-label { font-size: 14px; color: #64748B; }
  .item-value { font-weight: 700; font-size: 24px; line-height: 34px; padding: 8px 0 6px; color: #1E293B; }
  .item-growth { color: #64748B; font-size: 13px;
    span { font-weight: 600; }
    .up { color: #EF4444; }
    .down { color: #10B981; }
  }
}
</style>
