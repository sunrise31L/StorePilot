<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-title">
        <h2>组合</h2>
        <span class="header-count">共 {{ counts }} 件</span>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="$router.push('/combo/add')">添加组合</el-button>
      </div>
    </div>

    <!-- Search bar -->
    <div class="filter-bar">
      <el-input v-model="input" placeholder="搜索组合名称" style="width:200px" clearable @clear="init" @keyup.enter="initFun">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="categoryId" placeholder="全部分类" style="width:150px" clearable @clear="init">
        <el-option v-for="item in productCategoryListRef" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="comboStatus" placeholder="全部状态" style="width:120px" clearable @clear="init">
        <el-option v-for="item in saleStatus" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <div style="flex:1" />
      <el-button @click="deleteHandle('批量', null)" style="color:#EF4444">批量删除</el-button>
      <el-button type="primary" @click="$router.push('/combo/add')">+ 新建组合</el-button>
    </div>

    <!-- Card grid -->
    <div class="card-grid" v-if="tableData.length">
      <div class="item-card" v-for="row in tableData" :key="row.id" :class="{ selected: checkList.includes(row.id) }" @click="toggleSelect(row.id)">
        <div class="card-img">
          <el-image :src="row.image" fit="cover">
            <template #error><div class="img-placeholder">🍱</div></template>
          </el-image>
          <span class="card-status" :class="String(row.status)==='0'?'off':'on'">{{ String(row.status)==='0'?'下架':'上架' }}</span>
        </div>
        <div class="card-info">
          <div class="card-name">{{ row.name }}</div>
          <div class="card-meta">{{ row.categoryName || '未分类' }}</div>
          <div class="card-bottom">
            <span class="card-price">￥{{ Number(row.price).toFixed(2) }}</span>
            <span class="card-time">{{ row.updateTime }}</span>
          </div>
        </div>
        <div class="card-actions">
          <el-button size="small" circle @click.stop="$router.push({ path: '/combo/add', query: { id: row.id } })"><el-icon><Edit /></el-icon></el-button>
          <el-button size="small" circle @click.stop="statusHandle(row)"><el-icon><Switch /></el-icon></el-button>
          <el-button size="small" circle @click.stop="deleteHandle('单删', row.id)" style="color:#EF4444"><el-icon><Delete /></el-icon></el-button>
        </div>
      </div>
    </div>
    <el-card v-else style="text-align:center;padding:40px;color:#94A3B8">暂无组合数据</el-card>

    <div v-if="counts > pageSize" class="pagination-wrapper">
      <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :page-sizes="[12,24,36]" :total="counts" layout="total,sizes,prev,pager,next,jumper" @size-change="init" @current-change="init" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getComboPage, deleteCombo, comboStatusByStatus } from '@/api/combo'
import { productCategoryList } from '@/api/product'

const input = ref('')
const counts = ref(0)
const page = ref(1)
const pageSize = ref(12)
const checkList = ref<number[]>([])
const tableData = ref<any[]>([])
const categoryId = ref('')
const comboStatus = ref('')
const productCategoryListRef = ref<any[]>([])
const saleStatus = [{ value: 0, label: '下架' }, { value: 1, label: '上架' }]

function toggleSelect(id: number) {
  const idx = checkList.value.indexOf(id)
  if (idx > -1) checkList.value.splice(idx, 1)
  else checkList.value.push(id)
}

async function init(isSearch?: boolean) {
  if (isSearch) page.value = 1
  try {
    const res = await getComboPage({
      page: page.value, pageSize: pageSize.value,
      name: input.value || undefined,
      categoryId: categoryId.value || undefined,
      status: comboStatus.value !== '' ? comboStatus.value : undefined,
    })
    if (res.data.code === 1) {
      tableData.value = res.data.data?.records || []
      counts.value = Number(res.data.data?.total || 0)
    } else ElMessage.error(res.data.msg)
  } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
}

function initFun() { page.value = 1; init() }

async function deleteHandle(type: string, id: any) {
  if (type === '批量' && !id && checkList.value.length === 0) return ElMessage.error('请选择删除对象')
  try {
    await ElMessageBox.confirm('确定删除该组合?', '确定删除', { type: 'warning' })
    const ids = type === '批量' ? checkList.value.join(',') : id
    const res = await deleteCombo(ids)
    if (res.data.code === 1) { ElMessage.success('删除成功'); checkList.value = []; init() }
    else ElMessage.error(res.data.msg)
  } catch { /* cancel */ }
}

async function statusHandle(row: any) {
  const params = { ids: row.id, status: row.status ? '0' : '1' }
  try {
    await ElMessageBox.confirm('确认更改该组合状态?', '提示', { type: 'warning' })
    await comboStatusByStatus(params)
    ElMessage.success('组合状态已经更改成功！')
    init()
  } catch { /* cancel */ }
}

async function getCategoryList() {
  try {
    const res = await productCategoryList({ type: 2 })
    if (res.data.code === 1) productCategoryListRef.value = (res.data.data || []).map((item: any) => ({ value: item.id, label: item.name }))
  } catch { /* ignore */ }
}

onMounted(() => { init(); getCategoryList() })
</script>

<style lang="scss" scoped>
.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.item-card {
  position: relative;
  background: white;
  border-radius: 12px;
  border: 1px solid #F1F5F9;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s ease;
  &:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.08); transform: translateY(-2px); }
  &.selected { border-color: #635BFF; box-shadow: 0 0 0 2px rgba(99,91,255,0.15); }
}

.card-img {
  position: relative;
  height: 140px;
  background: #F8FAFC;
  .el-image { width: 100%; height: 100%; }
}
.img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  background: #F1F5F9;
}

.card-status {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 2px 8px;
  border-radius: 9999px;
  font-size: 11px;
  font-weight: 500;
  &.on { background: rgba(16,185,129,0.15); color: #059669; }
  &.off { background: rgba(148,163,184,0.15); color: #64748B; }
}

.card-info {
  padding: 12px 14px;
}
.card-name { font-size: 14px; font-weight: 600; color: #1E293B; margin-bottom: 4px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.card-meta { font-size: 12px; color: #94A3B8; margin-bottom: 8px; }
.card-bottom { display: flex; justify-content: space-between; align-items: center; }
.card-price { font-size: 16px; font-weight: 700; color: #1E293B; }
.card-time { font-size: 11px; color: #CBD5E1; }

.card-actions {
  position: absolute;
  bottom: 0;
  left: 0; right: 0;
  display: flex;
  justify-content: center;
  gap: 8px;
  padding: 10px;
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(4px);
  opacity: 0;
  transition: opacity 0.2s;
}
.item-card:hover .card-actions { opacity: 1; }

.pagination-wrapper { display: flex; justify-content: center; margin-top: 24px; }

@media (max-width: 1400px) { .card-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 1024px) { .card-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 640px) { .card-grid { grid-template-columns: 1fr; } }
</style>
