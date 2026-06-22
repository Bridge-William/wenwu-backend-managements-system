<template>
  <div>
    <h2 style="margin-bottom:18px">📋 日志管理</h2>
    <el-card shadow="never">
      <template #header>
        <el-radio-group v-model="tab" size="small">
          <el-radio-button value="operation">操作日志</el-radio-button>
          <el-radio-button value="security">安全日志</el-radio-button>
          <el-radio-button value="system">系统日志</el-radio-button>
        </el-radio-group>
      </template>

      <!-- 操作日志 -->
      <el-table v-if="tab==='operation'" :data="records" v-loading="loading" stripe>
        <el-table-column prop="createdAt" label="时间" width="160">
          <template #default="s">{{ s.row.createdAt?.substring(0,16) }}</template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="operationType" label="类型" width="100" />
        <el-table-column prop="targetName" label="操作对象" min-width="200" />
        <el-table-column prop="result" label="结果" width="80">
          <template #default="s">
            <el-tag :type="s.row.result==='SUCCESS'?'success':'danger'" size="small">{{ s.row.result }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-else description="日志类型待实现" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import request from '@/utils/request'

const tab = ref('operation')
const records = ref<any[]>([])
const loading = ref(false)

async function fetch() {
  loading.value = true
  try { const r = await request.get('/logs/operations'); records.value = r.data.data.records || [] }
  catch {} finally { loading.value = false }
}

watch(tab, () => { if (tab.value === 'operation') fetch() })
onMounted(fetch)
</script>
