<template>
  <div class="page-container">
    <div class="page-header">
      <h2>菜品管理</h2>
      <p>管理店铺所有菜品信息</p>
    </div>
    <div class="table-bar">
      <label>菜品名称：</label>
      <el-input v-model="input" placeholder="请填写菜品名称" style="width:180px" clearable @clear="init" @keyup.enter="init(true)" />
      <label style="margin-left:16px">菜品分类：</label>
      <el-select v-model="categoryId" placeholder="请选择" style="width:160px" clearable @clear="init">
        <el-option v-for="item in dishCategoryList" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <label style="margin-left:16px">售卖状态：</label>
      <el-select v-model="dishStatus" placeholder="请选择" style="width:120px" clearable @clear="init">
        <el-option v-for="item in saleStatus" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="default" class="search-btn" @click="init(true)">查询</el-button>
      <div style="flex:1" />
      <el-button @click="deleteHandle('批量', null)" style="color:#EF4444">批量删除</el-button>
      <el-button type="primary" @click="$router.push('/dish/add')">+ 新建菜品</el-button>
    </div>
    <el-card>
      <el-table :data="tableData" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="40" />
        <el-table-column prop="name" label="菜品名称" />
        <el-table-column prop="image" label="图片">
          <template #default="{ row }">
            <el-image style="width:60px;height:40px;border-radius:6px" :src="row.image" fit="cover">
              <template #error><span style="color:#ccc">暂无</span></template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="菜品分类" />
        <el-table-column label="售价">
          <template #default="{ row }">￥{{ Number(row.price).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="售卖状态">
          <template #default="{ row }">
            <el-tag :type="String(row.status)==='0'?'info':'success'" effect="light" size="small">
              {{ String(row.status)==='0'?'停售':'启售' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="最后操作时间" />
        <el-table-column label="操作" width="220" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="$router.push({ path: '/dish/add', query: { id: row.id } })">修改</el-button>
            <el-button type="danger" link size="small" @click="deleteHandle('单删', row.id)">删除</el-button>
            <el-button link size="small" @click="statusHandle(row)">{{ String(row.status)==='0'?'启售':'停售' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="counts > 10" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 40]"
          :total="counts"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="init"
          @current-change="init"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDishPage, deleteDish, dishStatusByStatus, dishCategoryList } from '@/api/dish'

const input = ref('')
const counts = ref(0)
const page = ref(1)
const pageSize = ref(10)
const checkList = ref<string[]>([])
const tableData = ref<any[]>([])
const categoryId = ref('')
const dishStatus = ref('')
const dishCategoryListRef = ref<any[]>([])
const saleStatus = [{ value: 0, label: '停售' }, { value: 1, label: '启售' }]

async function init(isSearch?: boolean) {
  try {
    const res = await getDishPage({
      page: page.value,
      pageSize: pageSize.value,
      name: input.value || undefined,
      categoryId: categoryId.value || undefined,
      status: dishStatus.value || undefined,
    })
    if (res.data.code === 1) {
      tableData.value = res.data.data?.records || []
      counts.value = Number(res.data.data?.total || 0)
    }
  } catch (err: any) {
    ElMessage.error('请求出错了：' + err.message)
  }
}

async function deleteHandle(type: string, id: any) {
  if (type === '批量' && !id && checkList.value.length === 0) {
    return ElMessage.error('请选择删除对象')
  }
  try {
    await ElMessageBox.confirm('确认删除该菜品？', '确定删除', { type: 'warning' })
    const ids = type === '批量' ? checkList.value.join(',') : id
    const res = await deleteDish(ids)
    if (res.data.code === 1) {
      ElMessage.success('删除成功')
      init()
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch { /* cancel */ }
}

async function statusHandle(row: any) {
  const params = { id: row.id, status: String(row.status) === '0' ? '1' : '0' }
  try {
    await ElMessageBox.confirm('确认更改状态？', '提示', { type: 'warning' })
    await dishStatusByStatus(params)
    ElMessage.success('状态已更改')
    init()
  } catch { /* cancel */ }
}

function handleSelectionChange(val: any[]) {
  checkList.value = val.map(n => n.id)
}

async function getCategoryList() {
  try {
    const res = await dishCategoryList({ type: 1 })
    if (res.data.code === 1) {
      dishCategoryListRef.value = (res.data.data || []).map((item: any) => ({ value: item.id, label: item.name }))
    }
  } catch { /* ignore */ }
}

onMounted(() => { init(); getCategoryList() })
</script>

<style lang="scss" scoped>
.search-btn { background:#1E293B; color:white; &:hover { opacity:0.85; color:white; } }
.pagination-wrapper { display:flex; justify-content:center; margin-top:24px; }
</style>
