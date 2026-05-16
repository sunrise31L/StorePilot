<template>
  <div class="page-container">
    <div class="page-header">
      <h2>员工管理</h2>
      <p>管理系统员工账号信息</p>
    </div>
    <div class="table-bar">
      <label>员工姓名：</label>
      <el-input v-model="input" placeholder="请输入员工姓名" style="width:180px" clearable @clear="init" @keyup.enter="initFun" />
      <el-button type="default" class="search-btn" @click="init(true)">查询</el-button>
      <div style="flex:1" />
      <el-button type="primary" @click="addEmployeeHandle('add')">+ 添加员工</el-button>
    </div>
    <el-card>
      <el-table :data="tableData" stripe>
        <el-table-column prop="name" label="员工姓名" />
        <el-table-column prop="username" label="账号" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="账号状态">
          <template #default="{ row }">
            <el-tag :type="String(row.status)==='0'?'info':'success'" effect="light" size="small">
              {{ String(row.status)==='0'?'禁用':'启用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="最后操作时间" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" :disabled="row.username==='admin'" @click="addEmployeeHandle(row.id, row.username)">修改</el-button>
            <el-button :disabled="row.username==='admin'" link size="small" :style="{ color: row.status==='1'?'#EF4444':'#10B981' }" @click="statusHandle(row)">
              {{ row.status==='1'?'禁用':'启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="counts > 10" class="pagination-wrapper">
        <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :page-sizes="[10,20,30,40]" :total="counts" layout="total,sizes,prev,pager,next,jumper" @size-change="init" @current-change="init" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeeList, enableOrDisableEmployee } from '@/api/employee'

const router = useRouter()
const input = ref('')
const counts = ref(0)
const page = ref(1)
const pageSize = ref(10)
const tableData = ref<any[]>([])
const isSearch = ref(false)

async function init(isS?: boolean) {
  isSearch.value = isS || false
  try {
    const res = await getEmployeeList({ page: page.value, pageSize: pageSize.value, name: input.value || undefined })
    if (String(res.data.code) === '1') {
      tableData.value = res.data.data?.records || []
      counts.value = Number(res.data.data?.total || 0)
    }
  } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
}

function initFun() { page.value = 1; init() }

function addEmployeeHandle(st: string, username?: string) {
  if (st === 'add') {
    router.push({ path: '/employee/add' })
  } else {
    if (username === 'admin') return
    router.push({ path: '/employee/add', query: { id: st } })
  }
}

async function statusHandle(row: any) {
  if (row.username === 'admin') return
  try {
    await ElMessageBox.confirm('确认调整该账号的状态?', '提示', { type: 'warning' })
    await enableOrDisableEmployee({ id: row.id, status: !row.status ? 1 : 0 })
    ElMessage.success('账号状态更改成功！')
    init()
  } catch { /* cancel */ }
}

onMounted(() => init())
</script>

<style lang="scss" scoped>
.search-btn { background:#1E293B; color:white; &:hover { opacity:0.85; color:white; } }
.pagination-wrapper { display:flex; justify-content:center; margin-top:24px; }
</style>
