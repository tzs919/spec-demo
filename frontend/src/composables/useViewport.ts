import { ref, onMounted, onUnmounted } from 'vue'

export function useViewport() {
  const width = ref(0)
  const height = ref(0)

  const updateSize = () => {
    width.value = window.innerWidth
    height.value = window.innerHeight
  }

  onMounted(() => {
    updateSize()
    window.addEventListener('resize', updateSize)
  })

  onUnmounted(() => {
    window.removeEventListener('resize', updateSize)
  })

  return {
    width,
    height
  }
}

export function useResponsiveValue<T>(
  values: {
    xs?: T
    sm?: T
    md?: T
    lg?: T
    xl?: T
    default: T
  }
) {
  const { width } = useViewport()

  const getValue = (): T => {
    if (width.value < 600 && values.xs !== undefined) return values.xs
    if (width.value < 960 && values.sm !== undefined) return values.sm
    if (width.value < 1280 && values.md !== undefined) return values.md
    if (width.value < 1920 && values.lg !== undefined) return values.lg
    if (width.value >= 1920 && values.xl !== undefined) return values.xl
    return values.default
  }

  return {
    value: getValue
  }
}