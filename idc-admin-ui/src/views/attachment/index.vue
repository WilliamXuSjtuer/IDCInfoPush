<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true">
      <el-form-item label="文件名称">
        <el-input v-model="queryParams.fileName" placeholder="请输入文件名称" clearable />
      </el-form-item>
      <el-form-item label="文件类型">
        <el-select v-model="queryParams.fileType" placeholder="请选择文件类型" clearable>
          <el-option label="全部" value="" />
          <el-option label="PDF" value="pdf" />
          <el-option label="Word" value="docx" />
          <el-option label="Excel" value="xlsx" />
          <el-option label="PPT" value="ppt" />
          <el-option label="TXT" value="txt" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button type="primary" @click="handleUpload">
          <el-icon><Upload /></el-icon>上传
        </el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="attachmentList">
      <el-table-column label="ID" align="center" prop="id" width="80" />
      <el-table-column label="文件名称" align="center" prop="fileName" show-overflow-tooltip />
      <el-table-column label="文件类型" align="center" prop="fileType" width="100" />
      <el-table-column label="文件大小" align="center" prop="fileSize" width="100">
        <template #default="scope">
          {{ formatFileSize(scope.row.fileSize) }}
        </template>
      </el-table-column>
      <el-table-column label="描述" align="center" prop="description" show-overflow-tooltip />
      <el-table-column label="上传时间" align="center" prop="createTime" width="160" />
      <el-table-column label="操作" align="center" width="200">
        <template #default="scope">
          <el-button link type="primary" @click="handleDownload(scope.row)">下载</el-button>
          <el-button link type="primary" @click="handleParse(scope.row)">解析</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-show="total > 0"
      :total="total"
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :page-sizes="[10, 20, 30, 50]"
      layout="total, sizes, prev, pager, next, jumper"
    />

    <el-dialog title="上传文件" v-model="uploadOpen" width="500px" append-to-body>
      <el-form ref="uploadFormRef" :model="uploadForm" :rules="uploadRules" label-width="80px">
        <el-form-item label="IDC" prop="idcId">
          <el-input v-model="uploadForm.idcId" placeholder="请输入IDC ID" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="uploadForm.description" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="文件" prop="file">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :show-file-list="false"
            :limit="1"
          >
            <template #trigger>
              <el-button type="primary">选择文件</el-button>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadOpen = false">取消</el-button>
        <el-button type="primary" @click="submitUpload">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, toRefs } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAttachmentList, uploadAttachment, downloadAttachment, deleteAttachment, parseAttachment } from '@/api/attachment'
import { useUserStore } from '@/stores/user'

function formatFileSize(bytes) {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const userStore = useUserStore()

const attachmentList = ref([])
const loading = ref(false)
const total = ref(0)
const uploadOpen = ref(false)
const uploadFormRef = ref(null)
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  fileName: '',
  fileType: ''
})

const uploadForm = reactive({
  idcId: null,
  description: '',
  file: null
})
const uploadRules = {
  file: [{ required: true, message: '请选择文件', trigger: 'change' }]
}

function getList() {
  loading.value = true
  getAttachmentList(queryParams).then(res => {
    if (res.code === 200) {
      attachmentList.value = res.data.rows || []
      total.value = res.data.total || 0
    }
    loading.value = false
  })
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function handleUpload() {
  uploadForm.idcId = null
  uploadForm.description = ''
  uploadForm.file = null
  uploadOpen.value = true
}

function submitUpload() {
  uploadFormRef.value.validate(valid => {
    if (valid) {
      uploadAttachment(uploadForm.file, uploadForm.idcId, uploadForm.description).then(res => {
        if (res.code === 200) {
          ElMessage.success('上传成功')
          uploadOpen.value = false
          getList()
        }
      })
    }
  })
}

function handleDownload(row) {
  downloadAttachment(row.id).then(res => {
    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.fileName
    document.body.removeChild(link)
  })
}

function handleParse(row) {
  parseAttachment(row.id).then(res => {
    if (res.code === 200) {
      ElMessage.success('解析成功，请查看解析结果')
    }
  })
}

function handleDelete(row) {
  ElMessageBox.confirm('是否确认删除该附件？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteAttachment(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        getList()
      }
    })
  })
}

getList()
</script>
