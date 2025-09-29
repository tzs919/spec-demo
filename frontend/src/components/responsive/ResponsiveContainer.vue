<template>
  <v-container
    :fluid="containerFluid"
    :class="containerClasses"
  >
    <slot
      :breakpoints="breakpoints"
      :is-mobile="isMobile"
      :is-tablet="isTablet"
      :is-desktop="isDesktop"
      :grid-cols="gridCols"
      :card-cols="cardCols"
      :filter-cols="filterCols"
      :content-cols="contentCols"
    />
  </v-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useBreakpoints } from '@/composables/useBreakpoints'

interface Props {
  maxWidth?: string
  padding?: 'none' | 'small' | 'medium' | 'large'
  fluid?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  maxWidth: '1280px',
  padding: 'medium',
  fluid: false
})

const {
  breakpoints,
  isMobile,
  isTablet,
  isDesktop,
  gridCols,
  cardCols,
  filterCols,
  contentCols,
  containerFluid: autoFluid
} = useBreakpoints()

const containerFluid = computed(() => {
  return props.fluid || autoFluid.value
})

const containerClasses = computed(() => ({
  'responsive-container': true,
  [`responsive-container--padding-${props.padding}`]: props.padding,
  'responsive-container--fluid': containerFluid.value,
  'responsive-container--mobile': isMobile.value,
  'responsive-container--tablet': isTablet.value,
  'responsive-container--desktop': isDesktop.value
}))
</script>

<style scoped>
.responsive-container {
  transition: all 0.3s ease;
}

.responsive-container:not(.responsive-container--fluid) {
  max-width: v-bind('props.maxWidth');
}

.responsive-container--padding-none {
  padding: 0;
}

.responsive-container--padding-small {
  padding: 8px;
}

.responsive-container--padding-medium {
  padding: 16px;
}

.responsive-container--padding-large {
  padding: 24px;
}

.responsive-container--mobile {
  padding-left: 8px;
  padding-right: 8px;
}

.responsive-container--tablet {
  padding-left: 16px;
  padding-right: 16px;
}

.responsive-container--desktop {
  padding-left: 24px;
  padding-right: 24px;
}

@media (max-width: 600px) {
  .responsive-container {
    padding-left: 8px !important;
    padding-right: 8px !important;
  }
}

@media (min-width: 600px) and (max-width: 960px) {
  .responsive-container {
    padding-left: 16px !important;
    padding-right: 16px !important;
  }
}

@media (min-width: 960px) {
  .responsive-container {
    padding-left: 24px !important;
    padding-right: 24px !important;
  }
}
</style>