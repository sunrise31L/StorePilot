<template>
  <div class="not-found-page">
    <div class="not-found-card">
      <div class="error-code">404</div>
      <h2>页面未找到</h2>
      <p>抱歉，您访问的页面不存在或已被移除</p>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
</script>

<style lang="scss" scoped>
.not-found-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}
.not-found-card {
  text-align: center;
  .error-code {
    font-size: 96px;
    font-weight: 800;
    background: linear-gradient(135deg, #635BFF, #8B5CF6);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    line-height: 1.1;
  }
  h2 { font-size: 22px; color: #1E293B; margin: 16px 0 8px; }
  p { color: #64748B; margin-bottom: 24px; font-size: 14px; }
}
</style>
