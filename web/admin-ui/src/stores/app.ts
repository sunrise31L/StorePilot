import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarOpened = ref(true)
  const sidebarWithoutAnimation = ref(false)
  const device = ref<'desktop' | 'mobile'>('desktop')
  const statusNumber = ref(0)

  function toggleSidebar(withoutAnimation = false) {
    sidebarOpened.value = !sidebarOpened.value
    sidebarWithoutAnimation.value = withoutAnimation
    localStorage.setItem('sidebar_status', sidebarOpened.value ? 'opened' : 'closed')
  }

  function closeSidebar(withoutAnimation = false) {
    sidebarOpened.value = false
    sidebarWithoutAnimation.value = withoutAnimation
    localStorage.setItem('sidebar_status', 'closed')
  }

  function toggleDevice(dev: 'desktop' | 'mobile') {
    device.value = dev
  }

  function setStatusNumber(num: number) {
    statusNumber.value = num
  }

  return {
    sidebarOpened,
    sidebarWithoutAnimation,
    device,
    statusNumber,
    toggleSidebar,
    closeSidebar,
    toggleDevice,
    setStatusNumber,
  }
})
