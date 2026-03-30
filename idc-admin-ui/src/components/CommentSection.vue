<template>
  <div class="comment-section">
    <div class="comment-header">
      <span class="title">评论 ({{ comments.length }})</span>
    </div>

    <div class="comment-input">
      <el-input
        v-model="newComment"
        type="textarea"
        :rows="3"
        placeholder="发表评论..."
        maxlength="500"
        show-word-limit
      />
      <el-button type="primary" :disabled="!newComment.trim()" @click="handleSubmit">
        发表评论
      </el-button>
    </div>

    <div class="comment-list">
      <div v-if="comments.length === 0" class="empty-comment">
        暂无评论，快来发表第一条评论吧~
      </div>
      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <div class="comment-avatar">
          <el-avatar :size="40" :src="comment.userAvatar">
            {{ comment.userName?.charAt(0)?.toUpperCase() }}
          </el-avatar>
        </div>
        <div class="comment-content">
          <div class="comment-meta">
            <span class="user-name">{{ comment.userName }}</span>
            <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
          </div>
          <div class="comment-text">{{ comment.content }}</div>
          <div class="comment-actions">
            <el-button type="primary" link size="small" @click="handleLike(comment)">
              <el-icon><Star /></el-icon>
              <span>{{ comment.likeCount || 0 }}</span>
            </el-button>
            <el-button
              v-if="isOwner(comment)"
              type="danger"
              link
              size="small"
              @click="handleDelete(comment)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { getCommentList, addComment, deleteComment, likeComment } from '@/api/comment'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  idcId: {
    type: [Number, String],
    required: true
  }
})

const userStore = useUserStore()
const comments = ref([])
const newComment = ref('')

const loadComments = async () => {
  try {
    const res = await getCommentList(props.idcId)
    comments.value = res.data || []
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const handleSubmit = async () => {
  if (!newComment.value.trim()) return
  try {
    await addComment(props.idcId, newComment.value.trim())
    ElMessage.success('评论成功')
    newComment.value = ''
    loadComments()
  } catch (error) {
    ElMessage.error('评论失败')
  }
}

const handleLike = async (comment) => {
  try {
    await likeComment(comment.id)
    comment.likeCount = (comment.likeCount || 0) + 1
    ElMessage.success('点赞成功')
  } catch (error) {
    ElMessage.error('点赞失败')
  }
}

const handleDelete = async (comment) => {
  try {
    await ElMessageBox.confirm('确定删除该评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteComment(comment.id)
    ElMessage.success('删除成功')
    loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const isOwner = (comment) => {
  return userStore.userInfo?.id === comment.userId
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return date.toLocaleDateString()
}

watch(() => props.idcId, () => {
  if (props.idcId) {
    loadComments()
  }
}, { immediate: true })

onMounted(() => {
  if (props.idcId) {
    loadComments()
  }
})
</script>

<style lang="scss" scoped>
.comment-section {
  .comment-header {
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 15px;

    .title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }

  .comment-input {
    margin-bottom: 20px;

    .el-textarea {
      margin-bottom: 10px;
    }

    .el-button {
      float: right;
    }
  }

  .comment-list {
    clear: both;

    .empty-comment {
      text-align: center;
      color: #909399;
      padding: 40px 0;
    }

    .comment-item {
      display: flex;
      padding: 15px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      .comment-avatar {
        margin-right: 12px;
        flex-shrink: 0;
      }

      .comment-content {
        flex: 1;

        .comment-meta {
          margin-bottom: 8px;

          .user-name {
            font-weight: 500;
            color: #303133;
            margin-right: 10px;
          }

          .comment-time {
            font-size: 12px;
            color: #909399;
          }
        }

        .comment-text {
          color: #606266;
          line-height: 1.6;
          margin-bottom: 8px;
        }

        .comment-actions {
          display: flex;
          gap: 15px;
        }
      }
    }
  }
}
</style>
