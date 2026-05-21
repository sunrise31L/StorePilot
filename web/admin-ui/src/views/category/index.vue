<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-title">
        <h2>分类</h2>
        <span class="header-count">共 {{ counts }} 个</span>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="openAdd('1')">添加商品分类</el-button>
        <el-button type="primary" @click="openAdd('2')">添加组合分类</el-button>
      </div>
    </div>

    <div class="filter-bar">
      <el-input v-model="name" placeholder="搜索分类名称" style="width:200px" clearable @clear="init" @keyup.enter="init(true)">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="categoryType" placeholder="全部分类" style="width:150px" clearable @clear="init">
        <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="default" class="search-btn" @click="init(true)">查询</el-button>
    </div>

    <div class="card-grid" v-if="tableData.length">
      <div class="cat-card" v-for="row in tableData" :key="row.id" :class="{ disabled: String(row.status) === '0' }">
        <div class="cat-icon" :class="row.type === '1' ? 'icon-product' : 'icon-combo'">
          {{ row.type === '1' ? '🍽️' : '🍱' }}
        </div>
        <div class="cat-info">
          <div class="cat-name">{{ row.name }}</div>
          <div class="cat-meta">
            <el-tag size="small" :type="row.type==='1'?'warning':'primary'" effect="light">
              {{ row.type==='1'?'商品分类':'组合分类' }}
            </el-tag>
            <span class="cat-sort">排序 {{ row.sort }}</span>
          </div>
          <div class="cat-bottom">
            <span :class="['cat-status', String(row.status)==='1'?'on':'off']">
              {{ String(row.status)==='1'?'已启用':'已禁用' }}
            </span>
            <span class="cat-time">{{ row.updateTime }}</span>
          </div>
        </div>
        <div class="cat-actions">
          <el-button size="small" @click.stop="editHandle(row)"><el-icon><Edit /></el-icon> 编辑</el-button>
          <el-button size="small" @click.stop="statusHandle(row)">
            {{ String(row.status)==='1'?'禁用':'启用' }}
          </el-button>
          <el-button size="small" @click.stop="deleteHandle(row.id)" style="color:#EF4444"><el-icon><Delete /></el-icon></el-button>
        </div>
      </div>
    </div>
    <el-card v-else style="text-align:center;padding:40px;color:#94A3B8">暂无分类数据</el-card>

    <div v-if="counts > pageSize" class="pagination-wrapper">
      <el-pagination
        v-model:current-page="page" v-model:page-size="pageSize"
        :page-sizes="[12,24,36]" :total="counts"
        layout="total,sizes,prev,pager,next,jumper"
        @size-change="init" @current-change="init"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="440px" @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入分类名称" maxlength="20" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input v-model="formData.sort" placeholder="请输入排序" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategoryPage, deleCategory, editCategory, addCategory, enableOrDisableCategory } from '@/api/category'

const options = [{ value: 1, label: '商品分类' }, { value: 2, label: '组合分类' }]
const name = ref('')
const categoryType = ref<number>()
const page = ref(1)
const pageSize = ref(12)
const counts = ref(0)
const tableData = ref<any[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const action = ref('')
const type = ref('1')
const formRef = ref()
const formData = reactive({ id: '', name: '', sort: '' })
const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'blur' }],
}

async function init(isSearch?: boolean) {
  if (isSearch) page.value = 1
  try {
    const res = await getCategoryPage({
      page: page.value, pageSize: pageSize.value,
      name: name.value || undefined,
      type: categoryType.value || undefined,
    })
    if (String(res.data.code) === '1') {
      tableData.value = res.data.data?.records || []
      counts.value = Number(res.data.data?.total || 0)
    }
  } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
}

function openAdd(st: string) {
  dialogTitle.value = st === '1' ? '新增商品分类' : '新增组合分类'
  type.value = st
  action.value = 'add'
  formData.name = ''
  formData.sort = ''
  formData.id = ''
  dialogVisible.value = true
}

function editHandle(row: any) {
  dialogTitle.value = '修改分类'
  action.value = 'edit'
  formData.name = row.name
  formData.sort = row.sort
  formData.id = row.id
  dialogVisible.value = true
}

async function deleteHandle(id: string) {
  try {
    await ElMessageBox.confirm('确认删除该分类？', '确定删除', { type: 'warning' })
    const res = await deleCategory(id)
    if (res.data.code === 1) { ElMessage.success('删除成功'); init() }
    else ElMessage.error(res.data.msg)
  } catch { /* cancel */ }
}

async function statusHandle(row: any) {
  try {
    await ElMessageBox.confirm('确认调整分类状态？', '提示', { type: 'warning' })
    await enableOrDisableCategory({ id: row.id, status: row.status == 1 ? 0 : 1 })
    ElMessage.success('状态已更改')
    init()
  } catch { /* cancel */ }
}

async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    try {
      const fn = action.value === 'add' ? addCategory : editCategory
      const params = action.value === 'add'
        ? { name: formData.name, type: type.value, sort: formData.sort }
        : { id: formData.id, name: formData.name, sort: formData.sort }
      const res = await fn(params)
      if (res.data.code === 1) {
        ElMessage.success(action.value === 'add' ? '添加成功' : '修改成功')
        dialogVisible.value = false
        init()
      } else ElMessage.error(res.data.msg)
    } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
  })
}

function resetForm() { formRef.value?.resetFields() }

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

.cat-card {
  position: relative;
  background: white;
  border-radius: 12px;
  border: 1px solid #F1F5F9;
  padding: 20px;
  transition: all 0.2s ease;
  &:hover {
    box-shadow: 0 4px 16px rgba(0,0,0,0.08);
    transform: translateY(-2px);
    .cat-actions { opacity: 1; }
  }
  &.disabled { opacity: 0.65; }
}

.cat-icon {
  width: 48px; height: 48px;
  border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  font-size: 24px;
  margin-bottom: 14px;
  &.icon-product { background: #FEF3C7; }
  &.icon-combo { background: #EDE9FE; }
}

.cat-name { font-size: 15px; font-weight: 600; color: #1E293B; margin-bottom: 8px; }
.cat-meta { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.cat-sort { font-size: 12px; color: #94A3B8; }
.cat-bottom { display: flex; justify-content: space-between; align-items: center; }
.cat-status {
  font-size: 12px; font-weight: 500;
  &.on { color: #059669; }
  &.off { color: #94A3B8; }
}
.cat-time { font-size: 11px; color: #CBD5E1; }

.cat-actions {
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
