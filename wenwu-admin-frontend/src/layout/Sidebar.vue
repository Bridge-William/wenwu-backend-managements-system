<template>
  <div class="sidebar">
    <div class="sidebar-logo">
      <div class="logo-icon">🏛</div>
      <span class="logo-text">文物资管后台</span>
    </div>
    <el-menu
      :default-active="route.path"
      router
      background-color="#1a365d"
      text-color="rgba(255,255,255,0.65)"
      active-text-color="#c5a55a"
    >
      <el-menu-item index="/dashboard">
        <el-icon><DataAnalysis /></el-icon>
        <span>仪表盘</span>
      </el-menu-item>

      <el-sub-menu index="data">
        <template #title>
          <el-icon><List /></el-icon>
          <span>数据管理</span>
        </template>
        <el-menu-item index="/artifacts">文物列表</el-menu-item>
        <el-menu-item index="/artifacts/add">新增文物</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="review">
        <template #title>
          <el-icon><Select /></el-icon>
          <span>内容审核</span>
        </template>
        <el-menu-item index="/review">待审核文物</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/kg">
        <el-icon><Share /></el-icon>
        <span>知识图谱</span>
      </el-menu-item>

      <el-sub-menu index="system">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统管理</span>
        </template>
        <el-menu-item index="/users">用户管理</el-menu-item>
        <el-menu-item index="/roles">角色权限</el-menu-item>
        <el-menu-item index="/logs">日志管理</el-menu-item>
      </el-sub-menu>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<style scoped lang="scss">
.sidebar {
  width: var(--sidebar-width);
  background: var(--sidebar-bg);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  overflow-y: auto;
}

.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-icon {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #c5a55a, #d4b96a);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.logo-text {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
}
</style>
