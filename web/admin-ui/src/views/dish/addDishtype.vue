<template>
  <div class="page-container">
    <div class="page-header">
      <h2>{{ actionType === 'add' ? '添加菜品' : '修改菜品' }}</h2>
      <p>设置菜品基本信息与口味</p>
    </div>
    <el-card class="form-card">
      <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules" label-width="150px">
        <el-form-item label="菜品名称" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请填写菜品名称" maxlength="20" style="width:350px" />
        </el-form-item>
        <el-form-item label="菜品分类" prop="categoryId">
          <el-select v-model="ruleForm.categoryId" placeholder="请选择菜品分类" style="width:350px">
            <el-option v-for="item in dishList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜品价格" prop="price">
          <el-input v-model="ruleForm.price" placeholder="请设置菜品价格" style="width:350px" />
        </el-form-item>
        <el-form-item label="口味做法配置">
          <div class="flavor-box">
            <span v-if="dishFlavors.length === 0" class="add-btn" @click="addFlavor">+ 添加口味</span>
            <div v-if="dishFlavors.length > 0" class="flavor">
              <div class="title">
                <span>口味名（3个字内）</span>
              </div>
              <div class="cont">
                <div v-for="(item, index) in dishFlavors" :key="index" class="items">
                  <div class="it-tit">
                    <SelectInput :dish-flavors-data="leftDishFlavors" :index="index" :value="item.name" @select="selectHandle" />
                  </div>
                  <div class="lab-items">
                    <span v-for="(it, ind) in item.value" :key="ind">{{ it }}<i @click="delFlavorLabel(index, ind)">X</i></span>
                  </div>
                  <span class="del-flavor" @click="delFlavor(item.name)">删除</span>
                </div>
              </div>
              <div v-if="leftDishFlavors.length && dishFlavors.length < dishFlavorsData.length" class="add-btn" @click="addFlavor">添加口味</div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="菜品图片" prop="image">
          <ImgUpload :prop-image-url="imageUrl" @imageChange="imageChange" />
        </el-form-item>
        <el-form-item label="菜品描述">
          <el-input v-model="ruleForm.description" type="textarea" :rows="3" maxlength="200" placeholder="菜品描述，最长200字" style="width:600px" />
        </el-form-item>
        <el-form-item>
          <el-button @click="$router.back()">取消</el-button>
          <el-button type="primary" @click="submitForm(false)">保存</el-button>
          <el-button v-if="actionType === 'add'" type="primary" @click="submitForm(true)">保存并继续添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { queryDishById, addDish, editDish, getCategoryList } from '@/api/dish'
import ImgUpload from '@/components/ImgUpload/index.vue'
import SelectInput from './components/SelectInput.vue'

const router = useRouter()
const route = useRoute()

const ruleFormRef = ref()
const actionType = ref('add')
const imageUrl = ref('')
const dishList = ref<any[]>([])
const dishFlavorsData = ref<any[]>([
  { name: '甜味', value: ['无糖', '少糖', '半糖', '多糖', '全糖'] },
  { name: '温度', value: ['热饮', '常温', '去冰', '少冰', '多冰'] },
  { name: '忌口', value: ['不要葱', '不要蒜', '不要香菜', '不要辣'] },
  { name: '辣度', value: ['不辣', '微辣', '中辣', '重辣'] },
])
const dishFlavors = ref<any[]>([])
const leftDishFlavors = ref<any[]>([])

const initForm = () => ({
  name: '',
  price: '',
  image: '',
  description: '',
  categoryId: '',
  status: true,
})
const ruleForm = reactive<any>(initForm())

function getLeftDishFlavors() {
  leftDishFlavors.value = dishFlavorsData.value.filter(item =>
    dishFlavors.value.findIndex((f: any) => f.name === item.name) === -1
  )
}

watch(dishFlavors, () => getLeftDishFlavors(), { deep: true })

const rules = {
  name: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!v) return cb(new Error('请输入菜品名称'))
      if (!/^([A-Za-z0-9一-龥]){2,20}$/.test(v)) return cb(new Error('菜品名称输入不符，请输入2-20个字符'))
      cb()
    }, trigger: 'blur' },
  ],
  categoryId: [{ required: true, message: '请选择菜品分类', trigger: 'change' }],
  image: [{ required: true, message: '菜品图片不能为空' }],
  price: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!/^([1-9]\d{0,5}|0)(\.\d{1,2})?$/.test(v) || Number(v) <= 0) return cb(new Error('菜品价格格式有误，请输入大于零且最多保留两位小数的金额'))
      cb()
    }, trigger: 'blur' },
  ],
}

async function init() {
  const id = route.query.id as string
  if (id) {
    actionType.value = 'edit'
    const res = await queryDishById(id)
    if (res.data.code === 1) {
      const d = res.data.data
      ruleForm.name = d.name
      ruleForm.categoryId = d.categoryId
      ruleForm.price = String(d.price)
      ruleForm.image = d.image
      ruleForm.description = d.description
      ruleForm.status = d.status === '1'
      ruleForm.id = d.id
      imageUrl.value = d.image
      dishFlavors.value = (d.flavors || []).map((obj: any) => ({ ...obj, value: JSON.parse(obj.value) }))
      getLeftDishFlavors()
    } else ElMessage.error(res.data.msg)
  }
}

async function getDishCategoryList() {
  const res = await getCategoryList({ type: 1 })
  if (res.data.code === 1) dishList.value = res.data.data || []
}

function addFlavor() { dishFlavors.value.push({ name: '', value: [] }) }

function delFlavor(name: string) {
  const idx = dishFlavors.value.findIndex((item: any) => item.name === name)
  if (idx > -1) dishFlavors.value.splice(idx, 1)
}

function delFlavorLabel(index: number, ind: number) {
  dishFlavors.value[index].value.splice(ind, 1)
}

function selectHandle(val: string, key: number) {
  const arr = [...dishFlavors.value]
  const idx = dishFlavorsData.value.findIndex(item => item.name === val)
  arr[key] = JSON.parse(JSON.stringify(dishFlavorsData.value[idx]))
  dishFlavors.value = arr
}

function imageChange(val: string) { ruleForm.image = val }

async function submitForm(continueAdd: boolean) {
  if (!ruleFormRef.value) return
  await ruleFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (!ruleForm.image) return ElMessage.error('菜品图片不能为空')
    const params: any = {
      ...ruleForm,
      status: actionType.value === 'add' ? 0 : (ruleForm.status ? 1 : 0),
      flavors: dishFlavors.value.map((obj: any) => ({ ...obj, value: JSON.stringify(obj.value) })),
    }
    delete params.dishFlavors
    const fn = actionType.value === 'add' ? addDish : editDish
    if (actionType.value === 'add') delete params.id
    try {
      const res = await fn(params)
      if (res.data.code === 1) {
        ElMessage.success(actionType.value === 'add' ? '菜品添加成功！' : '菜品修改成功！')
        if (!continueAdd) {
          router.push({ path: '/dish' })
        } else {
          dishFlavors.value = []
          imageUrl.value = ''
          ruleFormRef.value.resetFields()
          Object.assign(ruleForm, initForm())
        }
      } else ElMessage.error(res.data.msg)
    } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
  })
}

onMounted(() => { getDishCategoryList(); init() })
</script>

<style lang="scss" scoped>
.form-card { max-width: 900px; }
.flavor-box {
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
  .flavor {
    border: 1px solid #E2E8F0;
    border-radius: 8px;
    padding: 15px;
    background: #F8FAFC;
    width: 100%;
    max-width: 640px;
    .title { color: #64748B; margin-bottom: 10px; }
    .cont .items {
      display: flex;
      margin: 10px 0;
      .it-tit { width: 150px; margin-right: 15px; }
      .lab-items {
        flex: 1;
        display: flex;
        flex-wrap: wrap;
        border-radius: 6px;
        min-height: 39px;
        border: 1px solid #E2E8F0;
        background: #fff;
        padding: 0 5px;
        span {
          display: inline-block;
          color: #635BFF;
          margin: 5px;
          line-height: 26px;
          padding: 0 10px;
          background: #EEF2FF;
          border: 1px solid #C7D2FE;
          border-radius: 4px;
          font-size: 12px;
          i { cursor: pointer; font-style: normal; }
        }
      }
      .del-flavor {
        display: inline-block;
        padding: 0 10px;
        color: #EF4444;
        cursor: pointer;
        line-height: 39px;
      }
    }
  }
}
</style>
