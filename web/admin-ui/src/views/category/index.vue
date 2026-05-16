<template>
  <div class="page-container">
    <div class="page-header">
      <h2>分类管理</h2>
      <p>管理菜品和套餐分类</p>
    </div>
    <div class="table-bar">
      <label>分类名称：</label>
      <el-input v-model="name" placeholder="请填写分类名称" style="width:180px" clearable @clear="init" @keyup.enter="init(true)" />
      <label style="margin-left:16px">分类类型：</label>
      <el-select v-model="categoryType" placeholder="请选择" style="width:160px" clearable @clear="init">
        <el-option v-for="item in options" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="default" class="search-btn" @click="init(true)">查询</el-button>
      <div style="flex:1" />
      <el-button type="primary" @click="addClass('class')">+ 新增菜品分类</el-button>
      <el-button type="primary" @click="addClass('meal')">+ 新增套餐分类</el-button>
    </div>
    <el-card>
      <el-table :data="tableData" stripe>
        <el-table-column prop="name" label="分类名称" />
        <el-table-column label="分类类型">
          <template #default="{ row }">{{ row.type=='1'?'菜品分类':'套餐分类' }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="String(row.status)==='0'?'info':'success'" effect="light" size="small">
              {{ String(row.status)==='0'?'禁用':'启用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="操作时间" />
        <el-table-column label="操作" width="220" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="editHandle(row)">修改</el-button>
            <el-button type="danger" link size="small" @click="deleteHandle(row.id)">删除</el-button>
            <el-button link size="small" @click="statusHandle(row)">{{ row.status=='1'?'禁用':'启用' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="counts > 10" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page" v-model:page-size="pageSize"
          :page-sizes="[10,20,30,40]" :total="counts"
          layout="total,sizes,prev,pager,next,jumper"
          @size-change="init" @current-change="init"
        />
      </div>
    </el-card>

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

const options = [{ value: 1, label: '菜品分类' }, { value: 2, label: '套餐分类' }]
const name = ref('')
const categoryType = ref<number>()
const page = ref(1)
const pageSize = ref(10)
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

async function init() {
  try {
    const res = await getCategoryPage({ page: page.value, pageSize: pageSize.value, name: name.value || undefined, type: categoryType.value || undefined })
    if (String(res.data.code) === '1') {
      tableData.value = res.data.data?.records || []
      counts.value = Number(res.data.data?.total || 0)
    }
  } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
}

function addClass(st: string) {
  dialogTitle.value = st === 'class' ? '新增菜品分类' : '新增套餐分类'
  type.value = st === 'class' ? '1' : '2'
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
      const params = action.value === 'add' ? { name: formData.name, type: type.value, sort: formData.sort } : { id: formData.id, name: formData.name, sort: formData.sort }
      const res = await fn(params)
      if (res.data.code === 1) { ElMessage.success(action.value==='add'?'添加成功':'修改成功'); dialogVisible.value = false; init() }
      else ElMessage.error(res.data.msg)
    } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
  })
}

function resetForm() { formRef.value?.resetFields() }

onMounted(() => init())
</script>

<style lang="scss" scoped>
.search-btn { background:#1E293B; color:white; &:hover { opacity:0.85; color:white; } }
.pagination-wrapper { display:flex; justify-content:center; margin-top:24px; }
</style>
