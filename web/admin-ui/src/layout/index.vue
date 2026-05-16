<template>
  <div class="app-layout" :class="{ 'sidebar-collapsed': !sidebarOpened }">
    <Sidebar />
    <div class="main-container">
      <Navbar />
      <AppMain />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAppStore } from '@/stores/app'
import Sidebar from './components/Sidebar/index.vue'
import Navbar from './components/Navbar/index.vue'
import AppMain from './components/AppMain.vue'

const appStore = useAppStore()
const sidebarOpened = computed(() => appStore.sidebarOpened)
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.app-layout {
  display: flex;
  min-height: 100vh;

  .main-container {
    margin-left: $sidebar-width;
    width: calc(100% - #{$sidebar-width});
    min-height: 100vh;
    transition: margin-left $transition-slow, width $transition-slow;
    background: $color-bg-content;
  }

  &.sidebar-collapsed .main-container {
    margin-left: $sidebar-collapsed;
    width: calc(100% - #{$sidebar-collapsed});
  }
}
</style>
