<template>
  <div class="chars-container">
    <!-- Purple: tall rectangle, back layer -->
    <div ref="purpleRef" class="char char-purple" :style="purpleStyle">
      <div class="char-eyes" :style="{ left: purpleEyeLeft, top: purpleEyeTop }">
        <div class="eyeball" :class="{ blinking: isPurpleBlinking }">
          <div class="pupil-inner" :style="{ transform: `translate(${purplePupilOffset.x}px, ${purplePupilOffset.y}px)` }" />
        </div>
        <div class="eyeball" :class="{ blinking: isPurpleBlinking }">
          <div class="pupil-inner" :style="{ transform: `translate(${purplePupilOffset.x}px, ${purplePupilOffset.y}px)` }" />
        </div>
      </div>
    </div>

    <!-- Black: mid rectangle, middle layer -->
    <div ref="blackRef" class="char char-black"  :style="blackStyle">
      <div class="char-eyes" :style="{ left: blackEyeLeft, top: blackEyeTop }">
        <div class="eyeball" :class="{ blinking: isBlackBlinking }">
          <div class="pupil-inner" :style="{ transform: `translate(${blackPupilOffset.x}px, ${blackPupilOffset.y}px)` }" />
        </div>
        <div class="eyeball" :class="{ blinking: isBlackBlinking }">
          <div class="pupil-inner" :style="{ transform: `translate(${blackPupilOffset.x}px, ${blackPupilOffset.y}px)` }" />
        </div>
      </div>
    </div>

    <!-- Orange: semi-circle, front left -->
    <div ref="orangeRef" class="char char-orange"  :style="orangeStyle">
      <div class="char-pupils" :style="{ left: orangeEyeLeft, top: orangeEyeTop }">
        <div class="pupil-dot" :style="{ transform: `translate(${orangePupilOffset.x}px, ${orangePupilOffset.y}px)` }" />
        <div class="pupil-dot" :style="{ transform: `translate(${orangePupilOffset.x}px, ${orangePupilOffset.y}px)` }" />
      </div>
    </div>

    <!-- Yellow: rounded rect, front right -->
    <div ref="yellowRef" class="char char-yellow"  :style="yellowStyle">
      <div class="char-pupils" :style="{ left: yellowEyeLeft, top: yellowEyeTop }">
        <div class="pupil-dot" :style="{ transform: `translate(${yellowPupilOffset.x}px, ${yellowPupilOffset.y}px)` }" />
        <div class="pupil-dot" :style="{ transform: `translate(${yellowPupilOffset.x}px, ${yellowPupilOffset.y}px)` }" />
      </div>
      <div class="char-mouth" :class="{ smirk: isLookingAtEachOther }" :style="{ left: yellowMouthLeft, top: yellowMouthTop }" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps<{
  isTyping: boolean
  isTypingPassword: boolean
  showPassword: boolean
  passwordLength: number
  isLoginFailed: boolean
}>()

const emit = defineEmits<{ (e: 'failedShown'): void }>()

const purpleRef = ref<HTMLElement>()
const blackRef = ref<HTMLElement>()
const orangeRef = ref<HTMLElement>()
const yellowRef = ref<HTMLElement>()

const mouseX = ref(0)
const mouseY = ref(0)
const isPurpleBlinking = ref(false)
const isBlackBlinking = ref(false)
const isLookingAtEachOther = ref(false)
const isPurplePeeking = ref(false)
const isSad = ref(false)

let blinkPurpleTimer: ReturnType<typeof setTimeout> | null = null
let blinkPurpleEndTimer: ReturnType<typeof setTimeout> | null = null
let blinkBlackTimer: ReturnType<typeof setTimeout> | null = null
let blinkBlackEndTimer: ReturnType<typeof setTimeout> | null = null
let lookingTimer: ReturnType<typeof setTimeout> | null = null
let peekScheduleTimer: ReturnType<typeof setTimeout> | null = null
let peekEndTimer: ReturnType<typeof setTimeout> | null = null
let sadTimer: ReturnType<typeof setTimeout> | null = null

// ── Derived states ─────────────────────────────────────────────

const isTurningAway = computed(() =>
  props.isTypingPassword && !props.showPassword
)
const isHiding = computed(() => props.passwordLength > 0 && !props.showPassword)

// ── Mouse ──────────────────────────────────────────────────────

function onMouseMove(e: MouseEvent) { mouseX.value = e.clientX; mouseY.value = e.clientY }

// ── Body position from mouse ───────────────────────────────────

function calcPosition(refEl: HTMLElement | undefined) {
  if (!refEl) return { faceX: 0, faceY: 0, bodySkew: 0 }
  const rect = refEl.getBoundingClientRect()
  const cx = rect.left + rect.width / 2
  const cy = rect.top + rect.height / 3
  const dx = mouseX.value - cx
  const dy = mouseY.value - cy
  return {
    faceX: Math.max(-18, Math.min(18, dx / 16)),
    faceY: Math.max(-12, Math.min(12, dy / 25)),
    bodySkew: Math.max(-8, Math.min(8, -dx / 100)),
  }
}

const purplePos = computed(() => calcPosition(purpleRef.value))
const blackPos = computed(() => calcPosition(blackRef.value))
const orangePos = computed(() => calcPosition(orangeRef.value))
const yellowPos = computed(() => calcPosition(yellowRef.value))

// ── Pupil offset ───────────────────────────────────────────────

function pupilFromEye(
  charRef: HTMLElement | undefined,
  el: number, et: number, half: number, max: number,
): { x: number; y: number } {
  if (!charRef) return { x: 0, y: 0 }
  const r = charRef.getBoundingClientRect()
  const ex = r.left + el + half
  const ey = r.top + et + half
  const dx = mouseX.value - ex
  const dy = mouseY.value - ey
  const d = Math.min(Math.sqrt(dx * dx + dy * dy), max)
  const a = Math.atan2(dy, dx)
  return { x: Math.cos(a) * d, y: Math.sin(a) * d }
}

// ── Eye positions (numeric) ────────────────────────────────────

const pl = computed(() => {
  if (isSad.value) return 50
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 20
  if (isLookingAtEachOther.value) return 55
  return 45 + purplePos.value.faceX
})
const pt = computed(() => {
  if (isSad.value) return 50
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 35
  if (isLookingAtEachOther.value) return 65
  return 40 + purplePos.value.faceY
})
const bl = computed(() => {
  if (isSad.value) return 18
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 10
  if (isLookingAtEachOther.value) return 32
  return 26 + blackPos.value.faceX
})
const bt = computed(() => {
  if (isSad.value) return 38
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 28
  if (isLookingAtEachOther.value) return 12
  return 32 + blackPos.value.faceY
})
const ol = computed(() => {
  if (isSad.value) return 70
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 50
  return 82 + orangePos.value.faceX
})
const ot = computed(() => {
  if (isSad.value) return 98
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 85
  return 90 + orangePos.value.faceY
})
const yl = computed(() => {
  if (isSad.value) return 30
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 20
  return 52 + yellowPos.value.faceX
})
const yt = computed(() => {
  if (isSad.value) return 48
  if (isTurningAway.value || (props.passwordLength > 0 && props.showPassword)) return 35
  return 40 + yellowPos.value.faceY
})

const yml = computed(() => {
  if (isSad.value) return 18
  if (props.passwordLength > 0 && props.showPassword) return 10
  if (isTurningAway.value) return 10
  return 40 + yellowPos.value.faceX
})
const ymt = computed(() => {
  if (isSad.value) return 96
  if (props.passwordLength > 0 && props.showPassword) return 88
  if (isTurningAway.value) return 82
  return 88 + yellowPos.value.faceY
})

const purpleEyeLeft = computed(() => `${pl.value}px`)
const purpleEyeTop = computed(() => `${pt.value}px`)
const blackEyeLeft = computed(() => `${bl.value}px`)
const blackEyeTop = computed(() => `${bt.value}px`)
const orangeEyeLeft = computed(() => `${ol.value}px`)
const orangeEyeTop = computed(() => `${ot.value}px`)
const yellowEyeLeft = computed(() => `${yl.value}px`)
const yellowEyeTop = computed(() => `${yt.value}px`)
const yellowMouthLeft = computed(() => `${yml.value}px`)
const yellowMouthTop = computed(() => `${ymt.value}px`)

// ── Pupil offsets ──────────────────────────────────────────────

const purplePupilOffset = computed(() => {
  if (isSad.value) return { x: 0, y: 5 }
  if (props.passwordLength > 0 && props.showPassword)
    return { x: isPurplePeeking.value ? 4 : -4, y: isPurplePeeking.value ? 5 : -4 }
  if (isLookingAtEachOther.value) return { x: 3, y: 4 }
  if (isTurningAway.value) return { x: -4, y: -2 }
  return pupilFromEye(purpleRef.value, pl.value, pt.value, 9, 5)
})

const blackPupilOffset = computed(() => {
  if (isSad.value) return { x: 0, y: 4 }
  if (props.passwordLength > 0 && props.showPassword) return { x: -4, y: -4 }
  if (isLookingAtEachOther.value) return { x: 0, y: -4 }
  if (isTurningAway.value) return { x: -4, y: -1 }
  return pupilFromEye(blackRef.value, bl.value, bt.value, 8, 4)
})

const orangePupilOffset = computed(() => {
  if (isSad.value) return { x: 0, y: 5 }
  if (props.passwordLength > 0 && props.showPassword) return { x: -5, y: -4 }
  if (isTurningAway.value) return { x: -5, y: -2 }
  return pupilFromEye(orangeRef.value, ol.value, ot.value, 6, 5)
})

const yellowPupilOffset = computed(() => {
  if (isSad.value) return { x: 0, y: 5 }
  if (props.passwordLength > 0 && props.showPassword) return { x: -5, y: -4 }
  if (isTurningAway.value) return { x: -5, y: -2 }
  return pupilFromEye(yellowRef.value, yl.value, yt.value, 6, 5)
})

// ── Body styles ────────────────────────────────────────────────

const purpleStyle = computed(() => {
  const skew = purplePos.value.bodySkew || 0
  const show = props.passwordLength > 0 && props.showPassword
  let h = '400px', t = `skewX(${skew}deg)`
  if (isSad.value) { h = '340px'; t = 'skewX(0deg)' }
  else if (isTurningAway.value) { t = `skewX(${skew + 8}deg) translateX(-30px)` }
  else if (show) { t = 'skewX(0deg)' }
  else if (props.isTyping || isHiding.value) { h = '440px'; t = `skewX(${skew - 12}deg) translateX(40px)` }
  return { height: h, transform: t }
})

const blackStyle = computed(() => {
  const skew = blackPos.value.bodySkew || 0
  const show = props.passwordLength > 0 && props.showPassword
  let t = `skewX(${skew}deg)`
  if (isSad.value) { t = 'skewX(0deg)' }
  else if (isTurningAway.value) { t = `skewX(${skew + 5}deg) translateX(-25px)` }
  else if (show) { t = 'skewX(0deg)' }
  else if (isLookingAtEachOther.value) { t = `skewX(${skew * 1.5 + 10}deg) translateX(20px)` }
  else if (props.isTyping || isHiding.value) { t = `skewX(${skew * 1.5}deg)` }
  return { transform: t }
})

const orangeStyle = computed(() => {
  const skew = orangePos.value.bodySkew || 0
  const show = props.passwordLength > 0 && props.showPassword
  let t = `skewX(${skew}deg)`
  if (isSad.value) t = 'skewX(0deg)'
  else if (isTurningAway.value) t = `skewX(${skew + 3}deg) translateX(-30px)`
  else if (show) t = 'skewX(0deg)'
  return { transform: t }
})

const yellowStyle = computed(() => {
  const skew = yellowPos.value.bodySkew || 0
  const show = props.passwordLength > 0 && props.showPassword
  let t = `skewX(${skew}deg)`
  if (isSad.value) t = 'skewX(0deg)'
  else if (isTurningAway.value) t = `skewX(${skew + 3}deg) translateX(-30px)`
  else if (show) t = 'skewX(0deg)'
  return { transform: t }
})

// ── Blinking ───────────────────────────────────────────────────

function schedulePurpleBlink() {
  if (isTurningAway.value) { blinkPurpleTimer = setTimeout(schedulePurpleBlink, 500); return }
  blinkPurpleTimer = setTimeout(() => {
    isPurpleBlinking.value = true
    blinkPurpleEndTimer = setTimeout(() => { isPurpleBlinking.value = false; schedulePurpleBlink() }, 150)
  }, Math.random() * 4000 + 3000)
}

function scheduleBlackBlink() {
  if (isTurningAway.value) { blinkBlackTimer = setTimeout(scheduleBlackBlink, 500); return }
  blinkBlackTimer = setTimeout(() => {
    isBlackBlinking.value = true
    blinkBlackEndTimer = setTimeout(() => { isBlackBlinking.value = false; scheduleBlackBlink() }, 150)
  }, Math.random() * 4000 + 3000)
}

// ── Sneaky peek (password VISIBLE) ─────────────────────────────

function schedulePeek() {
  peekScheduleTimer = setTimeout(() => {
    isPurplePeeking.value = true
    peekEndTimer = setTimeout(() => { isPurplePeeking.value = false; schedulePeek() }, 800)
  }, Math.random() * 3000 + 2000)
}

// ── Watchers ───────────────────────────────────────────────────

watch(() => props.isTyping, (val) => {
  if (val) {
    isLookingAtEachOther.value = true
    if (lookingTimer) clearTimeout(lookingTimer)
    lookingTimer = setTimeout(() => { isLookingAtEachOther.value = false }, 800)
  } else {
    isLookingAtEachOther.value = false
  }
})

watch([() => props.showPassword, () => props.passwordLength], ([show, len]) => {
  if (len > 0 && show) { isPurplePeeking.value = false; schedulePeek() }
  else { isPurplePeeking.value = false; if (peekScheduleTimer) clearTimeout(peekScheduleTimer); if (peekEndTimer) clearTimeout(peekEndTimer) }
})

watch(() => props.isLoginFailed, (failed) => {
  if (failed) {
    isSad.value = true
    if (sadTimer) clearTimeout(sadTimer)
    sadTimer = setTimeout(() => { isSad.value = false; emit('failedShown') }, 2200)
  }
})

// ── Lifecycle ──────────────────────────────────────────────────

function cleanup() {
  [blinkPurpleTimer, blinkPurpleEndTimer, blinkBlackTimer, blinkBlackEndTimer,
    lookingTimer, peekScheduleTimer, peekEndTimer, sadTimer
  ].forEach(t => { if (t) clearTimeout(t) })
}

onMounted(() => {
  document.addEventListener('mousemove', onMouseMove, { passive: true })
  schedulePurpleBlink()
  scheduleBlackBlink()
})

onUnmounted(() => {
  document.removeEventListener('mousemove', onMouseMove)
  cleanup()
})
</script>

<style lang="scss" scoped>
.chars-container {
  position: relative;
  width: 550px;
  height: 400px;
}

.char {
  position: absolute;
  bottom: 0;
  transition: all 0.7s cubic-bezier(0.34, 1.56, 0.64, 1);
  transform-origin: bottom center;

}

.char-purple {
  left: 70px; width: 180px;
  background: #6C3FF5;
  border-radius: 10px 10px 0 0;
  z-index: 1;
}
.char-black {
  left: 240px; width: 120px; height: 310px;
  background: #2D2D2D;
  border-radius: 8px 8px 0 0;
  z-index: 2;
}
.char-orange {
  left: 0; width: 240px; height: 200px;
  background: #FF9B6B;
  border-radius: 120px 120px 0 0;
  z-index: 3;
}
.char-yellow {
  left: 310px; width: 140px; height: 230px;
  background: #E8D754;
  border-radius: 70px 70px 0 0;
  z-index: 4;
}

// ── Eyes ──────────────────────────────────────────────────────

.char-eyes {
  position: absolute; display: flex; gap: 32px;
  transition: all 0.7s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.char-purple .char-eyes { gap: 30px; }
.char-black .char-eyes { gap: 24px; }

.eyeball {
  width: 18px; height: 18px;
  border-radius: 50%;
  background: white;
  display: flex; align-items: center; justify-content: center;
  overflow: hidden;
  transition: height 0.15s ease;
  &.blinking { height: 2px; }
}
.char-black .eyeball { width: 16px; height: 16px; }

.pupil-inner {
  width: 7px; height: 7px;
  border-radius: 50%;
  background: #2D2D2D;
  transition: transform 0.1s ease-out;
}
.char-black .pupil-inner { width: 6px; height: 6px; }

// ── Pupils only (orange & yellow) ──────────────────────────────

.char-pupils {
  position: absolute; display: flex; gap: 32px; align-items: center;
  transition: all 0.2s ease-out;
}
.char-orange .char-pupils { gap: 32px; }
.char-yellow .char-pupils { gap: 24px; }

.pupil-dot {
  width: 12px; height: 12px;
  border-radius: 50%;
  background: #2D2D2D;
  transition: transform 0.1s ease-out;
}

// ── Yellow mouth ───────────────────────────────────────────────

.char-mouth {
  position: absolute;
  width: 80px; height: 4px;
  background: #2D2D2D;
  border-radius: 2px;
  transition: all 0.3s ease;

  &.frown {
    height: 0; background: transparent;
    border-top: 4px solid #2D2D2D;
    border-radius: 50%;
    width: 24px;
  }
  &.smirk {
    width: 60px; height: 8px;
    border-radius: 0 0 40px 40px;
  }
}

// ── Responsive ─────────────────────────────────────────────────

@media (max-width: 640px) {
  .chars-container { width: 320px; height: 250px; }
  .char-purple { left: 40px; width: 100px; }
  .char-black { left: 140px; width: 70px; height: 190px; }
  .char-orange { left: 0; width: 140px; height: 120px; border-radius: 70px 70px 0 0; }
  .char-yellow { left: 190px; width: 80px; height: 140px; border-radius: 40px 40px 0 0; }
  .eyeball { width: 14px; height: 14px; }
  .pupil-inner { width: 5px; height: 5px; }
  .char-black .eyeball { width: 12px; height: 12px; }
  .char-black .pupil-inner { width: 4px; height: 4px; }
  .pupil-dot { width: 8px; height: 8px; }
  .char-mouth { width: 50px; }
  .char-mouth.frown { width: 18px; }

}
</style>
