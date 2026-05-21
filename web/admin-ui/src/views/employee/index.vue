<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-title">
        <h2>员工</h2>
        <span class="header-count">共 {{ counts }} 人</span>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="addEmployeeHandle('add')">添加员工</el-button>
      </div>
    </div>

    <div class="filter-bar">
      <el-input v-model="input" placeholder="搜索员工姓名" style="width:200px" clearable @clear="init" @keyup.enter="initFun">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="default" class="search-btn" @click="init(true)">查询</el-button>
    </div>

    <div class="card-grid" v-if="tableData.length">
      <div class="emp-card" v-for="row in tableData" :key="row.id" :class="{ disabled: String(row.status) === '0' }" @click="editEmployee(row)">
        <div class="emp-avatar" :style="{ background: avatarColor(row.name) }">
          {{ row.name?.charAt(0) || '?' }}
        </div>
        <div class="emp-info">
          <div class="emp-name">
            {{ row.name }}
            <span v-if="row.username==='admin'" class="admin-badge">管理员</span>
          </div>
          <div class="emp-meta">@{{ row.username }}</div>
          <div class="emp-phone">{{ row.phone || '未绑定手机' }}</div>
        </div>
        <div class="emp-footer">
          <span class="status-dot" :class="String(row.status)==='1'?'on':'off'" />
          <span class="status-text">{{ String(row.status)==='1'?'已启用':'已禁用' }}</span>
          <span class="emp-time">{{ row.updateTime }}</span>
        </div>
        <div class="emp-actions" @click.stop>
          <el-button size="small" :disabled="row.username==='admin'" @click.stop="addEmployeeHandle(row.id, row.username)">
            <el-icon><Edit /></el-icon> 编辑
          </el-button>
          <el-button
            size="small"
            :disabled="row.username==='admin'"
            :style="{ color: String(row.status)==='1'?'#EF4444':'#10B981' }"
            @click.stop="statusHandle(row)"
          >
            {{ String(row.status)==='1'?'禁用':'启用' }}
          </el-button>
        </div>
      </div>
    </div>
    <el-card v-else style="text-align:center;padding:40px;color:#94A3B8">暂无员工数据</el-card>

    <div v-if="counts > pageSize" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page" v-model:page-size="pageSize"
        :page-sizes="[12,24,36]" :total="counts"
        layout="total,sizes,prev,pager,next,jumper"
        @size-change="init" @current-change="init"
      />
    </div>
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
const pageSize = ref(12)
const tableData = ref<any[]>([])

const avatarPalette = [
  'linear-gradient(135deg, #EEF2FF, #E0E7FF)',
  'linear-gradient(135deg, #F0FDF4, #DCFCE7)',
  'linear-gradient(135deg, #FEF3C7, #FDE68A)',
  'linear-gradient(135deg, #FCE7F3, #FBCFE8)',
  'linear-gradient(135deg, #EDE9FE, #DDD6FE)',
  'linear-gradient(135deg, #E0F2FE, #BAE6FD)',
  'linear-gradient(135deg, #FFEDD5, #FED7AA)',
  'linear-gradient(135deg, #ECFDF5, #A7F3D0)',
]

function avatarColor(name: string) {
  let hash = 0
  for (let i = 0; i < (name || '').length; i++) hash = name.charCodeAt(i) + ((hash << 5) - hash)
  return avatarPalette[Math.abs(hash) % avatarPalette.length]
}

async function init(isSearch?: boolean) {
  if (isSearch) page.value = 1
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

function editEmployee(row: any) {
  if (row.username === 'admin') return
  router.push({ path: '/employee/add', query: { id: row.id } })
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
.filter-bar {
  display: flex; align-items: center; gap: 12px; margin-bottom: 20px; flex-wrap: wrap;
}
.search-btn { background: #1E293B; color: white; &:hover { opacity: 0.85; color: white; } }

.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.emp-card {
  position: relative;
  background: white;
  border-radius: 12px;
  border: 1px solid #F1F5F9;
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  &:hover {
    box-shadow: 0 4px 16px rgba(0,0,0,0.08);
    transform: translateY(-2px);
    .emp-actions { opacity: 1; }
  }
  &.disabled { opacity: 0.6; }
}

.emp-avatar {
  width: 52px; height: 52px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 22px; font-weight: 700;
  color: #1E293B;
  margin-bottom: 14px;
}

.emp-info {
  margin-bottom: 12px;
}

.emp-name {
  font-size: 15px; font-weight: 600; color: #1E293B;
  margin-bottom: 4px;
  display: flex; align-items: center; gap: 8px;
}

.admin-badge {
  font-size: 10px; font-weight: 500;
  background: #EEF2FF; color: #4F46E5;
  padding: 1px 6px; border-radius: 9999px;
}

.emp-meta { font-size: 12px; color: #94A3B8; margin-bottom: 4px; }
.emp-phone { font-size: 12px; color: #64748B; }

.emp-footer {
  display: flex; align-items: center; gap: 6px;
}

.status-dot {
  width: 7px; height: 7px;
  border-radius: 50%;
  &.on { background: #10B981; box-shadow: 0 0 0 3px rgba(16,185,129,0.15); }
  &.off { background: #CBD5E1; }
}

.status-text { font-size: 12px; color: #64748B; }
.emp-time { margin-left: auto; font-size: 11px; color: #CBD5E1; }

.emp-actions {
  position: absolute; bottom: 0; left: 0; right: 0;
  display: flex; justify-content: center; gap: 8px;
  padding: 10px; background: rgba(255,255,255,0.95);
  backdrop-filter: blur(4px);
  border-radius: 0 0 12px 12px;
  opacity: 0; transition: opacity 0.2s;
}

.pagination-wrapper { display: flex; justify-content: center; margin-top: 24px; }

@media (max-width: 1400px) { .card-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 1024px) { .card-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 640px) { .card-grid { grid-template-columns: 1fr; } }
</style>
