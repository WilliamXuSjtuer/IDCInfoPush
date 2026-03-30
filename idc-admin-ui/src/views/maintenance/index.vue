<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="数据备份" name="backup">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>数据备份管理</span>
              <el-button type="primary" @click="handleCreateBackup" :loading="backupLoading">
                <el-icon><Plus /></el-icon>
                创建备份
              </el-button>
            </div>
          </template>
          <el-table :data="backupList" stripe v-loading="backupListLoading">
            <el-table-column prop="fileName" label="文件名" min-width="200" />
            <el-table-column prop="fileSize" label="文件大小" width="120">
              <template #default="{ row }">
                {{ formatFileSize(row.fileSize) }}
              </template>
            </el-table-column>
            <el-table-column prop="backupType" label="备份类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.backupType === 1 ? 'primary' : 'success'">
                  {{ row.backupType === 1 ? '全量' : '增量' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getBackupStatusType(row.status)">
                  {{ getBackupStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column prop="createBy" label="创建者" width="100" />
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleRestoreBackup(row)" :disabled="row.status !== 1">
                  恢复
                </el-button>
                <el-button type="danger" link @click="handleDeleteBackup(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="相似检测" name="similar">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>相似IDC检测</span>
              <div>
                <el-input-number v-model="similarityThreshold" :min="0" :max="1" :step="0.1" :precision="2" style="width: 120px; margin-right: 10px" />
                <el-button type="primary" @click="handleDetectSimilar" :loading="similarLoading">
                  检测相似数据
                </el-button>
              </div>
            </div>
          </template>
          <el-table :data="similarList" stripe v-loading="similarLoading">
            <el-table-column prop="idcId1" label="IDC ID 1" width="100" />
            <el-table-column prop="name1" label="名称 1" min-width="150" />
            <el-table-column prop="idcId2" label="IDC ID 2" width="100" />
            <el-table-column prop="name2" label="名称 2" min-width="150" />
            <el-table-column prop="similarity" label="相似度" width="120">
              <template #default="{ row }">
                <el-progress :percentage="Math.round(row.similarity * 100)" :stroke-width="10" />
              </template>
            </el-table-column>
            <el-table-column prop="similarityDetail" label="详情" min-width="250" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleCompare(row.idcId1, row.idcId2)">
                  对比
                </el-button>
                <el-button type="warning" link @click="handleMerge(row.idcId1, row.idcId2)">
                  合并
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="冲突管理" name="conflict">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>数据冲突管理</span>
              <div>
                <el-select v-model="conflictStatus" placeholder="状态筛选" clearable style="width: 120px; margin-right: 10px">
                  <el-option label="待处理" :value="0" />
                  <el-option label="已解决" :value="1" />
                  <el-option label="已忽略" :value="2" />
                </el-select>
                <el-button type="primary" @click="handleDetectConflicts" :loading="conflictDetectLoading">
                  检测冲突
                </el-button>
              </div>
            </div>
          </template>
          <el-table :data="conflictList" stripe v-loading="conflictLoading">
            <el-table-column prop="idcId" label="IDC ID" width="100" />
            <el-table-column prop="conflictType" label="冲突类型" width="150">
              <template #default="{ row }">
                <el-tag :type="getConflictTypeTag(row.conflictType)">
                  {{ getConflictTypeLabel(row.conflictType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sourceData" label="源数据" min-width="200">
              <template #default="{ row }">
                <el-popover placement="top" :width="400" trigger="hover">
                  <template #reference>
                    <el-button type="primary" link>查看详情</el-button>
                  </template>
                  <pre style="white-space: pre-wrap">{{ formatJson(row.sourceData) }}</pre>
                </el-popover>
              </template>
            </el-table-column>
            <el-table-column prop="conflictData" label="冲突数据" min-width="200">
              <template #default="{ row }">
                <el-popover placement="top" :width="400" trigger="hover">
                  <template #reference>
                    <el-button type="warning" link>查看详情</el-button>
                  </template>
                  <pre style="white-space: pre-wrap">{{ formatJson(row.conflictData) }}</pre>
                </el-popover>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getConflictStatusType(row.status)">
                  {{ getConflictStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleResolveConflict(row, 1)" :disabled="row.status !== 0">
                  解决
                </el-button>
                <el-button type="info" link @click="handleResolveConflict(row, 2)" :disabled="row.status !== 0">
                  忽略
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="compareDialogVisible" title="IDC数据对比" width="800px">
      <div v-if="compareResult" class="compare-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="源IDC">{{ compareResult.sourceName }} (ID: {{ compareResult.sourceId }})</el-descriptions-item>
          <el-descriptions-item label="目标IDC">{{ compareResult.targetName }} (ID: {{ compareResult.targetId }})</el-descriptions-item>
          <el-descriptions-item label="整体相似度" :span="2">
            <el-progress :percentage="Math.round(compareResult.overallSimilarity * 100)" :stroke-width="15" />
          </el-descriptions-item>
        </el-descriptions>
        <el-divider>字段差异对比</el-divider>
        <el-table :data="compareResult.fieldDiffs" stripe>
          <el-table-column prop="fieldLabel" label="字段" width="100" />
          <el-table-column prop="sourceValue" label="源值" min-width="150">
            <template #default="{ row }">
              <span :class="{ 'diff-highlight': row.isConflict }">{{ row.sourceValue || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="targetValue" label="目标值" min-width="150">
            <template #default="{ row }">
              <span :class="{ 'diff-highlight': row.isConflict }">{{ row.targetValue || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="isConflict" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isConflict ? 'danger' : 'success'">
                {{ row.isConflict ? '不同' : '相同' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="mergeDialogVisible" title="合并IDC数据" width="500px">
      <el-form :model="mergeForm" label-width="100px">
        <el-form-item label="源IDC ID">
          <el-input v-model="mergeForm.sourceId" disabled />
        </el-form-item>
        <el-form-item label="目标IDC ID">
          <el-input v-model="mergeForm.targetId" disabled />
        </el-form-item>
        <el-form-item label="合并策略">
          <el-select v-model="mergeForm.strategy" style="width: 100%">
            <el-option label="源数据覆盖目标" value="SOURCE_OVERWRITE" />
            <el-option label="目标数据保留" value="TARGET_OVERWRITE" />
            <el-option label="字段智能合并" value="FIELD_MERGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="mergeForm.remark" type="textarea" :rows="3" placeholder="请输入合并原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="mergeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmMerge" :loading="mergeLoading">确认合并</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  createBackup, getBackupList, restoreBackup, deleteBackup,
  detectSimilarIdc, compareIdcInfo, mergeIdcInfo,
  detectConflicts, getConflictList, resolveConflict
} from '@/api/maintenance'

const activeTab = ref('backup')

const backupList = ref([])
const backupLoading = ref(false)
const backupListLoading = ref(false)

const similarList = ref([])
const similarLoading = ref(false)
const similarityThreshold = ref(0.7)

const conflictList = ref([])
const conflictLoading = ref(false)
const conflictDetectLoading = ref(false)
const conflictStatus = ref(null)

const compareDialogVisible = ref(false)
const compareResult = ref(null)

const mergeDialogVisible = ref(false)
const mergeForm = ref({
  sourceId: null,
  targetId: null,
  strategy: 'FIELD_MERGE',
  remark: ''
})
const mergeLoading = ref(false)

function formatFileSize(bytes) {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(2) + ' MB'
}

function getBackupStatusType(status) {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

function getBackupStatusLabel(status) {
  const labels = { 0: '进行中', 1: '成功', 2: '失败' }
  return labels[status] || '未知'
}

function getConflictTypeTag(type) {
  const tags = { NAME_CONFLICT: 'danger', CONTACT_CONFLICT: 'warning' }
  return tags[type] || 'info'
}

function getConflictTypeLabel(type) {
  const labels = { NAME_CONFLICT: '名称冲突', CONTACT_CONFLICT: '联系方式冲突' }
  return labels[type] || type
}

function getConflictStatusType(status) {
  const types = { 0: 'warning', 1: 'success', 2: 'info' }
  return types[status] || 'info'
}

function getConflictStatusLabel(status) {
  const labels = { 0: '待处理', 1: '已解决', 2: '已忽略' }
  return labels[status] || '未知'
}

function formatJson(str) {
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

async function loadBackupList() {
  backupListLoading.value = true
  try {
    const res = await getBackupList()
    if (res.code === 200) {
      backupList.value = res.data || []
    }
  } catch (error) {
    console.error('加载备份列表失败:', error)
  } finally {
    backupListLoading.value = false
  }
}

async function handleCreateBackup() {
  backupLoading.value = true
  try {
    const res = await createBackup()
    if (res.code === 200) {
      ElMessage.success('备份创建成功: ' + res.data)
      loadBackupList()
    }
  } catch (error) {
    ElMessage.error('备份创建失败')
  } finally {
    backupLoading.value = false
  }
}

async function handleRestoreBackup(row) {
  try {
    await ElMessageBox.confirm(
      `确定要恢复备份 "${row.fileName}" 吗？此操作将覆盖当前数据！`,
      '警告',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const res = await restoreBackup(row.fileName)
    if (res.code === 200) {
      ElMessage.success('数据恢复成功')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('数据恢复失败')
    }
  }
}

async function handleDeleteBackup(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除备份 "${row.fileName}" 吗？`,
      '确认删除',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const res = await deleteBackup(row.fileName)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadBackupList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

async function handleDetectSimilar() {
  similarLoading.value = true
  try {
    const res = await detectSimilarIdc(similarityThreshold.value)
    if (res.code === 200) {
      similarList.value = res.data || []
      ElMessage.success(`检测到 ${similarList.value.length} 对相似数据`)
    }
  } catch (error) {
    ElMessage.error('检测失败')
  } finally {
    similarLoading.value = false
  }
}

async function handleCompare(sourceId, targetId) {
  try {
    const res = await compareIdcInfo(sourceId, targetId)
    if (res.code === 200) {
      compareResult.value = res.data
      compareDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('对比失败')
  }
}

function handleMerge(sourceId, targetId) {
  mergeForm.value = {
    sourceId,
    targetId,
    strategy: 'FIELD_MERGE',
    remark: ''
  }
  mergeDialogVisible.value = true
}

async function confirmMerge() {
  mergeLoading.value = true
  try {
    const res = await mergeIdcInfo(mergeForm.value)
    if (res.code === 200) {
      ElMessage.success('合并成功')
      mergeDialogVisible.value = false
      handleDetectSimilar()
    }
  } catch (error) {
    ElMessage.error('合并失败')
  } finally {
    mergeLoading.value = false
  }
}

async function handleDetectConflicts() {
  conflictDetectLoading.value = true
  try {
    const res = await detectConflicts()
    if (res.code === 200) {
      ElMessage.success('冲突检测完成')
      loadConflictList()
    }
  } catch (error) {
    ElMessage.error('冲突检测失败')
  } finally {
    conflictDetectLoading.value = false
  }
}

async function loadConflictList() {
  conflictLoading.value = true
  try {
    const res = await getConflictList(conflictStatus.value)
    if (res.code === 200) {
      conflictList.value = res.data || []
    }
  } catch (error) {
    console.error('加载冲突列表失败:', error)
  } finally {
    conflictLoading.value = false
  }
}

async function handleResolveConflict(row, resolution) {
  const action = resolution === 1 ? '解决' : '忽略'
  try {
    await ElMessageBox.confirm(`确定要${action}此冲突吗？`, '确认', { type: 'warning' })
    const res = await resolveConflict(row.id, resolution)
    if (res.code === 200) {
      ElMessage.success(`冲突已${action}`)
      loadConflictList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

watch(conflictStatus, () => {
  loadConflictList()
})

onMounted(() => {
  loadBackupList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.compare-content {
  padding: 10px;
}

.diff-highlight {
  background-color: #fef0f0;
  padding: 2px 5px;
  border-radius: 3px;
}
</style>
