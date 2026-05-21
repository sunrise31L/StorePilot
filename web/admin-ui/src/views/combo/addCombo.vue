<template>
  <div class="page-container">
    <div class="page-header">
      <h2>{{ actionType === 'add' ? '添加组合' : '修改组合' }}</h2>
      <p>设置组合基本信息与商品</p>
    </div>
    <el-card class="form-card">
      <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules" label-width="150px">
        <el-form-item label="组合名称" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请填写组合名称" maxlength="14" style="width:350px" />
        </el-form-item>
        <el-form-item label="组合分类" prop="idType">
          <el-select v-model="ruleForm.idType" placeholder="请选择组合分类" style="width:350px">
            <el-option v-for="item in comboList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="组合价格" prop="price">
          <el-input v-model="ruleForm.price" placeholder="请设置组合价格" style="width:350px" />
        </el-form-item>
        <el-form-item label="组合商品" required>
          <div class="add-product-area">
            <span v-if="productTable.length === 0" class="add-btn" @click="dialogVisible = true">+ 添加商品</span>
            <div v-else class="product-content">
              <div class="add-btn" style="margin-bottom:16px" @click="dialogVisible = true">+ 添加商品</div>
              <div class="product-table-wrap">
                <el-table :data="productTable" style="width:100%">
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
                      <el-button type="danger" link size="small" @click="delProductHandle($index)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="组合图片" required prop="image">
          <ImgUpload :prop-image-url="imageUrl" @imageChange="imageChange" />
        </el-form-item>
        <el-form-item label="组合描述">
          <el-input v-model="ruleForm.description" type="textarea" :rows="3" maxlength="200" placeholder="组合描述，最长200字" style="width:600px" />
        </el-form-item>
        <el-form-item>
          <el-button @click="$router.back()">取消</el-button>
          <el-button type="primary" @click="submitForm(false)">保存</el-button>
          <el-button v-if="actionType === 'add'" type="primary" @click="submitForm(true)">保存并继续添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Add product dialog -->
    <el-dialog v-model="dialogVisible" title="添加商品" width="60%" :before-close="handleClose">
      <el-input v-model="searchKey" class="search-product" placeholder="请输入商品名称进行搜索" style="width:293px" size="small" clearable @keyup.enter="seachHandle">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <AddProduct ref="addProductRef" :check-list="checkList" :seach-key="seachKey" @check-list="getCheckList" />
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
import { queryComboById, addCombo, editCombo } from '@/api/combo'
import { getCategoryList } from '@/api/product'
import ImgUpload from '@/components/ImgUpload/index.vue'
import AddProduct from './components/AddProduct.vue'

const router = useRouter()
const route = useRoute()

const ruleFormRef = ref()
const actionType = ref('add')
const imageUrl = ref('')
const comboList = ref<any[]>([])
const dialogVisible = ref(false)
const searchKey = ref('')
const seachKey = ref('')
const productTable = ref<any[]>([])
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
      if (!v) return cb(new Error('请输入组合名称'))
      if (!/^([A-Za-z0-9一-龥]){2,20}$/.test(v)) return cb(new Error('组合名称输入不符，请输入2-20个字符'))
      cb()
    }, trigger: 'blur' },
  ],
  idType: [{ required: true, message: '请选择组合分类', trigger: 'change' }],
  image: [{ required: true, message: '组合图片不能为空' }],
  price: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!/^([1-9]\d{0,5}|0)(\.\d{1,2})?$/.test(v) || Number(v) <= 0) return cb(new Error('组合价格格式有误，请输入大于零且最多保留两位小数的金额'))
      cb()
    }, trigger: 'blur' },
  ],
}

async function init() {
  const id = route.query.id as string
  if (id) {
    actionType.value = 'edit'
    const res = await queryComboById(id)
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
      checkList.value = d.comboProducts || []
      productTable.value = [...(d.comboProducts || [])].reverse()
    } else ElMessage.error(res.data.msg)
  } else {
    actionType.value = 'add'
  }
}

async function getProductTypeList() {
  const res = await getCategoryList({ type: 2, page: 1, pageSize: 1000 })
  if (res.data.code === 1) comboList.value = res.data.data || []
}

function delProductHandle(index: number) { productTable.value.splice(index, 1); checkList.value = productTable.value }
function getCheckList(value: any[]) { checkList.value = [...value].reverse() }
function seachHandle() { seachKey.value = searchKey.value }
function imageChange(val: string) { ruleForm.image = val }

function addTableList() {
  productTable.value = JSON.parse(JSON.stringify(checkList.value))
  productTable.value.forEach((n: any) => { n.copies = 1 })
  dialogVisible.value = false
}

function handleClose() {
  dialogVisible.value = false
  checkList.value = JSON.parse(JSON.stringify(productTable.value))
}

async function submitForm(continueAdd: boolean) {
  if (!ruleFormRef.value) return
  await ruleFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (productTable.value.length === 0) return ElMessage.error('组合下商品不能为空')
    if (!ruleForm.image) return ElMessage.error('组合图片不能为空')
    const params: any = {
      name: ruleForm.name,
      categoryId: ruleForm.idType,
      price: ruleForm.price,
      image: ruleForm.image,
      description: ruleForm.description,
      comboProducts: productTable.value.map((obj: any) => ({ copies: obj.copies, productId: obj.productId || obj.id, name: obj.name, price: obj.price })),
      status: actionType.value === 'add' ? 0 : (ruleForm.status ? 1 : 0),
    }
    if (actionType.value === 'edit') params.id = ruleForm.id
    try {
      const fn = actionType.value === 'add' ? addCombo : editCombo
      const res = await fn(params)
      if (res.data.code === 1) {
        ElMessage.success(actionType.value === 'add' ? '组合添加成功！' : '组合修改成功！')
        if (!continueAdd) {
          router.push({ path: '/combo' })
        } else {
          ruleFormRef.value.resetFields()
          productTable.value = []
          imageUrl.value = ''
          Object.assign(ruleForm, initForm())
        }
      } else ElMessage.error(res.data.msg)
    } catch (err: any) { ElMessage.error('请求出错了：' + err.message) }
  })
}

onMounted(() => { getProductTypeList(); init() })
</script>

<style lang="scss" scoped>
.form-card { max-width: 900px; }
.add-product-area {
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
  .product-content {
    background: #F8FAFC;
    padding: 20px;
    border: 1px solid #E2E8F0;
    border-radius: 8px;
    width: 600px;
  }
  .product-table-wrap {
    border: 1px solid #E2E8F0;
    border-radius: 6px;
    overflow: hidden;
  }
}
.search-product {
  position: absolute;
  top: 12px;
  right: 20px;
  z-index: 2;
}
</style>
