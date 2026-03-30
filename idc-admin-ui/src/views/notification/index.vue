<template>
  <div class="notification-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="通知列表" name="notification">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>我的通知</span>
              <div>
                <el-button type="primary" @click="handleMarkAllRead">全部标记已读</el-button>
                <el-button type="danger" :disabled="selectedNotifications.length === 0" @click="handleBatchDelete">
                  批量删除
                </el-button>
              </div>
            </div>
          </template>

          <el-table v-loading="loading" :data="notificationList" @selection-change="handleSelectionChange">
            <el-table-column type="selection" width="55" />
            <el-table-column prop="title" label="标题" min-width="150">
              <template #default="{ row }">
                <span :class="{ 'unread-title': row.isRead === 0 }">{{ row.title }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.type === 1" type="success">系统</el-tag>
                <el-tag v-else-if="row.type === 2" type="warning">邮件</el-tag>
                <el-tag v-else-if="row.type === 3" type="info">短信</el-tag>
                <el-tag v-else type="primary">微信</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="180" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.isRead === 0" type="primary" link @click="handleMarkRead(row)">标记已读</el-button>
                <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="通知配置" name="config">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>通知方式配置</span>
            </div>
          </template>

          <el-form :model="configForm" label-width="120px">
            <el-form-item label="站内通知">
              <el-switch v-model="configForm.system.enabled" />
            </el-form-item>
            <el-form-item label="邮箱地址">
              <el-input v-model="configForm.email.configValue" placeholder="请输入邮箱地址" :disabled="!configForm.email.enabled" />
              <el-switch v-model="configForm.email.enabled" style="margin-left: 10px" />
            </el-form-item>
            <el-form-item label="手机号码">
              <el-input v-model="configForm.sms.configValue" placeholder="请输入手机号码" :disabled="!configForm.sms.enabled" />
              <el-switch v-model="configForm.sms.enabled" style="margin-left: 10px" />
            </el-form-item>
            <el-form-item label="微信号">
              <el-input v-model="configForm.wechat.configValue" placeholder="请输入微信号" :disabled="!configForm.wechat.enabled" />
              <el-switch v-model="configForm.wechat.enabled" style="margin-left: 10px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="我的订阅" name="subscription">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>IDC订阅管理</span>
            </div>
          </template>

          <el-table v-loading="subscriptionLoading" :data="subscriptionList">
            <el-table-column prop="idcId" label="IDC ID" width="100" />
            <el-table-column prop="notificationType" label="通知类型" width="150">
              <template #default="{ row }">
                <el-tag v-if="row.notificationType === 1">全部通知</el-tag>
                <el-tag v-else-if="row.notificationType === 2" type="success">仅更新</el-tag>
                <el-tag v-else type="info">仅新增</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="enabled" label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.enabled === 1" type="success">已启用</el-tag>
                <el-tag v-else type="info">已禁用</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="订阅时间" width="180" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="danger" link @click="handleUnsubscribe(row)">取消订阅</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getNotificationList,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  deleteNotification,
  batchDeleteNotification,
  getNotificationConfig,
  updateNotificationConfig,
  getSubscriptionList,
  unsubscribeIdc
} from '@/api/notification'

const activeTab = ref('notification')
const loading = ref(false)
const subscriptionLoading = ref(false)
const notificationList = ref([])
const subscriptionList = ref([])
const selectedNotifications = ref([])
const unreadCount = ref(0)

const configForm = reactive({
  system: { enabled: true },
  email: { enabled: false, configValue: '' },
  sms: { enabled: false, configValue: '' },
  wechat: { enabled: false, configValue: '' }
})

const notificationTypeMap = {
  'system': 1,
  'email': 2,
  'sms': 3,
  'wechat': 4
}

const getNotifications = async () => {
  loading.value = true
  try {
    const res = await getNotificationList()
    notificationList.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const getUnread = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data?.count || 0
  } catch (error) {
    console.error(error)
  }
}

const getConfigs = async () => {
  try {
    const res = await getNotificationConfig()
    const configs = res.data || []
    configs.forEach(config => {
      const key = getConfigKey(config.notificationType)
      if (key) {
        configForm[key].enabled = config.enabled === 1
        configForm[key].configValue = config.configValue
      }
    })
  } catch (error) {
    console.error(error)
  }
}

const getConfigKey = (type) => {
  const map = { 1: 'system', 2: 'email', 3: 'sms', 4: 'wechat' }
  return map[type]
}

const getSubscriptions = async () => {
  subscriptionLoading.value = true
  try {
    const res = await getSubscriptionList()
    subscriptionList.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    subscriptionLoading.value = false
  }
}

const handleTabChange = (tabName) => {
  if (tabName === 'notification') {
    getNotifications()
  } else if (tabName === 'config') {
    getConfigs()
  } else if (tabName === 'subscription') {
    getSubscriptions()
  }
}

const handleSelectionChange = (selection) => {
  selectedNotifications.value = selection
}

const handleMarkRead = async (row) => {
  try {
    await markAsRead(row.id)
    ElMessage.success('标记已读成功')
    getNotifications()
    getUnread()
  } catch (error) {
    console.error(error)
  }
}

const handleMarkAllRead = async () => {
  try {
    await markAllAsRead()
    ElMessage.success('全部标记已读成功')
    getNotifications()
    getUnread()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteNotification(row.id)
      ElMessage.success('删除成功')
      getNotifications()
      getUnread()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedNotifications.value.length} 条通知吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedNotifications.value.map(item => item.id)
      await batchDeleteNotification(ids)
      ElMessage.success('批量删除成功')
      getNotifications()
      getUnread()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleSaveConfig = async () => {
  try {
    for (const [key, value] of Object.entries(configForm)) {
      if (key !== 'system') {
        await updateNotificationConfig({
          notificationType: notificationTypeMap[key],
          configValue: value.configValue || '',
          enabled: value.enabled ? 1 : 0
        })
      }
    }
    ElMessage.success('保存配置成功')
  } catch (error) {
    console.error(error)
  }
}

const handleUnsubscribe = (row) => {
  ElMessageBox.confirm('确定要取消订阅该IDC吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await unsubscribeIdc(row.idcId)
      ElMessage.success('取消订阅成功')
      getSubscriptions()
    } catch (error) {
      console.error(error)
    }
  })
}

onMounted(() => {
  getNotifications()
  getUnread()
})
</script>

<style lang="scss" scoped>
.notification-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .unread-title {
    font-weight: bold;
    color: #409eff;
  }
}
</style>
