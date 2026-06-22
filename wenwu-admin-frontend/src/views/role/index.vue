<template>
  <div>
    <h2 style="margin-bottom:18px">🔑 角色权限</h2>
    <el-row :gutter="18">
      <el-col :span="8">
        <el-card shadow="never">
          <template #header>角色列表</template>
          <el-table :data="roles" stripe highlight-current-row @row-click="selectRole">
            <el-table-column prop="roleName" label="角色名" />
            <el-table-column prop="roleCode" label="编码" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="never">
          <template #header>{{ currentRole ? currentRole.roleName + ' - 权限配置' : '请选择一个角色' }}</template>
          <div v-if="currentRole">
            <el-checkbox :indeterminate="isIndeterminate" v-model="checkAll" @change="handleCheckAll">全选</el-checkbox>
            <el-divider />
            <div v-for="group in permissionGroups" :key="group.module" style="margin-bottom:16px">
              <div style="font-weight:500;margin-bottom:8px">{{ group.module }}</div>
              <el-checkbox-group v-model="checkedPermissions">
                <el-checkbox v-for="p in group.list" :key="p.id" :label="p.id">{{ p.permissionName }}</el-checkbox>
              </el-checkbox-group>
            </div>
            <el-button type="primary" style="margin-top:12px" @click="savePermissions">保存权限配置</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const roles = ref<any[]>([])
const permissions = ref<any[]>([])
const checkedPermissions = ref<number[]>([])
const currentRole = ref<any>(null)

const checkAll = computed({
  get: () => checkedPermissions.value.length === permissions.value.length,
  set: (val) => { checkedPermissions.value = val ? permissions.value.map((p: any) => p.id) : [] }
})
const isIndeterminate = computed(() =>
  checkedPermissions.value.length > 0 && checkedPermissions.value.length < permissions.value.length)

const permissionGroups = computed(() => {
  const groups: Record<string, any[]> = {}
  permissions.value.forEach((p: any) => {
    if (!groups[p.module]) groups[p.module] = []
    groups[p.module].push(p)
  })
  return Object.entries(groups).map(([module, list]) => ({ module, list }))
})

async function fetchRoles() {
  const r = await request.get('/roles'); roles.value = r.data.data || []
}

async function fetchPermissions() {
  const r = await request.get('/permissions'); permissions.value = r.data.data || []
}

async function selectRole(row: any) {
  currentRole.value = row
  // 简化：获取角色当前的权限 IDs
  checkedPermissions.value = []
}

async function savePermissions() {
  if (!currentRole.value) return
  await request.put('/roles/' + currentRole.value.id + '/permissions', { permissionIds: checkedPermissions.value })
  ElMessage.success('权限配置已保存')
}

onMounted(() => { fetchRoles(); fetchPermissions() })
</script>
