<template>
  <div>
    <div style="display:flex;justify-content:space-between;margin-bottom:18px">
      <h2>👥 用户管理</h2>
      <el-button type="primary" @click="showForm = true; formData={}">＋ 新增用户</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="roles" label="角色" width="150" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="s">
            <el-tag :type="s.row.status===1?'success':'danger'" size="small">{{ s.row.status===1?'启用':'禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="s">
            <el-button size="small" @click="editUser(s.row)">编辑</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(s.row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showForm" :title="formData.id?'编辑用户':'新增用户'" width="450px">
      <el-form :model="formData" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="formData.username" :disabled="!!formData.id" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="formData.realName" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="formData.email" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="formData.roleId" style="width:100%">
            <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!formData.id" label="密码"><el-input v-model="formData.password" type="password" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showForm=false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const records = ref<any[]>([])
const roles = ref<any[]>([])
const loading = ref(false)
const showForm = ref(false)
const formData = ref<any>({})

async function fetch() {
  loading.value = true
  try { const r = await request.get('/users'); records.value = r.data.data.records || [] }
  catch {} finally { loading.value = false }
}

async function fetchRoles() {
  try { const r = await request.get('/roles'); roles.value = r.data.data || [] }
  catch {}
}

function editUser(row: any) {
  formData.value = { ...row, roleId: row.roleIds?.[0] }
  showForm.value = true
}

async function handleSave() {
  const d = formData.value
  if (d.id) {
    await request.put('/users/' + d.id, d)
    ElMessage.success('已更新')
  } else {
    await request.post('/users', d)
    ElMessage.success('已创建')
  }
  showForm.value = false; fetch()
}

async function handleDelete(id: number) {
  await request.delete('/users/' + id)
  ElMessage.success('已删除'); fetch()
}

onMounted(() => { fetch(); fetchRoles() })
</script>
