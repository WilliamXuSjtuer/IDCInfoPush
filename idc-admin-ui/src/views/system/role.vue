<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch">
      <el-form-item label="角色名称" prop="roleName">
        <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="权限字符" prop="roleKey">
        <el-input v-model="queryParams.roleKey" placeholder="请输入权限字符" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="角色状态" clearable style="width: 200px">
          <el-option label="正常" :value="0" />
          <el-option label="停用" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetQuery">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" :disabled="multiple" @click="handleDelete">
          <el-icon><Delete /></el-icon>删除
        </el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="roleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="角色ID" align="center" prop="id" width="80" />
      <el-table-column label="角色名称" align="center" prop="roleName" />
      <el-table-column label="权限字符" align="center" prop="roleKey" />
      <el-table-column label="显示顺序" align="center" prop="sort" width="100" />
      <el-table-column label="状态" align="center" prop="status">
        <template #default="scope">
          <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
            {{ scope.row.status === 0 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" @click="handleUpdate(scope.row)">修改</el-button>
          <el-button link type="primary" @click="handleMenu(scope.row)">菜单权限</el-button>
          <el-button link type="primary" @click="handleDelete(scope.row)">删除</el-button>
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
      @size-change="getList"
      @current-change="getList"
    />

    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="roleFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="权限字符" prop="roleKey">
          <el-input v-model="form.roleKey" placeholder="请输入权限字符" />
        </el-form-item>
        <el-form-item label="显示顺序" prop="sort">
          <el-input-number v-model="form.sort" controls-position="right" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">正常</el-radio>
            <el-radio :value="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog title="菜单权限" v-model="menuOpen" width="500px" append-to-body>
      <el-tree
        ref="menuTreeRef"
        :data="menuOptions"
        :props="{ label: 'menuName', children: 'children' }"
        node-key="id"
        show-checkbox
        default-expand-all
      />
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitMenu">确 定</el-button>
          <el-button @click="menuOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, toRefs, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoleList, createRole, updateRole, deleteRole, batchDeleteRoles, getRoleMenus, assignMenus } from '@/api/role'
import { getMenuTree } from '@/api/menu'

const roleList = ref([])
const menuOptions = ref([])
const loading = ref(false)
const showSearch = ref(true)
const total = ref(0)
const title = ref('')
const open = ref(false)
const menuOpen = ref(false)
const multiple = ref(true)
const ids = ref([])
const currentRoleId = ref(null)
const queryFormRef = ref(null)
const roleFormRef = ref(null)
const menuTreeRef = ref(null)

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    roleName: undefined,
    roleKey: undefined,
    status: undefined
  },
  rules: {
    roleName: [{ required: true, message: '角色名称不能为空', trigger: 'blur' }],
    roleKey: [{ required: true, message: '权限字符不能为空', trigger: 'blur' }]
  }
})

const { queryParams, form, rules } = toRefs(data)

function getList() {
  loading.value = true
  getRoleList(queryParams.value).then(res => {
    if (res.code === 200) {
      roleList.value = res.data.rows
      total.value = res.data.total
    }
    loading.value = false
  })
}

function getMenuOptions() {
  getMenuTree().then(res => {
    if (res.code === 200) {
      menuOptions.value = res.data
    }
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  queryFormRef.value?.resetFields()
  handleQuery()
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  multiple.value = !selection.length
}

function handleAdd() {
  reset()
  open.value = true
  title.value = '添加角色'
}

function handleUpdate(row) {
  reset()
  form.value = { ...row }
  open.value = true
  title.value = '修改角色'
}

function submitForm() {
  roleFormRef.value.validate(valid => {
    if (valid) {
      if (form.value.id != undefined) {
        updateRole(form.value).then(res => {
          if (res.code === 200) {
            ElMessage.success('修改成功')
            open.value = false
            getList()
          }
        })
      } else {
        createRole(form.value).then(res => {
          if (res.code === 200) {
            ElMessage.success('新增成功')
            open.value = false
            getList()
          }
        })
      }
    }
  })
}

function handleDelete(row) {
  const roleIds = row.id || ids.value
  ElMessageBox.confirm('是否确认删除角色编号为"' + roleIds + '"的数据项？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    if (Array.isArray(roleIds)) {
      batchDeleteRoles(roleIds).then(res => {
        if (res.code === 200) {
          getList()
          ElMessage.success('删除成功')
        }
      })
    } else {
      deleteRole(roleIds).then(res => {
        if (res.code === 200) {
          getList()
          ElMessage.success('删除成功')
        }
      })
    }
  })
}

function handleMenu(row) {
  currentRoleId.value = row.id
  getMenuOptions()
  getRoleMenus(row.id).then(res => {
    if (res.code === 200) {
      nextTick(() => {
        menuTreeRef.value.setCheckedKeys(res.data || [])
      })
    }
  })
  menuOpen.value = true
}

function submitMenu() {
  const menuIds = menuTreeRef.value.getCheckedKeys()
  assignMenus(currentRoleId.value, menuIds).then(res => {
    if (res.code === 200) {
      ElMessage.success('分配菜单成功')
      menuOpen.value = false
    }
  })
}

function reset() {
  form.value = {
    id: undefined,
    roleName: undefined,
    roleKey: undefined,
    sort: 0,
    status: 0,
    remark: undefined
  }
  roleFormRef.value?.resetFields()
}

getList()
</script>
