<template>
  <div class="select-input">
    <el-input v-model="modelVal" type="text" style="width:100%" placeholder="请选择规格" readonly @focus="mak = true" @blur="outSelect(false)" />
    <div v-if="mak && productSpecsData.length" class="flavor-select">
      <span v-for="(it, ind) in productSpecsData" :key="ind" class="items" @mousedown.prevent="checkOption(it, ind)">{{ it.name }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps<{
  productSpecsData: any[]
  index: number
  value: string
}>()
const emit = defineEmits(['select'])

const modelVal = ref(props.value)
const mak = ref(false)

watch(() => props.value, (v) => { modelVal.value = v })

function outSelect() { setTimeout(() => { mak.value = false }, 200) }
function checkOption(val: any) {
  emit('select', val.name, props.index)
  modelVal.value = val.name
}
</script>

<style lang="scss" scoped>
.select-input {
  position: relative;
  width: 100%;
  min-width: 100px;
  .flavor-select {
    position: absolute;
    width: 100%;
    border-radius: 6px;
    border: 1px solid #E2E8F0;
    line-height: 30px;
    text-align: center;
    background: #fff;
    top: 42px;
    z-index: 99;
    box-shadow: 0 4px 12px rgba(0,0,0,0.08);
    .items {
      cursor: pointer;
      display: inline-block;
      width: 100%;
      line-height: 35px;
      border-bottom: 1px solid #f4f4f4;
      color: #666;
      &:hover { background-color: #EEF2FF; color: #635BFF; }
    }
  }
}
</style>
