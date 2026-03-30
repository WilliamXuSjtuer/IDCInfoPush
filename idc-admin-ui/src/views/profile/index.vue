<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="user-card">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          <div class="user-avatar">
            <el-avatar :size="100" :src="userStore.userInfo.avatar">
              {{ userStore.userInfo.nickName?.charAt(0) }}
            </el-avatar>
          </div>
          <div class="user-info">
            <div class="info-item">
              <label>用户名：</label>
              <span>{{ userStore.userInfo.username }}</span>
            </div>
            <div class="info-item">
              <label>昵称：</label>
              <span>{{ userStore.userInfo.nickName }}</span>
            </div>
            <div class="info-item">
              <label>手机号：</label>
              <span>{{ userStore.userInfo.phone || '未设置' }}</span>
            </div>
            <div class="info-item">
              <label>邮箱：</label>
              <span>{{ userStore.userInfo.email || '未设置' }}</span>
            </div>
            <div class="info-item">
              <label>创建时间：</label>
              <span>{{ userStore.userInfo.createTime || '未知' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>修改信息</span>
            </div>
          </template>
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="basic">
              <el-form ref="basicFormRef" :model="basicForm" :rules="basicRules" label-width="80px">
                <el-form-item label="昵称" prop="nickName">
                  <el-input v-model="basicForm.nickName" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="basicForm.phone" placeholder="请输入手机号" maxlength="11" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="basicForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateBasic" :loading="basicLoading">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入当前密码" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdatePwd" :loading="pwdLoading">修改密码</el-button>
                  <el-button @click="resetPwdForm">重置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateUserProfile, updatePassword } from '@/api/user'

const userStore = useUserStore()
const activeTab = ref('basic')
const basicFormRef = ref(null)
const pwdFormRef = ref(null)
const basicLoading = ref(false)
const pwdLoading = ref(false)

const basicForm = reactive({
  nickName: '',
  phone: '',
  email: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const basicRules = {
  nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 5, max: 20, message: '密码长度在 5 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

onMounted(() => {
  basicForm.nickName = userStore.userInfo.nickName || ''
  basicForm.phone = userStore.userInfo.phone || ''
  basicForm.email = userStore.userInfo.email || ''
})

function handleUpdateBasic() {
  basicFormRef.value.validate(valid => {
    if (valid) {
      basicLoading.value = true
      updateUserProfile({
        id: userStore.userInfo.id,
        nickName: basicForm.nickName,
        phone: basicForm.phone,
        email: basicForm.email
      }).then(res => {
        if (res.code === 200) {
          ElMessage.success('修改成功')
          userStore.setUserInfo({
            ...userStore.userInfo,
            nickName: basicForm.nickName,
            phone: basicForm.phone,
            email: basicForm.email
          })
        }
      }).finally(() => {
        basicLoading.value = false
      })
    }
  })
}

function handleUpdatePwd() {
  pwdFormRef.value.validate(valid => {
    if (valid) {
      pwdLoading.value = true
      updatePassword({
        userId: userStore.userInfo.id,
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      }).then(res => {
        if (res.code === 200) {
          ElMessage.success('密码修改成功')
          resetPwdForm()
        }
      }).finally(() => {
        pwdLoading.value = false
      })
    }
  })
}

function resetPwdForm() {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdFormRef.value?.resetFields()
}
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;
}

.user-card {
  text-align: center;

  .user-avatar {
    margin-bottom: 20px;
  }

  .user-info {
    text-align: left;

    .info-item {
      padding: 10px 0;
      border-bottom: 1px solid #ebeef5;

      &:last-child {
        border-bottom: none;
      }

      label {
        color: #909399;
        margin-right: 10px;
      }
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
