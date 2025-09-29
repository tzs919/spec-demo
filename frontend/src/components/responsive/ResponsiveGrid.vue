<template>
  <v-row
    :class="gridClasses"
    v-bind="rowProps"
  >
    <slot
      v-for="(item, index) in items"
      :key="getItemKey(item, index)"
      :item="item"
      :index="index"
      :cols="responsiveCols"
      :breakpoints="breakpoints"
      :is-mobile="isMobile"
      :is-tablet="isTablet"
      :is-desktop="isDesktop"
    >
      <v-col
        v-bind="responsiveCols"
        :class="itemClasses"
      >
        <slot
          name="item"
          :item="item"
          :index="index"
        />
      </v-col>
    </slot>
  </v-row>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useBreakpoints } from '@/composables/useBreakpoints'

interface Props {
  items: any[]
  keyField?: string
  spacing?: 'none' | 'small' | 'medium' | 'large'
  align?: 'start' | 'center' | 'end' | 'stretch'
  justify?: 'start' | 'center' | 'end' | 'space-around' | 'space-between'
  cols?: Record<string, number>
  noGutters?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  keyField: 'id',
  spacing: 'medium',
  align: 'start',
  justify: 'start',
  cols: () => ({}),
  noGutters: false
})

const { breakpoints, isMobile, isTablet, isDesktop, cardCols } = useBreakpoints()

const responsiveCols = computed(() => {
  if (Object.keys(props.cols).length > 0) {
    return props.cols
  }
  return cardCols.value
})

const gridClasses = computed(() => ({
  'responsive-grid': true,
  [`responsive-grid--spacing-${props.spacing}`]: props.spacing && !props.noGutters,
  'responsive-grid--no-gutters': props.noGutters,
  'responsive-grid--mobile': isMobile.value,
  'responsive-grid--tablet': isTablet.value,
  'responsive-grid--desktop': isDesktop.value
}))

const itemClasses = computed(() => ({
  'responsive-grid__item': true,
  [`responsive-grid__item--spacing-${props.spacing}`]: props.spacing
}))

const rowProps = computed(() => ({
  align: props.align,
  justify: props.justify,
  noGutters: props.noGutters
}))

const getItemKey = (item: any, index: number) => {
  if (typeof item === 'object' && item !== null && props.keyField in item) {
    return item[props.keyField]
  }
  return index
}
</script>

<style scoped>
.responsive-grid {
  width: 100%;
}

.responsive-grid--spacing-none {
  margin: 0;
}

.responsive-grid--spacing-small .responsive-grid__item {
  padding: 4px;
}

.responsive-grid--spacing-medium .responsive-grid__item {
  padding: 8px;
}

.responsive-grid--spacing-large .responsive-grid__item {
  padding: 12px;
}

.responsive-grid--no-gutters {
  margin: 0;
}

.responsive-grid--no-gutters .responsive-grid__item {
  padding: 0;
}

.responsive-grid__item {
  transition: all 0.3s ease;
  height: 100%;
}

@media (max-width: 600px) {
  .responsive-grid--mobile .responsive-grid__item {
    padding: 4px;
  }
}

@media (min-width: 600px) and (max-width: 960px) {
  .responsive-grid--tablet .responsive-grid__item {
    padding: 6px;
  }
}

@media (min-width: 960px) {
  .responsive-grid--desktop .responsive-grid__item {
    padding: 8px;
  }
}
</style>