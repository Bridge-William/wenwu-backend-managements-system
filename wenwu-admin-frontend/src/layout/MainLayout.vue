<template>
  <div class="layout">
    <Sidebar />
    <div class="main-area">
      <Topbar />
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import Sidebar from './Sidebar.vue'
import Topbar from './Topbar.vue'
</script>

<style scoped lang="scss">
.layout {
  display: flex;
  height: 100vh;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background: var(--content-bg);
}

.content {
  flex: 1;
  padding: 24px 28px;
  overflow-y: auto;
}
</style>
