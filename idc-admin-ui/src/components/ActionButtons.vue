<template>
  <div class="action-buttons">
    <el-button
      :type="isLiked ? 'primary' : 'default'"
      :icon="isLiked ? StarFilled : Star"
      @click="handleLike"
    >
      {{ isLiked ? '已点赞' : '点赞' }}
      <span v-if="likeCount > 0" class="count">({{ likeCount }})</span>
    </el-button>

    <el-button
      :type="isCollected ? 'warning' : 'default'"
      :icon="isCollected ? CollectionTag : CollectionTag"
      @click="handleCollect"
    >
      {{ isCollected ? '已收藏' : '收藏' }}
      <span v-if="collectCount > 0" class="count">({{ collectCount }})</span>
    </el-button>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Star, StarFilled, CollectionTag } from '@element-plus/icons-vue'
import { checkFavorite, toggleFavorite, getFavoriteCount } from '@/api/favorite'

const props = defineProps({
  idcId: {
    type: [Number, String],
    required: true
  }
})

const emit = defineEmits(['like-change', 'collect-change'])

const FAVORITE_TYPE_LIKE = 1
const FAVORITE_TYPE_COLLECT = 2

const isLiked = ref(false)
const isCollected = ref(false)
const likeCount = ref(0)
const collectCount = ref(0)

const loadStatus = async () => {
  try {
    const [likeStatusRes, collectStatusRes, likeCountRes, collectCountRes] = await Promise.all([
      checkFavorite(props.idcId, FAVORITE_TYPE_LIKE),
      checkFavorite(props.idcId, FAVORITE_TYPE_COLLECT),
      getFavoriteCount(props.idcId, FAVORITE_TYPE_LIKE),
      getFavoriteCount(props.idcId, FAVORITE_TYPE_COLLECT)
    ])
    isLiked.value = likeStatusRes.data || false
    isCollected.value = collectStatusRes.data || false
    likeCount.value = likeCountRes.data || 0
    collectCount.value = collectCountRes.data || 0
  } catch (error) {
    console.error('加载状态失败:', error)
  }
}

const handleLike = async () => {
  try {
    await toggleFavorite(props.idcId, FAVORITE_TYPE_LIKE, isLiked.value)
    isLiked.value = !isLiked.value
    likeCount.value = isLiked.value ? likeCount.value + 1 : likeCount.value - 1
    ElMessage.success(isLiked.value ? '点赞成功' : '取消点赞')
    emit('like-change', isLiked.value, likeCount.value)
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleCollect = async () => {
  try {
    await toggleFavorite(props.idcId, FAVORITE_TYPE_COLLECT, isCollected.value)
    isCollected.value = !isCollected.value
    collectCount.value = isCollected.value ? collectCount.value + 1 : collectCount.value - 1
    ElMessage.success(isCollected.value ? '收藏成功' : '取消收藏')
    emit('collect-change', isCollected.value, collectCount.value)
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

watch(() => props.idcId, () => {
  if (props.idcId) {
    loadStatus()
  }
}, { immediate: true })

onMounted(() => {
  if (props.idcId) {
    loadStatus()
  }
})
</script>

<style lang="scss" scoped>
.action-buttons {
  display: flex;
  gap: 10px;

  .count {
    margin-left: 5px;
  }
}
</style>
