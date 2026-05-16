<template>
  <div class="page-container">
    <div class="page-header">
      <h2>{{ actionType === 'add' ? '添加员工' : '修改员工信息' }}</h2>
      <p>管理系统员工账号</p>
    </div>
    <el-card class="form-card">
      <el-form ref="ruleFormRef" :model="ruleForm" :rules="rules" label-width="120px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="ruleForm.username" placeholder="请输入账号" maxlength="20" style="width:293px" />
        </el-form-item>
        <el-form-item label="员工姓名" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请输入员工姓名" maxlength="12" style="width:293px" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="ruleForm.phone" placeholder="请输入手机号" maxlength="11" style="width:293px" />
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <el-radio-group v-model="ruleForm.sex">
            <el-radio label="男" />
            <el-radio label="女" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="身份证号" prop="idNumber">
          <el-input v-model="ruleForm.idNumber" placeholder="请输入身份证号" maxlength="18" style="width:293px" />
        </el-form-item>
        <el-form-item>
          <el-button @click="$router.push('/employee')">取消</el-button>
          <el-button type="primary" @click="submitForm(false)">保存</el-button>
          <el-button v-if="actionType === 'add'" type="primary" @click="submitForm(true)">保存并继续添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { queryEmployeeById, addEmployee, editEmployee } from '@/api/employee'

const router = useRouter()
const route = useRoute()

const ruleFormRef = ref()
const actionType = ref('add')

const initForm = () => ({
  username: '',
  name: '',
  phone: '',
  sex: '男',
  idNumber: '',
})
const ruleForm = reactive(initForm())

const isCellPhone = (val: string) => /^1(3|4|5|6|7|8)\d{9}$/.test(val)

const rules = {
  name: [
    { required: true, validator: (_r: any, v: string, cb: any) => { if (!v) return cb(new Error('请输入员工姓名')); cb() }, trigger: 'blur' },
  ],
  username: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!v) return cb(new Error('请输入账号'))
      if (!/^([a-z]|[0-9]){3,20}$/.test(v)) return cb(new Error('账号输入不符，请输入3-20个字符'))
      cb()
    }, trigger: 'blur' },
  ],
  phone: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!v) return cb(new Error('请输入手机号'))
      if (!isCellPhone(v)) return cb(new Error('请输入正确的手机号!'))
      cb()
    }, trigger: 'blur' },
  ],
  idNumber: [
    { required: true, validator: (_r: any, v: string, cb: any) => {
      if (!v) return cb(new Error('请输入身份证号码'))
      if (!/(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/.test(v)) return cb(new Error('身份证号码不正确'))
      cb()
    }, trigger: 'blur' },
  ],
}

async function init() {
  const id = route.query.id as string
  if (id) {
    actionType.value = 'edit'
    const res = await queryEmployeeById(id)
    if (res.data.code === 1) {
      const d = res.data.data
      ruleForm.username = d.username
      ruleForm.name = d.name
      ruleForm.phone = d.phone
      ruleForm.sex = d.sex === '0' ? '女' : '男'
      ruleForm.idNumber = d.idNumber
    } else ElMessage.error(res.data.msg)
  }
}

async function submitForm(continueAdd: boolean) {
  if (!ruleFormRef.value) return
  await ruleFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    const params = { ...ruleForm, sex: ruleForm.sex === '女' ? '0' : '1' }
    const fn = actionType.value === 'add' ? addEmployee : editEmployee
    try {
      const res = await fn(params)
      if (res.data.code === 1) {
        ElMessage.success(actionType.value === 'add' ? '员工添加成功！' : '员工信息修改成功！')
        if (!continueAdd) {
          router.push({ path: '/employee' })
        } else {
          ruleFormRef.value.resetFields()
          Object.assign(ruleForm, initForm())
        }
      } else ElMessage.error(res.data.msg)
    } catch { /* ignore */ }
  })
}

onMounted(() => init())
</script>

<style lang="scss" scoped>
.form-card { max-width: 700px; }
</style>
