<template>
  <div>
    <h2 style="margin-bottom:18px">🔗 知识图谱管理</h2>

    <el-card shadow="never" style="margin-bottom:18px">
      <div style="display:flex;gap:12px;align-items:center">
        <span style="font-size:14px;font-weight:500">选择文物：</span>
        <el-input v-model="artifactId" placeholder="输入文物ID" style="width:200px" type="number" />
        <el-button type="primary" @click="fetchTriples">查询</el-button>
      </div>
    </el-card>

    <el-card shadow="never" v-if="triples.length > 0">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>三元组列表（文物 ID: {{ artifactId }}）</span>
          <el-button size="small" type="primary" @click="showAdd = true">＋ 添加三元组</el-button>
        </div>
      </template>
      <el-table :data="triples" stripe>
        <el-table-column prop="predicateCode" label="谓词" width="150" />
        <el-table-column prop="objectValue" label="客体" min-width="200" />
        <el-table-column prop="objectType" label="客体类型" width="100" />
        <el-table-column prop="syncStatus" label="同步状态" width="120">
          <template #default="s">
            <el-tag :type="s.row.syncStatus==='synced'?'success':'warning'" size="small">{{ s.row.syncStatus }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="s">
            <el-popconfirm title="确认删除？" @confirm="handleDelete(s.row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-empty v-else-if="searched" description="该文物暂无三元组数据" />

    <el-dialog v-model="showAdd" title="添加三元组" width="450px">
      <el-form label-width="80px">
        <el-form-item label="谓词">
          <el-select v-model="newTriple.predicateCode" style="width:100%">
            <el-option v-for="p in predicates" :key="p.code" :label="p.name" :value="p.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="客体值">
          <el-input v-model="newTriple.objectValue" />
        </el-form-item>
        <el-form-item label="客体类型">
          <el-radio-group v-model="newTriple.objectType">
            <el-radio value="literal">字面值</el-radio>
            <el-radio value="entity">实体</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd=false">取消</el-button>
        <el-button type="primary" @click="handleAdd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const artifactId = ref(1)
const triples = ref<any[]>([])
const predicates = ref<any[]>([])
const searched = ref(false)
const showAdd = ref(false)
const newTriple = ref({ predicateCode: '', objectValue: '', objectType: 'literal' })

async function fetchTriples() {
  if (!artifactId.value) return
  searched.value = true
  try {
    const r = await request.get('/kg/triples', { params: { artifactId: artifactId.value } })
    triples.value = r.data.data || []
  } catch { triples.value = [] }
}

async function fetchPredicates() {
  try {
    const r = await request.get('/kg/predicates')
    predicates.value = r.data.data || []
  } catch {}
}

async function handleAdd() {
  await request.post('/kg/triples', {
    artifactId: Number(artifactId.value),
    ...newTriple.value,
  })
  ElMessage.success('已添加')
  showAdd.value = false
  newTriple.value = { predicateCode: '', objectValue: '', objectType: 'literal' }
  fetchTriples()
}

async function handleDelete(id: number) {
  await request.delete('/kg/triples/' + id)
  ElMessage.success('已删除')
  fetchTriples()
}

onMounted(() => { fetchPredicates(); fetchTriples() })
</script>
