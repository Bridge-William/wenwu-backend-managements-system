<template>
  <div>
    <h2 style="margin-bottom:18px">✅ 内容审核</h2>
    <el-card shadow="never">
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="文物名称" min-width="200" />
        <el-table-column prop="category" label="类型" width="100" />
        <el-table-column label="提交时间" width="170">
          <template #default="s">{{ s.row.createdAt?.substring(0,16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="s">
            <el-button size="small" type="success" @click="handleApprove(s.row.id)">通过</el-button>
            <el-button size="small" type="danger" @click="handleReject(s.row.id)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const records = ref<any[]>([])
const loading = ref(false)

async function fetch() {
  loading.value = true
  try { const r = await request.get('/review'); records.value = r.data.data.records || [] }
  catch {} finally { loading.value = false }
}

async function handleApprove(id: number) {
  await request.post(`/review/${id}/approve`)
  ElMessage.success('已通过'); fetch()
}

async function handleReject(id: number) {
  await request.post(`/review/${id}/reject`, { reason: '内容需补充' })
  ElMessage.success('已驳回'); fetch()
}

onMounted(fetch)
</script>
