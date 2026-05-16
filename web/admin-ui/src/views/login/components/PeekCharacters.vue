<template>
  <div class="characters-container" ref="containerRef">
    <!-- Character 1: Left (curious orange) -->
    <div class="character char-left" :class="charClasses">
      <div class="char-body">
        <div class="char-head">
          <div class="char-face">
            <div class="eye left-eye">
              <div class="pupil" ref="leftPupil1"></div>
            </div>
            <div class="eye right-eye">
              <div class="pupil" ref="rightPupil1"></div>
            </div>
            <div class="mouth" :class="{ smirk: isTyping }"></div>
          </div>
          <div class="ear left-ear"></div>
          <div class="ear right-ear"></div>
        </div>
        <div class="char-torso">
          <div class="arm left-arm" :class="{ covering: isPasswordVisible }"></div>
          <div class="arm right-arm" :class="{ covering: isPasswordVisible }"></div>
        </div>
        <div class="char-feet">
          <div class="foot left-foot"></div>
          <div class="foot right-foot"></div>
        </div>
      </div>
      <div class="char-shadow"></div>
    </div>

    <!-- Character 2: Right (mischievous purple) -->
    <div class="character char-right" :class="charClasses">
      <div class="char-body">
        <div class="char-head">
          <div class="char-face">
            <div class="eye left-eye">
              <div class="pupil" ref="leftPupil2"></div>
            </div>
            <div class="eye right-eye">
              <div class="pupil" ref="rightPupil2"></div>
            </div>
            <div class="mouth" :class="{ smirk: isTyping }"></div>
          </div>
          <div class="ear left-ear"></div>
          <div class="ear right-ear"></div>
        </div>
        <div class="char-torso">
          <div class="arm left-arm" :class="{ covering: isPasswordVisible }"></div>
          <div class="arm right-arm" :class="{ covering: isPasswordVisible }"></div>
        </div>
        <div class="char-feet">
          <div class="foot left-foot"></div>
          <div class="foot right-foot"></div>
        </div>
      </div>
      <div class="char-shadow"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps<{
  isFocused: boolean
  isTyping: boolean
  isPasswordVisible: boolean
}>()

const containerRef = ref<HTMLElement>()
const leftPupil1 = ref<HTMLElement>()
const rightPupil1 = ref<HTMLElement>()
const leftPupil2 = ref<HTMLElement>()
const rightPupil2 = ref<HTMLElement>()

let mouseX = 0
let mouseY = 0
let animFrameId = 0

const charClasses = computed(() => ({
  'is-peeking': props.isFocused,
  'is-turned': props.isPasswordVisible,
}))

function updateEyes() {
  const pupils = [leftPupil1.value, rightPupil1.value, leftPupil2.value, rightPupil2.value]
  pupils.forEach((pupil, i) => {
    if (!pupil) return
    // Different offset multipliers for each character
    const mult = i < 2 ? 0.04 : 0.05
    const offsetX = i < 2 ? -1 : 1

    pupil.style.transform = `translate(${mouseX * mult + offsetX}px, ${mouseY * mult}px)`
  })
}

function onMouseMove(e: MouseEvent) {
  if (!containerRef.value) return
  const rect = containerRef.value.getBoundingClientRect()
  mouseX = e.clientX - (rect.left + rect.width / 2)
  mouseY = e.clientY - (rect.top + rect.height / 2)

  cancelAnimationFrame(animFrameId)
  animFrameId = requestAnimationFrame(updateEyes)
}

onMounted(() => {
  document.addEventListener('mousemove', onMouseMove)
})

onUnmounted(() => {
  document.removeEventListener('mousemove', onMouseMove)
  cancelAnimationFrame(animFrameId)
})
</script>

<style lang="scss" scoped>
$char-orange: #F97316;
$char-purple: #8B5CF6;

.characters-container {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 32px;
  padding: 20px 0;
  height: 180px;
}

.character {
  position: relative;
  transition: transform 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
  transform-origin: bottom center;

  &.is-peeking {
    transform: scale(1.08) translateY(-6px);

    .char-head {
      transform: translateX(20px) rotate(-5deg);
    }
  }

  &.is-turned {
    transform: rotateY(180deg);

    .arm { display: none; }
  }
}

.char-body {
  position: relative;
  z-index: 1;
}

.char-head {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: $char-orange;
  position: relative;
  transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  box-shadow: inset 0 -4px 8px rgba(0, 0, 0, 0.1);

  .char-right & {
    background: $char-purple;
  }
}

.char-face {
  position: absolute;
  top: 28px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 18px;
}

.eye {
  width: 18px;
  height: 20px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.1);
}

.pupil {
  width: 10px;
  height: 11px;
  border-radius: 50%;
  background: #1a1a2e;
  transition: transform 0.15s ease-out;
  position: relative;

  &::after {
    content: '';
    position: absolute;
    width: 3px;
    height: 3px;
    background: white;
    border-radius: 50%;
    top: 2px;
    left: 2px;
  }
}

.mouth {
  width: 14px;
  height: 6px;
  border-radius: 0 0 7px 7px;
  background: #1a1a2e;
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  transition: all 0.3s ease;

  &.smirk {
    width: 20px;
    height: 10px;
    border-radius: 0 0 10px 10px;
    background: #1a1a2e;
  }
}

.ear {
  position: absolute;
  top: 4px;
  width: 16px;
  height: 20px;
  border-radius: 8px 8px 0 0;
  background: inherit;
  opacity: 0.85;
}

.left-ear { left: 6px; transform: rotate(-15deg); }
.right-ear { right: 6px; transform: rotate(15deg); }

.char-torso {
  width: 56px;
  height: 48px;
  background: inherit;
  margin: -8px auto 0;
  border-radius: 20px 20px 8px 8px;
  position: relative;
  filter: brightness(0.92);
}

.arm {
  position: absolute;
  top: 6px;
  width: 10px;
  height: 32px;
  border-radius: 5px;
  background: inherit;
  transform-origin: top center;
  transition: transform 0.3s ease;

  &.left-arm {
    left: -8px;
    transform: rotate(10deg);
  }

  &.right-arm {
    right: -8px;
    transform: rotate(-10deg);
  }

  &.covering {
    &.left-arm { transform: rotate(50deg) translateX(-6px); }
    &.right-arm { transform: rotate(-50deg) translateX(6px); }
  }
}

.char-feet {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: -2px;
}

.foot {
  width: 16px;
  height: 20px;
  border-radius: 8px 8px 4px 4px;
  background: inherit;
  filter: brightness(0.85);
}

.char-shadow {
  width: 60px;
  height: 10px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.1);
  margin: 4px auto 0;
  filter: blur(3px);
}

/* Responsive */
@media (max-width: 768px) {
  .characters-container { gap: 16px; height: 140px; }
  .char-head { width: 56px; height: 56px; }
  .char-torso { width: 42px; height: 36px; }
  .char-face { top: 22px; gap: 12px; }
  .eye { width: 14px; height: 16px; }
  .pupil { width: 8px; height: 8px; }
  .arm { width: 8px; height: 24px; }
  .foot { width: 12px; height: 14px; }
}

@media (max-width: 480px) {
  .characters-container { display: none; }
}
</style>
