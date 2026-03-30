<template>
  <div class="idc-edit-container">
    <el-card shadow="never">
      <template #header>
        <span>{{ isEdit ? '编辑IDC' : '添加IDC' }}</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 800px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入IDC名称" />
        </el-form-item>
        <el-form-item label="省份" prop="province">
          <el-select v-model="form.province" placeholder="请选择省份" @change="handleProvinceChange">
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广东" value="广东" />
            <el-option label="浙江" value="浙江" />
          </el-select>
        </el-form-item>
        <el-form-item label="城市" prop="city">
          <el-input v-model="form.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" type="textarea" :rows="2" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        <el-form-item label="网站" prop="website">
          <el-input v-model="form.website" placeholder="请输入网站地址" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getIdcInfo, addIdc, updateIdc } from '@/api/idc'

const route = useRoute()
const router = useRouter()

const formRef = ref()
const isEdit = computed(() => !!route.params.id)

const form = reactive({
  id: null,
  name: '',
  province: '',
  city: '',
  address: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  website: '',
  description: '',
  status: 0
})

const rules = {
  name: [{ required: true, message: '请输入IDC名称', trigger: 'blur' }],
  province: [{ required: true, message: '请选择省份', trigger: 'change' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const getDetail = async () => {
  if (route.params.id) {
    const res = await getIdcInfo(route.params.id)
    Object.assign(form, res.data)
  }
}

const handleProvinceChange = () => {
  form.city = ''
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate()
  if (!valid) return

  try {
    if (isEdit.value) {
      await updateIdc(form)
      ElMessage.success('修改成功')
    } else {
      await addIdc(form)
      ElMessage.success('添加成功')
    }
    router.push('/idc/list')
  } catch (error) {
    console.error(error)
  }
}

const handleCancel = () => {
  router.back()
}

onMounted(() => {
  getDetail()
})
</script>

<style lang="scss" scoped>
.idc-edit-container {
  .el-select {
    width: 100%;
  }
}
</style>
