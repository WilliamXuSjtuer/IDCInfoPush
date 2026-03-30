<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>CPU使用率</span>
              <el-icon><Cpu /></el-icon>
            </div>
          </template>
          <div class="card-content">
            <el-progress type="dashboard" :percentage="metrics.cpuUsage || 0" :color="getCpuColor" />
            <div class="metric-value">{{ (metrics.cpuUsage || 0).toFixed(2) }}%</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>内存使用率</span>
              <el-icon><Memo /></el-icon>
            </div>
          </template>
          <div class="card-content">
            <el-progress type="dashboard" :percentage="metrics.memoryUsage || 0" :color="getMemoryColor" />
            <div class="metric-value">{{ (metrics.memoryUsage || 0).toFixed(2) }}%</div>
            <div class="metric-detail">{{ formatBytes(metrics.usedMemory) }} / {{ formatBytes(metrics.totalMemory) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>磁盘使用率</span>
              <el-icon><Folder /></el-icon>
            </div>
          </template>
          <div class="card-content">
            <el-progress type="dashboard" :percentage="metrics.diskUsage || 0" :color="getDiskColor" />
            <div class="metric-value">{{ (metrics.diskUsage || 0).toFixed(2) }}%</div>
            <div class="metric-detail">{{ formatBytes(metrics.usedDisk) }} / {{ formatBytes(metrics.totalDisk) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>JVM内存</span>
              <el-icon><Platform /></el-icon>
            </div>
          </template>
          <div class="card-content">
            <el-progress type="dashboard" :percentage="jvmUsage" :color="getJvmColor" />
            <div class="metric-value">{{ formatBytes(metrics.jvmMemory) }}</div>
            <div class="metric-detail">最大: {{ formatBytes(metrics.jvmMaxMemory) }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>系统信息</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="服务器时间">{{ metrics.serverTime }}</el-descriptions-item>
            <el-descriptions-item label="CPU核心数">{{ metrics.availableProcessors }}</el-descriptions-item>
            <el-descriptions-item label="JVM最大内存">{{ formatBytes(metrics.jvmMaxMemory) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>历史监控数据</span>
              <el-select v-model="historyHours" size="small" @change="loadHistoryData">
                <el-option label="最近1小时" :value="1" />
                <el-option label="最近6小时" :value="6" />
                <el-option label="最近24小时" :value="24" />
                <el-option label="最近72小时" :value="72" />
              </el-select>
            </div>
          </template>
          <el-table :data="historyData" max-height="300" size="small">
            <el-table-column label="时间" align="center" prop="createTime" width="160" />
            <el-table-column label="CPU(%)" align="center" prop="cpuUsage" width="80" />
            <el-table-column label="内存(%)" align="center" prop="memoryUsage" width="80" />
            <el-table-column label="磁盘(%)" align="center" prop="diskUsage" width="80" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { getCurrentMetrics, getHistoryMetrics } from '@/api/monitor'

const metrics = ref({})
const historyData = ref([])
const historyHours = ref(24)
let refreshTimer = null

const jvmUsage = computed(() => {
  if (metrics.value.jvmMemory && metrics.value.jvmMaxMemory) {
    return Math.round((metrics.value.jvmMemory / metrics.value.jvmMaxMemory) * 100)
  }
  return 0
})

function formatBytes(bytes) {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

function getCpuColor(percentage) {
  if (percentage < 50) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

function getMemoryColor(percentage) {
  if (percentage < 60) return '#67c23a'
  if (percentage < 85) return '#e6a23c'
  return '#f56c6c'
}

function getDiskColor(percentage) {
  if (percentage < 70) return '#67c23a'
  if (percentage < 90) return '#e6a23c'
  return '#f56c6c'
}

function getJvmColor(percentage) {
  if (percentage < 60) return '#67c23a'
  if (percentage < 85) return '#e6a23c'
  return '#f56c6c'
}

async function loadCurrentMetrics() {
  try {
    const res = await getCurrentMetrics()
    if (res.code === 200) {
      metrics.value = res.data
    }
  } catch (error) {
    console.error('获取监控数据失败:', error)
  }
}

async function loadHistoryData() {
  try {
    const res = await getHistoryMetrics(historyHours.value)
    if (res.code === 200) {
      historyData.value = res.data || []
    }
  } catch (error) {
    console.error('获取历史数据失败:', error)
  }
}

onMounted(() => {
  loadCurrentMetrics()
  loadHistoryData()
  refreshTimer = setInterval(loadCurrentMetrics, 5000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-content {
  text-align: center;
  padding: 20px 0;
}
.metric-value {
  margin-top: 10px;
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
.metric-detail {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}
</style>
