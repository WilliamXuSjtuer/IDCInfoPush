<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>AI智能搜索</span>
              <el-tag type="success">Agent驱动</el-tag>
            </div>
          </template>
          <div class="search-box">
            <el-input
              v-model="keyword"
              placeholder="请输入搜索关键词，例如：北京的数据中心、价格优惠的IDC机房、推荐可靠的IDC..."
              size="large"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button type="primary" @click="handleSearch" :loading="searching">
                  <el-icon><Search /></el-icon>
                  智能搜索
                </el-button>
              </template>
            </el-input>
            <div class="intent-tags" v-if="searchResponse && searchResponse.intents && searchResponse.intents.length > 0">
              <span class="intent-label">识别意图：</span>
              <el-tag v-for="intent in searchResponse.intents" :key="intent" class="intent-tag">
                {{ getIntentLabel(intent) }}
              </el-tag>
            </div>
            <div class="search-strategy" v-if="searchResponse && searchResponse.searchStrategy">
              <el-icon><InfoFilled /></el-icon>
              {{ searchResponse.searchStrategy }}
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>搜索结果</span>
              <span v-if="searchResponse && searchResponse.total" class="result-count">
                找到 {{ searchResponse.total }} 条相关结果
              </span>
              <el-button text @click="clearResult" v-if="searchResponse">
                <el-icon><Delete /></el-icon>清除
              </el-button>
            </div>
          </template>
          <div v-if="searchResponse && searchResponse.results && searchResponse.results.length > 0" class="result-box">
            <div class="result-list">
              <el-card 
                v-for="(item, index) in searchResponse.results" 
                :key="item.id" 
                class="result-item"
                shadow="hover"
                @click="viewDetail(item)"
              >
                <div class="result-header">
                  <span class="result-rank">{{ index + 1 }}</span>
                  <span class="result-name">{{ item.name }}</span>
                  <el-tag :type="getScoreType(item.reliabilityScore)" size="small">
                    可靠性: {{ item.reliabilityScore || 0 }}
                  </el-tag>
                  <el-tag type="info" size="small">
                    相关度: {{ item.relevanceScore ? item.relevanceScore.toFixed(1) : 0 }}
                  </el-tag>
                </div>
                <div class="result-body">
                  <div class="result-location">
                    <el-icon><Location /></el-icon>
                    {{ item.province || '' }}{{ item.city || '' }}{{ item.district || '' }}{{ item.address || '' }}
                  </div>
                  <div class="result-contact" v-if="item.contactName || item.contactPhone">
                    <el-icon><Phone /></el-icon>
                    {{ item.contactName || '' }} {{ item.contactPhone || '' }}
                  </div>
                  <div class="result-match-reason">
                    <el-icon><Promotion /></el-icon>
                    匹配原因: {{ item.matchReason || '综合匹配' }}
                  </div>
                </div>
              </el-card>
            </div>
          </div>
          <el-empty v-else-if="searchResponse" description="未找到匹配的IDC信息" />
          <el-empty v-else description="请输入关键词开始智能搜索" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>搜索历史</span>
              <el-button text @click="refreshHistory">
                <el-icon><Refresh /></el-icon>刷新
              </el-button>
            </div>
          </template>
          <div class="history-list">
            <el-timeline>
              <el-timeline-item
                v-for="task in taskHistory"
                :key="task.id"
                :timestamp="task.createTime"
                placement="top"
              >
                <el-card shadow="hover" class="history-card" @click="viewTask(task)">
                  <div class="history-content">
                    <span class="keyword">{{ task.keyword }}</span>
                    <el-tag :type="getStatusType(task.status)" size="small">
                      {{ getStatusLabel(task.status) }}
                    </el-tag>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-if="taskHistory.length === 0" description="暂无搜索历史" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="detailDialogVisible" title="IDC详细信息" width="700px">
      <div v-if="currentDetail" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="名称">{{ currentDetail.name }}</el-descriptions-item>
          <el-descriptions-item label="可靠性评分">
            <el-tag :type="getScoreType(currentDetail.reliabilityScore)">
              {{ currentDetail.reliabilityScore || 0 }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="省份" :span="2">{{ currentDetail.province }}</el-descriptions-item>
          <el-descriptions-item label="城市">{{ currentDetail.city }}</el-descriptions-item>
          <el-descriptions-item label="区县">{{ currentDetail.district }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ currentDetail.address }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ currentDetail.contactName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentDetail.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentDetail.contactEmail }}</el-descriptions-item>
          <el-descriptions-item label="官网">{{ currentDetail.website }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ currentDetail.description }}</el-descriptions-item>
          <el-descriptions-item label="来源">{{ currentDetail.source }}</el-descriptions-item>
          <el-descriptions-item label="相关度">
            <el-tag type="info">{{ currentDetail.relevanceScore ? currentDetail.relevanceScore.toFixed(1) : 0 }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Delete, Refresh, InfoFilled, Location, Phone, Promotion } from '@element-plus/icons-vue'
import { createSearchTask, getTaskById, getTaskList, parseIntent } from '@/api/agent'

const keyword = ref('')
const searching = ref(false)
const searchResponse = ref(null)
const currentTask = ref(null)
const taskHistory = ref([])
const detailDialogVisible = ref(false)
const currentDetail = ref(null)

const intentLabels = {
  LOCATION: '地区筛选',
  TYPE: '类型筛选',
  PRICE: '价格筛选',
  CONTACT: '联系方式',
  RESOURCE: '资源规格',
  LATEST: '最新数据',
  RECOMMEND: '推荐排序'
}

const statusLabels = {
  0: '待执行',
  1: '执行中',
  2: '已完成',
  3: '执行失败',
  4: '已取消'
}

const statusTypes = {
  0: 'info',
  1: 'warning',
  2: 'success',
  3: 'danger',
  4: 'info'
}

function getIntentLabel(intent) {
  return intentLabels[intent] || intent
}

function getStatusLabel(status) {
  return statusLabels[status] || '未知'
}

function getStatusType(status) {
  return statusTypes[status] || 'info'
}

function getScoreType(score) {
  if (!score) return 'info'
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

async function handleSearch() {
  if (!keyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  searching.value = true
  try {
    const res = await createSearchTask(keyword.value)
    if (res.code === 200) {
      searchResponse.value = res.data
      ElMessage.success('搜索完成')
      refreshHistory()
    }
  } catch (error) {
    ElMessage.error('搜索失败：' + (error.message || '未知错误'))
  } finally {
    searching.value = false
  }
}

async function refreshHistory() {
  try {
    const res = await getTaskList()
    if (res.code === 200) {
      taskHistory.value = res.data || []
    }
  } catch (error) {
    console.error('获取历史失败:', error)
  }
}

function viewTask(task) {
  currentTask.value = task
  keyword.value = task.keyword
}

function viewDetail(item) {
  currentDetail.value = item
  detailDialogVisible.value = true
}

function clearResult() {
  searchResponse.value = null
  keyword.value = ''
}

onMounted(() => {
  refreshHistory()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-box {
  padding: 20px;
}

.intent-tags {
  margin-top: 15px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.intent-label {
  color: #606266;
  font-size: 14px;
}

.intent-tag {
  margin-left: 8px;
}

.search-strategy {
  margin-top: 10px;
  padding: 8px 12px;
  background: #f0f9ff;
  border-radius: 4px;
  color: #409eff;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.result-count {
  color: #409eff;
  font-size: 14px;
}

.result-box {
  padding: 10px;
}

.result-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.result-item {
  cursor: pointer;
  transition: all 0.3s;
}

.result-item:hover {
  border-color: #409eff;
}

.result-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.result-rank {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  font-size: 12px;
  font-weight: bold;
}

.result-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  flex: 1;
}

.result-body {
  padding-left: 34px;
}

.result-location,
.result-contact,
.result-match-reason {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #606266;
  font-size: 13px;
  margin-bottom: 5px;
}

.history-list {
  max-height: 500px;
  overflow-y: auto;
}

.history-card {
  cursor: pointer;
  margin-bottom: 10px;
}

.history-card:hover {
  border-color: #409eff;
}

.history-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-content .keyword {
  font-weight: 500;
  color: #303133;
}

.detail-content {
  padding: 10px;
}
</style>
