import { computed } from 'vue'
import { useDisplay } from 'vuetify'
import type { ResponsiveBreakpoints } from '@/types'

export function useBreakpoints() {
  const { xs, sm, md, lg, xl, mobile, tablet, desktop } = useDisplay()

  const breakpoints = computed((): ResponsiveBreakpoints => ({
    xs: xs.value,
    sm: sm.value,
    md: md.value,
    lg: lg.value,
    xl: xl.value
  }))

  const isMobile = computed(() => mobile.value)
  const isTablet = computed(() => tablet.value)
  const isDesktop = computed(() => desktop.value)

  const gridCols = computed(() => {
    if (xs.value) return { cols: 12, sm: 12, md: 12, lg: 12, xl: 12 }
    if (sm.value) return { cols: 12, sm: 6, md: 6, lg: 4, xl: 3 }
    if (md.value) return { cols: 12, sm: 6, md: 4, lg: 3, xl: 3 }
    return { cols: 12, sm: 6, md: 4, lg: 3, xl: 3 }
  })

  const cardCols = computed(() => {
    if (xs.value) return { cols: 12 }
    if (sm.value) return { cols: 12, sm: 6 }
    if (md.value) return { cols: 12, sm: 6, md: 4 }
    return { cols: 12, sm: 6, md: 4, lg: 3 }
  })

  const filterCols = computed(() => {
    if (isMobile.value) return { cols: 12 }
    if (isTablet.value) return { cols: 12, md: 4 }
    return { cols: 12, md: 3, lg: 3 }
  })

  const contentCols = computed(() => {
    if (isMobile.value) return { cols: 12 }
    if (isTablet.value) return { cols: 12, md: 8 }
    return { cols: 12, md: 9, lg: 9 }
  })

  const containerFluid = computed(() => isMobile.value)

  const buttonSize = computed(() => {
    if (xs.value) return 'small'
    if (sm.value) return 'default'
    return 'default'
  })

  const chipSize = computed(() => {
    if (xs.value) return 'x-small'
    if (sm.value) return 'small'
    return 'small'
  })

  const iconSize = computed(() => {
    if (xs.value) return 'small'
    if (sm.value) return 'default'
    return 'default'
  })

  const density = computed(() => {
    if (xs.value) return 'compact'
    if (sm.value) return 'comfortable'
    return 'default'
  })

  return {
    breakpoints,
    isMobile,
    isTablet,
    isDesktop,
    gridCols,
    cardCols,
    filterCols,
    contentCols,
    containerFluid,
    buttonSize,
    chipSize,
    iconSize,
    density
  }
}