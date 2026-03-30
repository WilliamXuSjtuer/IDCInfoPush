<template>
  <div class="search-container">
    <el-card shadow="never" class="search-card">
      <div class="search-header">
        <h2>高级搜索</h2>
        <p class="search-desc">支持关键词搜索、多条件筛选、多源内容搜索</p>
      </div>

      <div class="search-box">
        <el-autocomplete
          v-model="searchParams.keyword"
          :fetch-suggestions="fetchSuggestions"
          placeholder="输入关键词搜索IDC信息..."
          class="search-input"
          @keyup.enter="handleSearch"
          @select="handleSelectSuggestion"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </template>
        </el-autocomplete>
      </div>

      <div class="hot-keywords" v-if="hotKeywords.length > 0">
        <span class="label">热门搜索：</span>
        <el-tag
          v-for="keyword in hotKeywords"
          :key="keyword"
          class="keyword-tag"
          @click="handleKeywordClick(keyword)"
        >
          {{ keyword }}
        </el-tag>
      </div>

      <div class="search-history" v-if="searchHistory.length > 0">
        <span class="label">搜索历史：</span>
        <el-tag
          v-for="keyword in searchHistory"
          :key="keyword"
          type="info"
          class="keyword-tag"
          @click="handleKeywordClick(keyword)"
        >
          {{ keyword }}
        </el-tag>
        <el-button link size="small" @click="clearHistory">清空</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="filter-card">
      <template #header>
        <div class="card-header">
          <span>筛选条件</span>
          <el-button link @click="resetFilters">重置</el-button>
        </div>
      </template>

      <el-form :model="searchParams" inline>
        <el-form-item label="省份">
          <el-select v-model="searchParams.province" placeholder="请选择省份" clearable>
            <el-option label="北京" value="北京" />
            <el-option label="上海" value="上海" />
            <el-option label="广东" value="广东" />
            <el-option label="浙江" value="浙江" />
            <el-option label="江苏" value="江苏" />
            <el-option label="四川" value="四川" />
          </el-select>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="searchParams.city" placeholder="请输入城市" clearable />
        </el-form-item>
        <el-form-item label="最低评分">
          <el-input-number v-model="searchParams.minScore" :min="0" :max="100" :step="10" />
        </el-form-item>
        <el-form-item label="排序字段">
          <el-select v-model="searchParams.sortField" placeholder="请选择" clearable>
            <el-option label="可靠性评分" value="reliabilityScore" />
            <el-option label="创建时间" value="createTime" />
            <el-option label="名称" value="name" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序方式">
          <el-select v-model="searchParams.sortOrder" placeholder="请选择" clearable>
            <el-option label="降序" value="desc" />
            <el-option label="升序" value="asc" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="result-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>
            搜索结果
            <el-tag v-if="total > 0" type="info" size="small">共 {{ total }} 条</el-tag>
            <el-tag v-if="searchTime > 0" type="success" size="small">耗时 {{ searchTime }}ms</el-tag>
          </span>
          <el-radio-group v-model="searchMode" size="small">
            <el-radio-button value="normal">普通搜索</el-radio-button>
            <el-radio-button value="multi">多源搜索</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <template v-if="searchMode === 'normal'">
        <el-table :data="searchResults" border stripe v-if="searchResults.length > 0">
          <el-table-column prop="name" label="名称" min-width="150">
            <template #default="{ row }">
              <el-link type="primary" @click="handleViewDetail(row)">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="province" label="省份" width="80" />
          <el-table-column prop="city" label="城市" width="80" />
          <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
          <el-table-column prop="contactName" label="联系人" width="100" />
          <el-table-column prop="contactPhone" label="联系电话" width="130" />
          <el-table-column prop="reliabilityScore" label="可靠性评分" width="120">
            <template #default="{ row }">
              <el-progress
                :percentage="row.reliabilityScore"
                :color="getScoreColor(row.reliabilityScore)"
                :stroke-width="10"
              />
            </template>
          </el-table-column>
          <el-table-column prop="source" label="来源" width="100" />
        </el-table>

        <el-empty v-else description="暂无搜索结果，请输入关键词搜索" />

        <el-pagination
          v-if="total > 0"
          v-model:current-page="searchParams.pageNum"
          v-model:page-size="searchParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </template>

      <template v-else>
        <div class="multi-source-results" v-if="multiSourceResults.length > 0">
          <div v-for="source in multiSourceResults" :key="source.source" class="source-section">
            <div class="source-header">
              <h4>{{ source.sourceName }}</h4>
              <el-tag size="small">找到 {{ source.count }} 条结果，耗时 {{ source.searchTime }}ms</el-tag>
            </div>

            <template v-if="source.source === 'idc' && source.data && source.data.length > 0">
              <el-table :data="source.data" border stripe size="small">
                <el-table-column prop="name" label="名称" min-width="150" />
                <el-table-column prop="province" label="省份" width="80" />
                <el-table-column prop="city" label="城市" width="80" />
                <el-table-column prop="reliabilityScore" label="评分" width="100" />
              </el-table>
            </template>

            <template v-else-if="source.source === 'attachment' && source.data && source.data.length > 0">
              <el-table :data="source.data" border stripe size="small">
                <el-table-column prop="fileName" label="文件名" min-width="200" />
                <el-table-column prop="fileType" label="类型" width="80" />
                <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
              </el-table>
            </template>

            <el-empty v-else :description="`${source.sourceName}暂无结果`" :image-size="60" />
          </div>
        </div>
        <el-empty v-else description="请输入关键词进行多源搜索" />
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { search, getSuggestions, getHotKeywords, getSearchHistory, multiSourceSearch } from '@/api/search'

const router = useRouter()

const loading = ref(false)
const searchMode = ref('normal')
const searchResults = ref([])
const multiSourceResults = ref([])
const total = ref(0)
const searchTime = ref(0)
const hotKeywords = ref([])
const searchHistory = ref([])

const searchParams = reactive({
  keyword: '',
  province: '',
  city: '',
  tagIds: [],
  minScore: null,
  sortField: 'reliabilityScore',
  sortOrder: 'desc',
  pageNum: 1,
  pageSize: 10
})

const fetchSuggestions = async (queryString, cb) => {
  if (!queryString) {
    cb([])
    return
  }
  try {
    const res = await getSuggestions(queryString, 10)
    const suggestions = (res.data || []).map(item => ({ value: item }))
    cb(suggestions)
  } catch (error) {
    cb([])
  }
}

const handleSearch = async () => {
  if (searchMode.value === 'multi') {
    await handleMultiSourceSearch()
    return
  }

  loading.value = true
  try {
    const res = await search(searchParams)
    searchResults.value = res.data.records || []
    total.value = res.data.total || 0
    searchTime.value = res.data.searchTime || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleMultiSourceSearch = async () => {
  if (!searchParams.keyword) {
    return
  }
  loading.value = true
  try {
    const res = await multiSourceSearch(searchParams.keyword)
    multiSourceResults.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSelectSuggestion = (item) => {
  searchParams.keyword = item.value
  handleSearch()
}

const handleKeywordClick = (keyword) => {
  searchParams.keyword = keyword
  handleSearch()
}

const resetFilters = () => {
  searchParams.province = ''
  searchParams.city = ''
  searchParams.minScore = null
  searchParams.sortField = 'reliabilityScore'
  searchParams.sortOrder = 'desc'
}

const clearHistory = () => {
  searchHistory.value = []
}

const handleViewDetail = (row) => {
  router.push(`/idc/detail/${row.id}`)
}

const getScoreColor = (score) => {
  if (score >= 80) return '#67C23A'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}

const loadHotKeywords = async () => {
  try {
    const res = await getHotKeywords(10)
    hotKeywords.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const loadSearchHistory = async () => {
  try {
    const res = await getSearchHistory(10)
    searchHistory.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadHotKeywords()
  loadSearchHistory()
})
</script>

<style lang="scss" scoped>
.search-container {
  .search-card {
    margin-bottom: 20px;

    .search-header {
      text-align: center;
      margin-bottom: 20px;

      h2 {
        margin: 0 0 10px;
        color: #303133;
      }

      .search-desc {
        color: #909399;
        font-size: 14px;
        margin: 0;
      }
    }

    .search-box {
      display: flex;
      justify-content: center;
      margin-bottom: 20px;

      .search-input {
        width: 600px;
        max-width: 100%;
      }
    }

    .hot-keywords,
    .search-history {
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      gap: 8px;
      margin-top: 15px;

      .label {
        color: #909399;
        font-size: 14px;
      }

      .keyword-tag {
        cursor: pointer;

        &:hover {
          opacity: 0.8;
        }
      }
    }
  }

  .filter-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .result-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .el-pagination {
      margin-top: 15px;
      justify-content: flex-end;
    }

    .multi-source-results {
      .source-section {
        margin-bottom: 20px;

        &:last-child {
          margin-bottom: 0;
        }

        .source-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 10px;
          padding-bottom: 10px;
          border-bottom: 1px solid #ebeef5;

          h4 {
            margin: 0;
            color: #303133;
          }
        }
      }
    }
  }
}
</style>
