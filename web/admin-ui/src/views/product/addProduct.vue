<template>
  <div class="page-container">
    <div class="page-header">
      <h2>{{ actionType === 'add' ? '添加商品' : '修改商品' }}</h2>
      <p>设置商品基本信息与规格</p>
    </div>
    <el-card class="form-card">
      <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules" label-width="150px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请填写商品名称" maxlength="20" style="width:350px" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="ruleForm.categoryId" placeholder="请选择商品分类" style="width:350px">
            <el-option v-for="item in productCategoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input v-model="ruleForm.price" placeholder="请设置商品价格" style="width:350px" />
        </el-form-item>
        <el-form-item label="规格配置">
          <div class="flavor-box">
            <span v-if="productSpecs.length === 0" class="add-btn" @click="addFlavor">+ 添加规格</span>
            <div v-if="productSpecs.length > 0" class="flavor">
              <div class="title">
                <span>规格名（3个字内）</span>
              </div>
              <div class="cont">
                <div v-for="(item, index) in productSpecs" :key="index" class="items">
                  <div class="it-tit">
                    <SelectInput :product-specs-data="leftProductSpecs" :index="index" :value="item.name" @select="selectHandle" />
                  </div>
                  <div class="lab-items">
                    <span v-for="(it, ind) in item.value" :key="ind">{{ it }}<i @click="delFlavorLabel(index, ind)">X</i></span>
                  </div>
                  <span class="del-flavor" @click="delFlavor(item.name)">删除</span>
                </div>
              </div>
              <div v-if="leftProductSpecs.length && productSpecs.length < productSpecsData.length" class="add-btn" @click="addFlavor">添加规格</div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="商品图片" prop="image">
          <ImgUpload :prop-image-url="imageUrl" @imageChange="imageChange" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="ruleForm.description" type="textarea" :rows="3" maxlength="200" placeholder="商品描述，最长200字" style="width:600px" />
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
import { queryProductById, addProduct, editProduct, getCategoryList } from '@/api/product'
import ImgUpload from '@/components/ImgUpload/index.vue'
import SelectInput from './components/SelectInput.vue'

const router = useRouter()
const route = useRoute()

const ruleFormRef = ref()
const actionType = ref('add')
const imageUrl = ref('')
const productCategoryList = ref<any[]>([])
const productSpecsData = ref<any[]>([
  { name: '甜味', value: ['无糖', '少糖', '半糖', '多糖', '全糖'] },
  { name: '温度', value: ['热饮', '常温', '去冰', '少冰', '多冰'] },
  { name: '忌口', value: ['不要葱', '不要蒜', '不要香菜', '不要辣'] },
  { name: '辣度', value: ['不辣', '微辣', '中辣', '重辣'] },
])
const productSpecs = ref<any[]>([])
const leftProductSpecs = ref<any[]>([])

const initForm = () => ({
  name: '',
  price: '',
  image: '',
  description: '',
  categoryId: '',
  status: true,
})
const ruleForm = reactive<any>(initForm())

function getLeftProductSpecs() {
  leftProductSpecs.value = productSpecsData.value.filter(item =>
    productSpecs.value.findIndex((f: any) => f.name === item.name) === -1
  )
}

watch(productSpecs, () => getLeftProductSpecs(), { deep: true })

const rules = {
  name: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!v) return cb(new Error('请输入商品名称'))
      if (!/^([A-Za-z0-9一-龥]){2,20}$/.test(v)) return cb(new Error('商品名称输入不符，请输入2-20个字符'))
      cb()
    }, trigger: 'blur' },
  ],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  image: [{ required: true, message: '商品图片不能为空' }],
  price: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!/^([1-9]\d{0,5}|0)(\.\d{1,2})?$/.test(v) || Number(v) <= 0) return cb(new Error('商品价格格式有误，请输入大于零且最多保留两位小数的金额'))
      cb()
    }, trigger: 'blur' },
  ],
}

async function init() {
  const id = route.query.id as string
  if (id) {
    actionType.value = 'edit'
    const res = await queryProductById(id)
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
      productSpecs.value = (d.flavors || []).map((obj: any) => ({ ...obj, value: JSON.parse(obj.value) }))
      getLeftProductSpecs()
    } else ElMessage.error(res.data.msg)
  }
}

async function getProductCategoryList() {
  const res = await getCategoryList({ type: 1 })
  if (res.data.code === 1) productCategoryList.value = res.data.data || []
}

function addFlavor() { productSpecs.value.push({ name: '', value: [] }) }

function delFlavor(name: string) {
  const idx = productSpecs.value.findIndex((item: any) => item.name === name)
  if (idx > -1) productSpecs.value.splice(idx, 1)
}

function delFlavorLabel(index: number, ind: number) {
  productSpecs.value[index].value.splice(ind, 1)
}

function selectHandle(val: string, key: number) {
  const arr = [...productSpecs.value]
  const idx = productSpecsData.value.findIndex(item => item.name === val)
  arr[key] = JSON.parse(JSON.stringify(productSpecsData.value[idx]))
  productSpecs.value = arr
}

function imageChange(val: string) { ruleForm.image = val }

async function submitForm(continueAdd: boolean) {
  if (!ruleFormRef.value) return
  await ruleFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (!ruleForm.image) return ElMessage.error('商品图片不能为空')
    const params: any = {
      ...ruleForm,
      status: actionType.value === 'add' ? 0 : (ruleForm.status ? 1 : 0),
      flavors: productSpecs.value.map((obj: any) => ({ ...obj, value: JSON.stringify(obj.value) })),
    }
    delete params.productSpecs
    const fn = actionType.value === 'add' ? addProduct : editProduct
    if (actionType.value === 'add') delete params.id
    try {
      const res = await fn(params)
      if (res.data.code === 1) {
        ElMessage.success(actionType.value === 'add' ? '商品添加成功！' : '商品修改成功！')
        if (!continueAdd) {
          router.push({ path: '/product' })
        } else {
          productSpecs.value = []
          imageUrl.value = ''
          ruleFormRef.value.resetFields()
          Object.assign(ruleForm, initForm())
        }
      } else ElMessage.error(res.data.msg)
    } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
  })
}

onMounted(() => { getProductCategoryList(); init() })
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
