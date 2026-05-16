<template>
  <div class="gradient-orbs">
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
    <div class="orb orb-3"></div>
    <div class="orb orb-4"></div>
  </div>
</template>

<style lang="scss" scoped>
.gradient-orbs {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 0;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
  animation: float 20s infinite ease-in-out;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, #818CF8, #6366F1);
  top: -100px;
  left: -100px;
  animation-delay: 0s;
  animation-duration: 18s;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, #A78BFA, #8B5CF6);
  bottom: -50px;
  right: -50px;
  animation-delay: -5s;
  animation-duration: 22s;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: radial-gradient(circle, #635BFF, #4F46E5);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -10s;
  animation-duration: 25s;
}

.orb-4 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, #C084FC, #A855F7);
  top: 30%;
  right: 20%;
  animation-delay: -15s;
  animation-duration: 20s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  25% {
    transform: translate(60px, -40px) scale(1.15);
  }
  50% {
    transform: translate(-30px, 50px) scale(0.95);
  }
  75% {
    transform: translate(-40px, -30px) scale(1.1);
  }
}
</style>
