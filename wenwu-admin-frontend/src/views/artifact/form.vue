<template>
  <div class="form-page" v-loading="loading">
    <div class="page-header">
      <h2>{{ isEdit ? '✏️ 编辑文物' : '➕ 新增文物' }}</h2>
    </div>
    <el-card shadow="never">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-divider content-position="left">基本信息</el-divider>
        <el-row :gutter="24">
          <el-col :span="12"><el-form-item label="文物名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="英文名称"><el-input v-model="form.nameEn" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="8"><el-form-item label="类型"><el-select v-model="form.category" style="width:100%"><el-option label="瓷器" value="瓷器" /><el-option label="书画" value="书画" /><el-option label="玉器" value="玉器" /><el-option label="青铜" value="青铜" /><el-option label="陶器" value="陶器" /><el-option label="其他" value="其他" /></el-select></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="材质"><el-input v-model="form.material" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="年代"><el-input v-model="form.eraDetail" /></el-form-item></el-col>
        </el-row>
        <el-divider content-position="left">尺寸与规格</el-divider>
        <el-row :gutter="24">
          <el-col :span="6"><el-form-item label="长(cm)"><el-input-number v-model="form.lengthCm" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="宽(cm)"><el-input-number v-model="form.widthCm" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="高(cm)"><el-input-number v-model="form.heightCm" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="重量(g)"><el-input-number v-model="form.weightG" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-divider content-position="left">详情</el-divider>
        <el-form-item label="介绍文本"><el-input v-model="form.description" type="textarea" :rows="6" /></el-form-item>
        <el-form-item label="来源URL"><el-input v-model="form.sourceUrl" /></el-form-item>
        <el-form-item label="文物图片">
          <el-upload v-model:file-list="fileList" :auto-upload="false" list-type="picture-card" :multiple="true" :limit="9" accept="image/jpeg,image/png,image/webp">
            <el-icon><Plus /></el-icon>
            <template #tip><div style="font-size:12px;color:#999">支持 jpg/png/webp，最多 9 张</div></template>
          </el-upload>
        </el-form-item>
      </el-form>
    </el-card>
    <div class="form-actions">
      <el-button @click="$router.push('/artifacts')">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ isEdit ? '保存修改' : '保存' }}</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'
import type { FormInstance, FormRules } from 'element-plus'
import type { UploadUserFile } from 'element-plus'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const formRef = ref<FormInstance>()
const loading = ref(false)
const submitting = ref(false)
const fileList = ref<UploadUserFile[]>([])

const form = reactive({
  name: '', nameEn: '', category: '', material: '', eraDetail: '',
  lengthCm: undefined as number | undefined,
  widthCm: undefined as number | undefined,
  heightCm: undefined as number | undefined,
  weightG: undefined as number | undefined,
  description: '', sourceUrl: '',
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入文物名称', trigger: 'blur' }],
}

async function fetchArtifact() {
  if (!isEdit.value) return
  loading.value = true
  try { const r = await request.get('/artifacts/' + route.params.id); Object.assign(form, r.data.data) }
  catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const fd = new FormData()
    fd.append('name', form.name)
    if (form.nameEn) fd.append('nameEn', form.nameEn)
    if (form.category) fd.append('category', form.category)
    if (form.material) fd.append('material', form.material)
    if (form.eraDetail) fd.append('eraDetail', form.eraDetail)
    if (form.lengthCm !== undefined) fd.append('lengthCm', String(form.lengthCm))
    if (form.widthCm !== undefined) fd.append('widthCm', String(form.widthCm))
    if (form.heightCm !== undefined) fd.append('heightCm', String(form.heightCm))
    if (form.weightG !== undefined) fd.append('weightG', String(form.weightG))
    if (form.description) fd.append('description', form.description)
    if (form.sourceUrl) fd.append('sourceUrl', form.sourceUrl)
    fileList.value.forEach(f => { if (f.raw) fd.append('images', f.raw) })
    const cfg = { headers: { 'Content-Type': 'multipart/form-data' } }
    if (isEdit.value) {
      await request.put('/artifacts/' + route.params.id, fd, cfg)
      ElMessage.success('保存成功'); router.push('/artifacts/' + route.params.id)
    } else {
      const r = await request.post('/artifacts', fd, cfg)
      ElMessage.success('新增成功'); router.push('/artifacts/' + r.data.data)
    }
  } catch (err: any) { ElMessage.error(err?.response?.data?.message || '保存失败') }
  finally { submitting.value = false }
}

onMounted(fetchArtifact)
</script>

<style scoped lang="scss">
.page-header { margin-bottom: 18px; }
.form-actions { margin-top: 24px; display: flex; justify-content: center; gap: 12px; }
</style>
