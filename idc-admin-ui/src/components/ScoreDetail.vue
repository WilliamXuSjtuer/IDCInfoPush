<template>
  <div class="score-detail">
    <div class="score-overview">
      <div class="score-circle">
        <el-progress
          type="circle"
          :percentage="score"
          :width="120"
          :stroke-width="10"
          :color="getScoreColor(score)"
        >
          <template #default>
            <span class="score-value">{{ score }}</span>
            <span class="score-label">可靠性评分</span>
          </template>
        </el-progress>
      </div>
      <div class="score-level">
        <el-tag :type="getScoreTagType(score)" size="large">
          {{ getScoreLevel(score) }}
        </el-tag>
      </div>
    </div>

    <div class="score-breakdown">
      <div class="breakdown-title">评分明细</div>
      <div class="breakdown-item">
        <div class="item-header">
          <span class="item-label">基础分</span>
          <span class="item-value">50</span>
        </div>
        <el-progress :percentage="50" :max="100" :show-text="false" />
        <div class="item-desc">所有IDC信息的基础起始分</div>
      </div>

      <div class="breakdown-item">
        <div class="item-header">
          <span class="item-label">信息完整度</span>
          <span class="item-value">{{ completenessScore }}/20</span>
        </div>
        <el-progress
          :percentage="completenessScore"
          :max="20"
          :color="'#67c23a'"
          :show-text="false"
        />
        <div class="item-desc">根据填写的信息字段数量计算</div>
      </div>

      <div class="breakdown-item">
        <div class="item-header">
          <span class="item-label">用户反馈</span>
          <span class="item-value">{{ feedbackScore }}/20</span>
        </div>
        <el-progress
          :percentage="feedbackScore"
          :max="20"
          :color="'#409eff'"
          :show-text="false"
        />
        <div class="item-desc">点赞、收藏、评论综合计算</div>
      </div>

      <div class="breakdown-item">
        <div class="item-header">
          <span class="item-label">时效性</span>
          <span class="item-value">{{ timelinessScore }}/10</span>
        </div>
        <el-progress
          :percentage="timelinessScore"
          :max="10"
          :color="'#e6a23c'"
          :show-text="false"
        />
        <div class="item-desc">根据最后更新时间计算</div>
      </div>
    </div>

    <div class="score-tips">
      <el-alert
        title="评分说明"
        type="info"
        :closable="false"
        show-icon
      >
        <template #default>
          <p>综合评分 = 基础分(50) + 信息完整度(0-20) + 用户反馈(0-20) + 时效性(0-10)</p>
          <p>评分越高，表示该IDC信息越可靠</p>
        </template>
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { getIdcInfo } from '@/api/idc'

const props = defineProps({
  idcId: {
    type: [Number, String],
    required: true
  },
  score: {
    type: Number,
    default: 0
  }
})

const idcInfo = ref(null)

const completenessScore = computed(() => {
  if (!idcInfo.value) return 0
  let score = 0
  if (idcInfo.value.name) score += 2
  if (idcInfo.value.address) score += 3
  if (idcInfo.value.province) score += 2
  if (idcInfo.value.city) score += 2
  if (idcInfo.value.contactName) score += 2
  if (idcInfo.value.contactPhone) score += 2
  if (idcInfo.value.contactEmail) score += 2
  if (idcInfo.value.description) score += 3
  if (idcInfo.value.powerInfo) score += 2
  return Math.min(score, 20)
})

const feedbackScore = computed(() => {
  return Math.min(props.score - 50 - completenessScore.value - timelinessScore.value, 20)
})

const timelinessScore = computed(() => {
  if (!idcInfo.value?.updateTime) return 0
  const updateTime = new Date(idcInfo.value.updateTime)
  const now = new Date()
  const days = Math.floor((now - updateTime) / (1000 * 60 * 60 * 24))
  if (days <= 30) return 10
  if (days <= 90) return 7
  if (days <= 180) return 5
  if (days <= 365) return 3
  return 0
})

const getScoreColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#409eff'
  if (score >= 40) return '#e6a23c'
  return '#f56c6c'
}

const getScoreTagType = (score) => {
  if (score >= 80) return 'success'
  if (score >= 60) return ''
  if (score >= 40) return 'warning'
  return 'danger'
}

const getScoreLevel = (score) => {
  if (score >= 80) return '非常可靠'
  if (score >= 60) return '比较可靠'
  if (score >= 40) return '一般可靠'
  return '可靠性较低'
}

const loadIdcInfo = async () => {
  try {
    const res = await getIdcInfo(props.idcId)
    idcInfo.value = res.data
  } catch (error) {
    console.error('加载IDC信息失败:', error)
  }
}

watch(() => props.idcId, () => {
  if (props.idcId) {
    loadIdcInfo()
  }
}, { immediate: true })

onMounted(() => {
  if (props.idcId) {
    loadIdcInfo()
  }
})
</script>

<style lang="scss" scoped>
.score-detail {
  .score-overview {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 20px 0;

    .score-circle {
      .score-value {
        display: block;
        font-size: 28px;
        font-weight: bold;
        color: #303133;
      }

      .score-label {
        display: block;
        font-size: 12px;
        color: #909399;
        margin-top: 5px;
      }
    }

    .score-level {
      margin-top: 15px;
    }
  }

  .score-breakdown {
    padding: 20px;
    background: #fafafa;
    border-radius: 8px;

    .breakdown-title {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 15px;
    }

    .breakdown-item {
      margin-bottom: 15px;

      &:last-child {
        margin-bottom: 0;
      }

      .item-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 8px;

        .item-label {
          font-size: 13px;
          color: #606266;
        }

        .item-value {
          font-size: 13px;
          font-weight: 500;
          color: #303133;
        }
      }

      .item-desc {
        font-size: 12px;
        color: #909399;
        margin-top: 5px;
      }
    }
  }

  .score-tips {
    margin-top: 15px;

    p {
      margin: 5px 0;
      font-size: 12px;
    }
  }
}
</style>
