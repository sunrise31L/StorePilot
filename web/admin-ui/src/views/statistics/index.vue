<template>
  <div class="page-container statistics-page">
    <TitleIndex :flag="flag" :tate-data="tateData" @send-title-ind="getTitleNum" />
    <div class="charts-row">
      <TurnoverStatistics :turnoverdata="turnoverData" />
      <UserStatistics :userdata="userData" />
    </div>
    <div class="charts-row">
      <OrderStatistics :orderdata="orderData" :overview-data="overviewData" />
      <Top :top10data="top10Data" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { getDataOverView, getTurnoverStatistics, getUserStatistics, getOrderStatistics, getTop } from '@/api/index'
import { get1stAndToday, past7Day, past30Day, pastWeek, pastMonth } from '@/utils/formValidate'
import TitleIndex from './components/titleIndex.vue'
import TurnoverStatistics from './components/turnoverStatistics.vue'
import UserStatistics from './components/userStatistics.vue'
import OrderStatistics from './components/orderStatistics.vue'
import Top from './components/top10.vue'

const flag = ref(2)
const tateData = ref<string[]>([])
const overviewData = ref<any>({})
const turnoverData = ref<any>({})
const userData = ref<any>({})
const orderData = ref<any>({ data: {} })
const top10Data = ref<any>({})

async function init(begin: string, end: string) {
  await nextTick()
  getTurnoverStatisticsData(begin, end)
  getUserStatisticsData(begin, end)
  getOrderStatisticsData(begin, end)
  getTopData(begin, end)
}

async function getTurnoverStatisticsData(begin: string, end: string) {
  const res = await getTurnoverStatistics({ begin, end })
  const d = res.data.data
  turnoverData.value = {
    dateList: d.dateList.split(','),
    turnoverList: d.turnoverList.split(','),
  }
}

async function getUserStatisticsData(begin: string, end: string) {
  const res = await getUserStatistics({ begin, end })
  const d = res.data.data
  userData.value = {
    dateList: d.dateList.split(','),
    totalUserList: d.totalUserList.split(','),
    newUserList: d.newUserList.split(','),
  }
}

async function getOrderStatisticsData(begin: string, end: string) {
  const res = await getOrderStatistics({ begin, end })
  const d = res.data.data
  orderData.value = {
    data: {
      dateList: d.dateList.split(','),
      orderCountList: d.orderCountList.split(','),
      validOrderCountList: d.validOrderCountList.split(','),
    },
    totalOrderCount: d.totalOrderCount,
    validOrderCount: d.validOrderCount,
    orderCompletionRate: d.orderCompletionRate,
  }
}

async function getTopData(begin: string, end: string) {
  const res = await getTop({ begin, end })
  const d = res.data.data
  top10Data.value = {
    nameList: d.nameList.split(',').reverse(),
    numberList: d.numberList.split(',').reverse(),
  }
}

function getTitleNum(data: number) {
  switch (data) {
    case 1: tateData.value = get1stAndToday(); break
    case 2: tateData.value = past7Day(); break
    case 3: tateData.value = past30Day(); break
    case 4: tateData.value = pastWeek(); break
    case 5: tateData.value = pastMonth(); break
  }
  init(tateData.value[0], tateData.value[1])
}

getTitleNum(2)
</script>

<style lang="scss" scoped>
.statistics-page {
  padding: 24px;
}
.charts-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  & > * {
    flex: 1;
    min-width: 0;
  }
}
</style>
