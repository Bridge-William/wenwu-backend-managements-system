<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <div class="logo-icon">🏛</div>
        <h1>文物知识管理后台</h1>
        <p class="subtitle">海外藏中国文物知识管理与服务平台</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        size="large"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item prop="captcha">
          <div class="captcha-row">
            <el-input
              v-model="form.captcha"
              placeholder="验证码"
              maxlength="4"
              style="flex: 1"
            />
            <div class="captcha-box" @click="refreshCaptcha">
              {{ captchaText }}
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            style="width: 100%"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-tips">
        <p><strong>演示账号：</strong></p>
        <p>超级管理员：admin / Admin123</p>
        <p>数据管理员：data / Data123</p>
        <p>内容审核员：review / Review123</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const captchaText = ref('A7K2')

const form = reactive({
  username: 'admin',
  password: 'Admin123',
  captcha: '',
  captchaUuid: '',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
}

const captchaLoading = ref(false)

async function refreshCaptcha() {
  captchaLoading.value = true
  try {
    const res = await request.get('/auth/captcha')
    captchaText.value = res.data.data.code
    form.captchaUuid = res.data.data.uuid
  } catch {
    const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
    let code = ''
    for (let i = 0; i < 4; i++) {
      code += chars[Math.floor(Math.random() * chars.length)]
    }
    captchaText.value = code
    form.captchaUuid = Date.now().toString()
  } finally {
    captchaLoading.value = false
  }
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const loginData = {
      username: form.username,
      password: form.password,
      captcha: form.captcha,
      captchaUuid: form.captchaUuid,
    }
    await userStore.login(loginData)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (err: any) {
    const msg = err?.response?.data?.message || '登录失败'
    ElMessage.error(msg)
    refreshCaptcha()
    form.captcha = ''
  } finally {
    loading.value = false
  }
}

refreshCaptcha()
</script>

<style scoped lang="scss">
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f1b2d 0%, #1a365d 40%, #2a4a7f 100%);
}

.login-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  width: 420px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-icon {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #c5a55a, #d4b96a);
  border-radius: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  margin-bottom: 12px;
}

h1 {
  font-size: 22px;
  color: #1a365d;
  font-weight: 600;
  letter-spacing: 1px;
}

.subtitle {
  color: #8899aa;
  font-size: 13px;
  margin-top: 6px;
}

.captcha-row {
  display: flex;
  gap: 12px;
  align-items: center;
}

.captcha-box {
  width: 120px;
  height: 40px;
  background: linear-gradient(135deg, #e8eef5, #d5dde8);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: bold;
  letter-spacing: 6px;
  color: #4a5568;
  cursor: pointer;
  user-select: none;
  font-style: italic;
  text-decoration: line-through 2px rgba(197, 165, 90, 0.3);
}

.login-tips {
  margin-top: 16px;
  padding: 12px 16px;
  background: #f0f4f9;
  border-radius: 8px;
  font-size: 12px;
  color: #667;
  line-height: 1.8;

  strong {
    color: #1a365d;
  }
}
</style>
