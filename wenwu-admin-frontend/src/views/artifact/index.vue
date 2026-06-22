<template>
  <div class="artifact-page">
    <div class="page-header">
      <h2>📋 文物列表</h2>
      <div class="actions">
        <el-button @click="fetchData">🔄 刷新</el-button>
        <el-button type="primary" @click="$router.push('/artifacts/add')">＋ 新增文物</el-button>
      </div>
    </div>

    <!-- 筛选区 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="搜索">
          <el-input v-model="query.keyword" placeholder="文物名称..." clearable @keyup.enter="fetchData" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.category" placeholder="全部" clearable @change="fetchData">
            <el-option label="瓷器" value="瓷器" /><el-option label="书画" value="书画" />
            <el-option label="玉器" value="玉器" /><el-option label="青铜" value="青铜" />
            <el-option label="陶器" value="陶器" /><el-option label="珐琅" value="珐琅" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable @change="fetchData">
            <el-option label="已发布" value="published" />
            <el-option label="待审核" value="pending" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="草稿" value="draft" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="records" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="文物名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="category" label="类型" width="100" />
        <el-table-column prop="material" label="材质" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="statusTag(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="scope">{{ scope.row.createdAt?.substring(0, 16) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="$router.push('/artifacts/' + scope.row.id)">查看</el-button>
            <el-button size="small" type="primary" @click="$router.push('/artifacts/' + scope.row.id + '/edit')">编辑</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(scope.row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const records = ref<any[]>([])
const total = ref(0)
const query = reactive({
  keyword: '', category: '', status: '', page: 1, size: 20
})

async function fetchData() {
  loading.value = true
  try {
    const res = await request.get('/artifacts', { params: query })
    records.value = res.data.data.records || []
    total.value = res.data.data.total || 0
  } catch { records.value = []; total.value = 0 }
  finally { loading.value = false }
}

function resetQuery() {
  query.keyword = ''; query.category = ''; query.status = ''; query.page = 1
  fetchData()
}

function statusTag(s: string) {
  const map: Record<string, string> = { published: 'success', pending: 'warning', rejected: 'danger', draft: 'info' }
  return map[s] || 'info'
}

function statusLabel(s: string) {
  const map: Record<string, string> = { published: '已发布', pending: '待审核', rejected: '已驳回', draft: '草稿' }
  return map[s] || s
}

async function handleDelete(id: number) {
  await request.delete('/artifacts/' + id)
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; }
.filter-card { margin-bottom: 18px; }
.table-card { margin-bottom: 18px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 18px; }
</style>
