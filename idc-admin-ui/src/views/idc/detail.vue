<template>
  <div class="idc-detail-container">
    <el-card shadow="never" class="detail-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button link @click="router.back()">
              <el-icon><ArrowLeft /></el-icon>
              返回
            </el-button>
            <span class="title">{{ idcInfo.name }}</span>
            <el-tag :type="idcInfo.status === 0 ? 'success' : 'danger'" size="small">
              {{ idcInfo.status === 0 ? '正常' : '禁用' }}
            </el-tag>
          </div>
          <div class="header-right">
            <el-button type="primary" @click="handleEdit">编辑</el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="16">
          <div class="info-section">
            <h3 class="section-title">基本信息</h3>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="名称">{{ idcInfo.name }}</el-descriptions-item>
              <el-descriptions-item label="省份">{{ idcInfo.province }}</el-descriptions-item>
              <el-descriptions-item label="城市">{{ idcInfo.city }}</el-descriptions-item>
              <el-descriptions-item label="详细地址">{{ idcInfo.address }}</el-descriptions-item>
              <el-descriptions-item label="联系人">{{ idcInfo.contactName }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ idcInfo.contactPhone }}</el-descriptions-item>
              <el-descriptions-item label="联系邮箱">{{ idcInfo.contactEmail }}</el-descriptions-item>
              <el-descriptions-item label="网站">
                <a v-if="idcInfo.website" :href="idcInfo.website" target="_blank">{{ idcInfo.website }}</a>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="描述" :span="2">{{ idcInfo.description || '-' }}</el-descriptions-item>
              <el-descriptions-item label="电力信息" :span="2">{{ idcInfo.powerInfo || '-' }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatDateTime(idcInfo.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="更新时间">{{ formatDateTime(idcInfo.updateTime) }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <div class="action-section">
            <ActionButtons :idc-id="id" @like-change="handleLikeChange" @collect-change="handleCollectChange" />
          </div>

          <div class="comment-section-wrapper">
            <CommentSection :idc-id="id" />
          </div>
        </el-col>

        <el-col :span="8">
          <div class="score-section">
            <h3 class="section-title">可靠性评分</h3>
            <ScoreDetail :idc-id="id" :score="idcInfo.reliabilityScore || 0" />
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getIdcInfo } from '@/api/idc'
import ActionButtons from '@/components/ActionButtons.vue'
import CommentSection from '@/components/CommentSection.vue'
import ScoreDetail from '@/components/ScoreDetail.vue'

const route = useRoute()
const router = useRouter()
const id = route.params.id

const idcInfo = ref({
  name: '',
  province: '',
  city: '',
  address: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  website: '',
  description: '',
  powerInfo: '',
  status: 0,
  reliabilityScore: 0,
  createTime: null,
  updateTime: null
})

const loadDetail = async () => {
  try {
    const res = await getIdcInfo(id)
    idcInfo.value = res.data
  } catch (error) {
    console.error('加载详情失败:', error)
  }
}

const handleEdit = () => {
  router.push(`/idc/edit/${id}`)
}

const handleLikeChange = (isLiked, count) => {
  console.log('点赞状态变化:', isLiked, count)
}

const handleCollectChange = (isCollected, count) => {
  console.log('收藏状态变化:', isCollected, count)
}

const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  const date = new Date(datetime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="scss" scoped>
.idc-detail-container {
  .detail-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-left {
        display: flex;
        align-items: center;
        gap: 15px;

        .title {
          font-size: 18px;
          font-weight: 600;
        }
      }
    }
  }

  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 15px;
    padding-bottom: 10px;
    border-bottom: 1px solid #ebeef5;
  }

  .info-section {
    margin-bottom: 25px;
  }

  .action-section {
    margin-bottom: 25px;
    padding: 15px;
    background: #f5f7fa;
    border-radius: 8px;
  }

  .comment-section-wrapper {
    margin-bottom: 20px;
  }

  .score-section {
    position: sticky;
    top: 20px;
  }
}
</style>
