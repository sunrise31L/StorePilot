<template>
  <button
    class="ihb"
    :disabled="disabled"
  >
    <span class="ihb-label">{{ text }}</span>
    <span class="ihb-hover">
      <slot name="icon">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M5 12h14" />
          <path d="m12 5 7 7-7 7" />
        </svg>
      </slot>
      <span>{{ text }}</span>
    </span>
  </button>
</template>

<script setup lang="ts">
defineProps<{
  text: string
  disabled?: boolean
}>()
</script>

<style lang="scss" scoped>
.ihb {
  position: relative;
  cursor: pointer;
  overflow: hidden;
  border-radius: 9999px;
  border: none;
  background: transparent;
  padding: 0;
  text-align: center;
  font-weight: 600;
  font-size: inherit;
  font-family: inherit;
  display: inline-flex;
  align-items: center;
  justify-content: center;

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }
}

.ihb-label {
  display: inline-block;
  transition: all 0.3s ease;
}

.ihb:hover .ihb-label {
  transform: translateX(48px);
  opacity: 0;
}

.ihb-hover {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-radius: 9999px;
  background: var(--ihb-bg, #635BFF);
  color: var(--ihb-color, white);
  opacity: 0;
  transition: all 0.3s ease;
}

.ihb:hover .ihb-hover {
  opacity: 1;
}
</style>
