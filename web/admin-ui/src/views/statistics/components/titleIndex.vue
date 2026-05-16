<template>
  <div class="title-index">
    <div class="month">
      <ul class="tabs">
        <li v-for="(item, index) in tabsParam" :key="index" :class="{ active: index === nowIndex }" @click="toggleTabs(index)">
          {{ item }}
        </li>
      </ul>
    </div>
    <div class="get-time">
      <p>已选时间：{{ tateData[0] }} 至 {{ tateData[tateData.length - 1] }}</p>
    </div>
    <el-button class="export-btn" @click="handleExport">数据导出</el-button>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { exportInfor } from '@/api/index'

const props = defineProps<{ flag: number; tateData: string[] }>()
const emit = defineEmits(['sendTitleInd'])

const nowIndex = ref(1)
const tabsParam = ['昨日', '近7日', '近30日', '本周', '本月']

watch(() => props.flag, (val) => { nowIndex.value = val - 1 })

function toggleTabs(index: number) {
  nowIndex.value = index
  emit('sendTitleInd', index + 1)
}

async function handleExport() {
  try {
    await ElMessageBox.confirm('是否确认导出最近30天运营数据?', '提示', { type: 'warning' })
    const { data } = await exportInfor()
    const url = window.URL.createObjectURL(data)
    const a = document.createElement('a')
    document.body.appendChild(a)
    a.href = url
    a.download = '运营数据统计报表.xlsx'
    a.click()
    window.URL.revokeObjectURL(url)
  } catch { /* cancel */ }
}
</script>

<style lang="scss" scoped>
.title-index {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  gap: 16px;
  .month ul.tabs {
    display: flex;
    height: 40px;
    line-height: 38px;
    border: 1px solid #E2E8F0;
    border-radius: 8px;
    padding: 0;
    margin: 0;
    overflow: hidden;
    li {
      position: relative;
      font-size: 14px;
      cursor: pointer;
      text-align: center;
      border-right: 1px solid #E2E8F0;
      color: #64748B;
      flex: 1;
      padding: 0 20px;
      transition: all 0.2s;
      &:last-child { border: 0 none; }
      &.active {
        background: #635BFF;
        color: #fff;
      }
      &:hover:not(.active) { background: #F1F5F9; }
    }
  }
  .get-time { font-size: 14px; color: #64748B; }
  .export-btn {
    margin-left: auto;
    background: #1E293B;
    color: #fff;
    border: none;
    &:hover { opacity: 0.85; color: #fff; }
  }
}
</style>
