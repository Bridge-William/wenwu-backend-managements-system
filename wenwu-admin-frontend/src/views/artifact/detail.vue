<template>
  <div class="detail-page" v-loading="loading">
    <div class="page-header">
      <el-button @click="$router.push('/artifacts')">← 返回列表</el-button>
      <div>
        <el-button type="primary" @click="$router.push('/artifacts/' + id + '/edit')">✏️ 编辑</el-button>
        <el-popconfirm title="确认删除？" @confirm="handleDelete">
          <template #reference>
            <el-button type="danger">🗑️ 删除</el-button>
          </template>
        </el-popconfirm>
      </div>
    </div>

    <el-row :gutter="24" v-if="artifact">
      <!-- 图片区 -->
      <el-col :span="10">
        <el-card shadow="never">
          <div class="image-area">
            <el-image v-if="artifact.imageUrls?.length" :src="artifact.imageUrls[0]" fit="contain" style="width:100%;height:360px" />
            <div v-else class="no-image">暂无图片</div>
          </div>
        </el-card>
      </el-col>

      <!-- 信息区 -->
      <el-col :span="14">
        <el-card shadow="never">
          <h2 class="artifact-name">{{ artifact.name }}</h2>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="英文名称">{{ artifact.nameEn || '-' }}</el-descriptions-item>
            <el-descriptions-item label="文物编号">{{ artifact.artifactCode || '-' }}</el-descriptions-item>
            <el-descriptions-item label="类型">{{ artifact.category || '-' }}</el-descriptions-item>
            <el-descriptions-item label="材质">{{ artifact.material || '-' }}</el-descriptions-item>
            <el-descriptions-item label="年代">{{ artifact.eraDetail || '-' }}</el-descriptions-item>
            <el-descriptions-item label="尺寸">{{ sizeText }}</el-descriptions-item>
            <el-descriptions-item label="重量">{{ artifact.weightG ? artifact.weightG + 'g' : '-' }}</el-descriptions-item>
            <el-descriptions-item label="工艺技法">{{ artifact.technique || '-' }}</el-descriptions-item>
            <el-descriptions-item label="状态" :span="2">
              <el-tag :type="statusTag" size="small">{{ statusLabel }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <!-- 介绍文本 -->
    <el-card shadow="never" class="desc-card" v-if="artifact?.description">
      <template #header>📝 介绍文本</template>
      <div style="white-space:pre-wrap;line-height:1.8">{{ artifact.description }}</div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const id = computed(() => route.params.id as string)
const loading = ref(false)
const artifact = ref<any>(null)

const sizeText = computed(() => {
  const a = artifact.value
  if (!a) return '-'
  const parts: string[] = []
  if (a.lengthCm) parts.push('长' + a.lengthCm + 'cm')
  if (a.widthCm) parts.push('宽' + a.widthCm + 'cm')
  if (a.heightCm) parts.push('高' + a.heightCm + 'cm')
  return parts.length ? parts.join(' × ') : '-'
})

const statusTag = computed(() => {
  const map: Record<string, string> = { published: 'success', pending: 'warning', rejected: 'danger', draft: 'info' }
  return map[artifact.value?.status] || 'info'
})

const statusLabel = computed(() => {
  const map: Record<string, string> = { published: '已发布', pending: '待审核', rejected: '已驳回', draft: '草稿' }
  return map[artifact.value?.status] || artifact.value?.status
})

async function fetchDetail() {
  loading.value = true
  try {
    const res = await request.get('/artifacts/' + id.value)
    artifact.value = res.data.data
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

async function handleDelete() {
  await request.delete('/artifacts/' + id.value)
  ElMessage.success('已删除')
  router.push('/artifacts')
}

onMounted(fetchDetail)
</script>

<style scoped lang="scss">
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; }
.artifact-name { font-size: 20px; color: #1a365d; margin-bottom: 16px; }
.image-area { min-height: 200px; display: flex; align-items: center; justify-content: center; }
.no-image { color: #b0b8c4; font-size: 14px; }
.desc-card { margin-top: 18px; }
</style>
