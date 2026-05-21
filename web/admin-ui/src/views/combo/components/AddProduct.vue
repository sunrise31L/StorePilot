<template>
  <div class="add-product">
    <div class="left-cont">
      <div v-show="!seachKey.trim()" class="tab-but">
        <span v-for="(item, index) in productCategoryType" :key="index" :class="{ act: index === keyInd }" @click="checkTypeHandle(index, item.id)">{{ item.name }}</span>
      </div>
      <div class="tab-list">
        <div class="table" :class="{ borderNone: !productList.length }">
          <div v-if="productList.length === 0" style="padding-left:10px">
            <Empty />
          </div>
          <el-checkbox-group v-if="productList.length > 0" v-model="checkedList" @change="checkedListHandle">
            <div v-for="(item, index) in productList" :key="item.name + item.id" class="items">
              <el-checkbox :key="index" :label="item.name">
                <div class="item">
                  <span style="flex:3;text-align:left">{{ item.productName }}</span>
                  <span>{{ item.status == 0 ? '下架' : '在售' }}</span>
                  <span>{{ Number(item.price).toFixed(2) }}</span>
                </div>
              </el-checkbox>
            </div>
          </el-checkbox-group>
        </div>
      </div>
    </div>
    <div class="rit-cont">
      <div class="tit">已选商品({{ checkedListAll.length }})</div>
      <div class="items">
        <div v-for="(item, ind) in checkedListAll" :key="ind" class="item">
          <span>{{ item.productName || item.name }}</span>
          <span class="price">￥{{ Number(item.price).toFixed(2) }}</span>
          <span class="del" @click="delCheck(item.name)">✕</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { getCategoryList, queryProductList } from '@/api/product'
import Empty from '@/components/Empty/index.vue'

const props = defineProps({
  checkList: { type: Array, default: () => [] },
  seachKey: { type: String, default: '' },
})
const emit = defineEmits(['checkList'])

const productCategoryType = ref<any[]>([])
const productList = ref<any[]>([])
const allProductList = ref<any[]>([])
const keyInd = ref(0)
const checkedList = ref<any[]>([])
const checkedListAll = ref<any[]>([])
const ids: Set<any> = new Set()

watch(() => props.seachKey, (val) => {
  if (val && val.trim()) getProductForName(val.trim())
})

async function init() {
  checkedList.value = props.checkList.map((it: any) => it.name)
  checkedListAll.value = [...props.checkList].reverse()
}

async function getProductCategoryType() {
  const res = await getCategoryList({ type: 1 })
  if (res.data.code === 1) {
    productCategoryType.value = res.data.data
    getProductList(res.data.data[0].id)
  }
}

async function getProductList(id: number) {
  const res = await queryProductList({ categoryId: id })
  if (res.data.code === 1) {
    const newArr = (res.data.data || []).map((n: any) => ({
      ...n,
      productId: n.id,
      copies: 1,
      productName: n.name,
    }))
    productList.value = newArr
    if (!ids.has(id)) {
      allProductList.value = [...allProductList.value, ...newArr]
      ids.add(id)
    }
  }
}

async function getProductForName(name: string) {
  const res = await queryProductList({ name })
  if (res.data.code === 1) {
    productList.value = (res.data.data || []).map((n: any) => ({
      ...n,
      productId: n.id,
      productName: n.name,
    }))
  }
}

function checkTypeHandle(ind: number, id: number) { keyInd.value = ind; getProductList(id) }

function checkedListHandle(value: string[]) {
  checkedListAll.value.reverse()
  const list = allProductList.value.filter((item: any) => value.some((it: string) => item.name === it))
  const combined = [...checkedListAll.value, ...list]
  const seen: string[] = []
  checkedListAll.value = combined.filter((item: any) => {
    if (seen.includes(item.name)) return false
    seen.push(item.name)
    return true
  })
  if (value.length < seen.length) {
    checkedListAll.value = checkedListAll.value.filter((item: any) => value.some((it: string) => it === item.name))
  }
  emit('checkList', checkedListAll.value)
  checkedListAll.value.reverse()
}

function delCheck(name: string) {
  const idx1 = checkedList.value.findIndex(it => it === name)
  const idx2 = checkedListAll.value.findIndex((it: any) => it.name === name)
  if (idx1 > -1) checkedList.value.splice(idx1, 1)
  if (idx2 > -1) checkedListAll.value.splice(idx2, 1)
  emit('checkList', checkedListAll.value)
}

onMounted(() => { init(); getProductCategoryType() })
</script>

<style lang="scss">
.add-product .el-checkbox__label { width: 100%; }
.add-product .empty-box { margin-top: 50px; margin-bottom: 0; }
</style>
<style lang="scss" scoped>
.add-product {
  padding: 0 20px;
  display: flex;
  line-height: 40px;
  .borderNone { border: none !important; }
  .left-cont {
    display: flex;
    border-right: 1px solid #efefef;
    width: 60%;
    padding: 15px;
    .tab-but {
      width: 110px;
      font-weight: bold;
      border-right: 2px solid #f4f4f4;
      span {
        display: block;
        text-align: center;
        cursor: pointer;
        position: relative;
        color: #333;
      }
    }
    .act {
      border-color: #635BFF !important;
      color: #635BFF !important;
      &::after {
        content: ' ';
        display: inline-block;
        background-color: #635BFF;
        width: 2px;
        height: 40px;
        position: absolute;
        right: -2px;
      }
    }
    .tab-list {
      flex: 1;
      padding: 15px;
      height: 400px;
      overflow-y: auto;
      .table {
        border: 1px solid #f4f4f4;
        .items {
          border-bottom: 1px solid #f4f4f4;
          padding: 0 10px;
          display: flex;
          .item {
            display: flex;
            padding-right: 20px;
            span { display: inline-block; text-align: center; flex: 1; font-weight: normal; }
          }
        }
      }
    }
  }
  .rit-cont {
    width: 40%;
    .tit { margin: 0 15px; font-weight: bold; color: #333; }
    .items { height: 338px; padding: 4px 15px; overflow: auto; }
    .item {
      box-shadow: 0px 1px 4px 3px rgba(0,0,0,0.03);
      display: flex;
      text-align: center;
      padding: 0 10px;
      margin-bottom: 20px;
      border-radius: 6px;
      color: #818693;
      span:first-child { text-align: left; color: #20232a; flex: 70%; }
      .price { display: inline-block; flex: 70%; text-align: left; }
      .del { cursor: pointer; font-size: 14px; color: #EF4444; }
    }
  }
}
</style>
