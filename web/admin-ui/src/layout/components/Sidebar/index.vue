<template>
  <div class="sidebar-container" :class="{ 'is-collapsed': !sidebarOpened }">
    <div class="sidebar-logo" @click="$router.push('/dashboard')">
      <span class="logo-icon">◈</span>
      <Transition name="fade">
        <span v-if="sidebarOpened" class="logo-text">苍穹外卖</span>
      </Transition>
    </div>

    <el-scrollbar>
      <el-menu
        :default-active="activeMenu"
        :collapse="!sidebarOpened"
        :collapse-transition="false"
        router
      >
        <template v-for="route in menuRoutes" :key="route.path">
          <el-menu-item v-if="!route.children?.length" :index="route.path">
            <el-icon v-if="route.meta?.icon">
              <component :is="route.meta.icon" />
            </el-icon>
            <template #title>
              <span>{{ route.meta?.title }}</span>
            </template>
          </el-menu-item>

          <el-sub-menu v-else :index="route.path">
            <template #title>
              <el-icon v-if="route.meta?.icon">
                <component :is="route.meta.icon" />
              </el-icon>
              <span>{{ route.meta?.title }}</span>
            </template>
            <el-menu-item
              v-for="child in route.children"
              :key="child.path"
              :index="`${route.path}/${child.path}`"
            >
              {{ child.meta?.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-scrollbar>

    <div class="sidebar-footer">
      <div class="user-info">
        <div class="user-avatar">{{ userName?.charAt(0) || 'A' }}</div>
        <Transition name="fade">
          <span v-if="sidebarOpened" class="user-name">{{ userName || '管理员' }}</span>
        </Transition>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { constantRoutes } from '@/router'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()

const sidebarOpened = computed(() => appStore.sidebarOpened)
const activeMenu = computed(() => route.path)
const userName = computed(() => userStore.userInfo?.name || userStore.userInfo?.userName)

const menuRoutes = computed(() => {
  const rootRoute = constantRoutes.find(r => r.path === '/')
  return rootRoute?.children?.filter(r => !r.meta?.hidden) || []
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.sidebar-container {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: $sidebar-width;
  background: $color-bg-sidebar;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  transition: width $transition-slow;
  border-right: 1px solid rgba(255, 255, 255, 0.06);

  &.is-collapsed {
    width: $sidebar-collapsed;

    .sidebar-logo { justify-content: center; }
    .el-menu-item { justify-content: center; padding: 0 !important; }
  }
}

.sidebar-logo {
  height: $navbar-height;
  display: flex;
  align-items: center;
  padding: 0 20px;
  cursor: pointer;
  background: linear-gradient(135deg, rgba($color-primary, 0.15), rgba($color-primary-light, 0.08));
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
  gap: 10px;
  transition: all $transition-base;

  .logo-icon {
    font-size: 24px;
    background: $gradient-primary;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    flex-shrink: 0;
  }

  .logo-text {
    font-size: 17px;
    font-weight: 700;
    color: $color-text-inverse;
    white-space: nowrap;
    letter-spacing: -0.01em;
  }
}

.el-menu {
  background: transparent;
  border: none;
  padding: 12px 10px;

  .el-menu-item {
    height: 42px;
    line-height: 42px;
    margin-bottom: 2px;
    border-radius: $radius-md;
    color: $color-text-tertiary;
    font-size: 14px;
    font-weight: 500;
    transition: all $transition-fast;

    &:hover {
      background: rgba(255, 255, 255, 0.06);
      color: $color-text-inverse;
    }

    &.is-active {
      background: rgba($color-primary, 0.15) !important;
      color: $color-text-inverse !important;
      font-weight: 600;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 18px;
        background: $gradient-primary;
        border-radius: 0 2px 2px 0;
      }
    }
  }

  &.el-menu--collapse .el-menu-item {
    padding: 0 !important;
    justify-content: center;
    span { display: none; }
  }
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;

  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;

    .user-avatar {
      width: 34px;
      height: 34px;
      border-radius: $radius-md;
      background: $gradient-primary;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: 600;
      font-size: 13px;
      flex-shrink: 0;
    }

    .user-name {
      color: $color-text-inverse;
      font-size: 13px;
      font-weight: 500;
      white-space: nowrap;
    }
  }
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
