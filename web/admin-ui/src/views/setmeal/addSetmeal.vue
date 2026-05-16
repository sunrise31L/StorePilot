<template>
  <div class="page-container">
    <div class="page-header">
      <h2>{{ actionType === 'add' ? '添加套餐' : '修改套餐' }}</h2>
      <p>设置套餐基本信息与菜品</p>
    </div>
    <el-card class="form-card">
      <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules" label-width="150px">
        <el-form-item label="套餐名称" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请填写套餐名称" maxlength="14" style="width:350px" />
        </el-form-item>
        <el-form-item label="套餐分类" prop="idType">
          <el-select v-model="ruleForm.idType" placeholder="请选择套餐分类" style="width:350px">
            <el-option v-for="item in setMealList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="套餐价格" prop="price">
          <el-input v-model="ruleForm.price" placeholder="请设置套餐价格" style="width:350px" />
        </el-form-item>
        <el-form-item label="套餐菜品" required>
          <div class="add-dish-area">
            <span v-if="dishTable.length === 0" class="add-btn" @click="dialogVisible = true">+ 添加菜品</span>
            <div v-else class="dish-content">
              <div class="add-btn" style="margin-bottom:16px" @click="dialogVisible = true">+ 添加菜品</div>
              <div class="dish-table-wrap">
                <el-table :data="dishTable" style="width:100%">
                  <el-table-column prop="name" label="名称" width="180" align="center" />
                  <el-table-column prop="price" label="原价" width="180" align="center">
                    <template #default="{ row }">￥{{ Number(row.price).toFixed(2) }}</template>
                  </el-table-column>
                  <el-table-column prop="copies" label="份数" align="center">
                    <template #default="{ row }">
                      <el-input-number v-model="row.copies" size="small" :min="1" :max="99" />
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120" align="center">
                    <template #default="{ $index }">
                      <el-button type="danger" link size="small" @click="delDishHandle($index)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="套餐图片" required prop="image">
          <ImgUpload :prop-image-url="imageUrl" @imageChange="imageChange" />
        </el-form-item>
        <el-form-item label="套餐描述">
          <el-input v-model="ruleForm.description" type="textarea" :rows="3" maxlength="200" placeholder="套餐描述，最长200字" style="width:600px" />
        </el-form-item>
        <el-form-item>
          <el-button @click="$router.back()">取消</el-button>
          <el-button type="primary" @click="submitForm(false)">保存</el-button>
          <el-button v-if="actionType === 'add'" type="primary" @click="submitForm(true)">保存并继续添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Add dish dialog -->
    <el-dialog v-model="dialogVisible" title="添加菜品" width="60%" :before-close="handleClose">
      <el-input v-model="searchKey" class="search-dish" placeholder="请输入菜品名称进行搜索" style="width:293px" size="small" clearable @keyup.enter="seachHandle">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <AddDish ref="adddishRef" :check-list="checkList" :seach-key="seachKey" @check-list="getCheckList" />
      <template #footer>
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="addTableList">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { querySetmealById, addSetmeal, editSetmeal } from '@/api/setMeal'
import { getCategoryList } from '@/api/dish'
import ImgUpload from '@/components/ImgUpload/index.vue'
import AddDish from './components/AddDish.vue'

const router = useRouter()
const route = useRoute()

const ruleFormRef = ref()
const actionType = ref('add')
const imageUrl = ref('')
const setMealList = ref<any[]>([])
const dialogVisible = ref(false)
const searchKey = ref('')
const seachKey = ref('')
const dishTable = ref<any[]>([])
const checkList = ref<any[]>([])

const initForm = () => ({
  name: '',
  idType: '',
  price: '',
  image: '',
  description: '',
  status: true,
})
const ruleForm = reactive<any>(initForm())

const rules = {
  name: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!v) return cb(new Error('请输入套餐名称'))
      if (!/^([A-Za-z0-9一-龥]){2,20}$/.test(v)) return cb(new Error('套餐名称输入不符，请输入2-20个字符'))
      cb()
    }, trigger: 'blur' },
  ],
  idType: [{ required: true, message: '请选择套餐分类', trigger: 'change' }],
  image: [{ required: true, message: '套餐图片不能为空' }],
  price: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!/^([1-9]\d{0,5}|0)(\.\d{1,2})?$/.test(v) || Number(v) <= 0) return cb(new Error('套餐价格格式有误，请输入大于零且最多保留两位小数的金额'))
      cb()
    }, trigger: 'blur' },
  ],
}

async function init() {
  const id = route.query.id as string
  if (id) {
    actionType.value = 'edit'
    const res = await querySetmealById(id)
    if (res.data.code === 1) {
      const d = res.data.data
      ruleForm.name = d.name
      ruleForm.idType = d.categoryId
      ruleForm.price = d.price
      ruleForm.image = d.image
      ruleForm.description = d.description
      ruleForm.status = d.status === '1'
      ruleForm.id = d.id
      imageUrl.value = d.image
      checkList.value = d.setmealDishes || []
      dishTable.value = [...(d.setmealDishes || [])].reverse()
    } else ElMessage.error(res.data.msg)
  } else {
    actionType.value = 'add'
  }
}

async function getDishTypeList() {
  const res = await getCategoryList({ type: 2, page: 1, pageSize: 1000 })
  if (res.data.code === 1) setMealList.value = res.data.data || []
}

function delDishHandle(index: number) { dishTable.value.splice(index, 1); checkList.value = dishTable.value }
function getCheckList(value: any[]) { checkList.value = [...value].reverse() }
function seachHandle() { seachKey.value = searchKey.value }
function imageChange(val: string) { ruleForm.image = val }

function addTableList() {
  dishTable.value = JSON.parse(JSON.stringify(checkList.value))
  dishTable.value.forEach((n: any) => { n.copies = 1 })
  dialogVisible.value = false
}

function handleClose() {
  dialogVisible.value = false
  checkList.value = JSON.parse(JSON.stringify(dishTable.value))
}

async function submitForm(continueAdd: boolean) {
  if (!ruleFormRef.value) return
  await ruleFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (dishTable.value.length === 0) return ElMessage.error('套餐下菜品不能为空')
    if (!ruleForm.image) return ElMessage.error('套餐图片不能为空')
    const params: any = {
      name: ruleForm.name,
      categoryId: ruleForm.idType,
      price: ruleForm.price,
      image: ruleForm.image,
      description: ruleForm.description,
      setmealDishes: dishTable.value.map((obj: any) => ({ copies: obj.copies, dishId: obj.dishId || obj.id, name: obj.name, price: obj.price })),
      status: actionType.value === 'add' ? 0 : (ruleForm.status ? 1 : 0),
    }
    if (actionType.value === 'edit') params.id = ruleForm.id
    try {
      const fn = actionType.value === 'add' ? addSetmeal : editSetmeal
      const res = await fn(params)
      if (res.data.code === 1) {
        ElMessage.success(actionType.value === 'add' ? '套餐添加成功！' : '套餐修改成功！')
        if (!continueAdd) {
          router.push({ path: '/setmeal' })
        } else {
          ruleFormRef.value.resetFields()
          dishTable.value = []
          imageUrl.value = ''
          Object.assign(ruleForm, initForm())
        }
      } else ElMessage.error(res.data.msg)
    } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
  })
}

onMounted(() => { getDishTypeList(); init() })
</script>

<style lang="scss" scoped>
.form-card { max-width: 900px; }
.add-dish-area {
  width: 100%;
  .add-btn {
    background: #635BFF;
    color: #fff;
    display: inline-block;
    padding: 0 20px;
    border-radius: 6px;
    line-height: 40px;
    cursor: pointer;
    font-weight: 500;
  }
  .dish-content {
    background: #F8FAFC;
    padding: 20px;
    border: 1px solid #E2E8F0;
    border-radius: 8px;
    width: 600px;
  }
  .dish-table-wrap {
    border: 1px solid #E2E8F0;
    border-radius: 6px;
    overflow: hidden;
  }
}
.search-dish {
  position: absolute;
  top: 12px;
  right: 20px;
  z-index: 2;
}
</style>
