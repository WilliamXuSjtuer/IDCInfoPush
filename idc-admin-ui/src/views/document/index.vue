<template>
  <div class="document-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>文档管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加文档
          </el-button>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item label="文档类型">
          <el-select v-model="queryParams.docType" placeholder="全部" clearable @change="getList">
            <el-option label="用户手册" value="manual" />
            <el-option label="API文档" value="api" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="docTitle" label="文档标题" />
        <el-table-column prop="docType" label="文档类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.docType === 'manual'" type="success">用户手册</el-tag>
            <el-tag v-else-if="row.docType === 'api'" type="primary">API文档</el-tag>
            <el-tag v-else type="info">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handlePreview(row)">预览</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px" top="5vh">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="文档标题" prop="docTitle">
          <el-input v-model="form.docTitle" placeholder="请输入文档标题" />
        </el-form-item>
        <el-form-item label="文档类型" prop="docType">
          <el-select v-model="form.docType" placeholder="请选择文档类型">
            <el-option label="用户手册" value="manual" />
            <el-option label="API文档" value="api" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="文档内容" prop="docContent">
          <el-input
            v-model="form.docContent"
            type="textarea"
            :rows="15"
            placeholder="请输入文档内容（支持Markdown格式）"
          />
        </el-form-item>
        <el-form-item label="文件路径" prop="filePath">
          <el-input v-model="form.filePath" placeholder="请输入文件路径（可选）" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" :title="previewTitle" width="900px" top="5vh">
      <div class="preview-content" v-html="previewContent"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDocumentList, addDocument, updateDocument, deleteDocument } from '@/api/document'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('添加文档')
const formRef = ref()
const previewVisible = ref(false)
const previewTitle = ref('')
const previewContent = ref('')

const queryParams = reactive({
  docType: ''
})

const form = reactive({
  id: null,
  docTitle: '',
  docType: 'manual',
  docContent: '',
  filePath: '',
  sort: 0,
  status: 1,
  remark: ''
})

const rules = {
  docTitle: [{ required: true, message: '请输入文档标题', trigger: 'blur' }],
  docType: [{ required: true, message: '请选择文档类型', trigger: 'change' }]
}

const getList = async () => {
  loading.value = true
  try {
    const res = await getDocumentList(queryParams)
    tableData.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '添加文档'
  Object.assign(form, {
    id: null,
    docTitle: '',
    docType: 'manual',
    docContent: '',
    filePath: '',
    sort: 0,
    status: 1,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑文档'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handlePreview = (row) => {
  previewTitle.value = row.docTitle
  previewContent.value = renderMarkdown(row.docContent || '')
  previewVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除【${row.docTitle}】吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteDocument([row.id])
    ElMessage.success('删除成功')
    getList()
  })
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate()
  if (!valid) return

  try {
    if (form.id) {
      await updateDocument(form)
      ElMessage.success('修改成功')
    } else {
      await addDocument(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    getList()
  } catch (error) {
    console.error(error)
  }
}

const renderMarkdown = (content) => {
  if (!content) return ''
  
  let html = content
    .replace(/^### (.*$)/gim, '<h3>$1</h3>')
    .replace(/^## (.*$)/gim, '<h2>$1</h2>')
    .replace(/^# (.*$)/gim, '<h1>$1</h1>')
    .replace(/\*\*(.*)\*\*/gim, '<strong>$1</strong>')
    .replace(/\*(.*)\*/gim, '<em>$1</em>')
    .replace(/!\[(.*?)\]\((.*?)\)/gim, '<img alt="$1" src="$2" />')
    .replace(/\[(.*?)\]\((.*?)\)/gim, '<a href="$2" target="_blank">$1</a>')
    .replace(/`([^`]+)`/gim, '<code>$1</code>')
    .replace(/```([\s\S]*?)```/gim, '<pre><code>$1</code></pre>')
    .replace(/^\- (.*$)/gim, '<li>$1</li>')
    .replace(/^\d+\. (.*$)/gim, '<li>$1</li>')
    .replace(/\n/gim, '<br>')
  
  return html
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.document-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 16px;
  }

  .preview-content {
    padding: 20px;
    background: #f5f7fa;
    border-radius: 4px;
    max-height: 60vh;
    overflow-y: auto;
    line-height: 1.8;

    :deep(h1) {
      font-size: 24px;
      margin-bottom: 16px;
      border-bottom: 1px solid #eee;
      padding-bottom: 8px;
    }

    :deep(h2) {
      font-size: 20px;
      margin: 16px 0;
    }

    :deep(h3) {
      font-size: 16px;
      margin: 12px 0;
    }

    :deep(code) {
      background: #e8e8e8;
      padding: 2px 6px;
      border-radius: 3px;
      font-family: Consolas, monospace;
    }

    :deep(pre) {
      background: #282c34;
      color: #abb2bf;
      padding: 16px;
      border-radius: 4px;
      overflow-x: auto;

      code {
        background: transparent;
        color: inherit;
      }
    }

    :deep(a) {
      color: #409eff;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }

    :deep(li) {
      margin: 4px 0;
    }
  }
}
</style>
