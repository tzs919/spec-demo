<template>
  <div
    :class="loadingClasses"
    v-bind="$attrs"
  >
    <template v-if="type === 'circular'">
      <v-progress-circular
        :size="size"
        :width="width"
        :color="color"
        :indeterminate="indeterminate"
        :model-value="modelValue"
      />
    </template>

    <template v-else-if="type === 'linear'">
      <v-progress-linear
        :height="height"
        :color="color"
        :indeterminate="indeterminate"
        :model-value="modelValue"
        :striped="striped"
        :rounded="rounded"
      />
    </template>

    <template v-else-if="type === 'skeleton'">
      <v-skeleton-loader
        :type="skeletonType"
        :loading="loading"
        :elevation="elevation"
      >
        <slot />
      </v-skeleton-loader>
    </template>

    <template v-else>
      <div class="loading-spinner">
        <v-progress-circular
          :size="size"
          :color="color"
          indeterminate
        />
        <div
          v-if="text"
          class="loading-text mt-4"
        >
          {{ text }}
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  type?: 'circular' | 'linear' | 'skeleton' | 'overlay'
  size?: number | string
  width?: number | string
  height?: number | string
  color?: string
  indeterminate?: boolean
  modelValue?: number
  text?: string
  loading?: boolean
  overlay?: boolean
  skeletonType?: string
  striped?: boolean
  rounded?: boolean | string
  elevation?: number | string
}

const props = withDefaults(defineProps<Props>(), {
  type: 'circular',
  size: 40,
  width: 4,
  height: 4,
  color: 'primary',
  indeterminate: true,
  loading: true,
  overlay: false,
  skeletonType: 'card',
  striped: false,
  rounded: false,
  elevation: 0
})

const loadingClasses = computed(() => ({
  'base-loading': true,
  [`base-loading--${props.type}`]: props.type,
  'base-loading--overlay': props.overlay,
  'base-loading--text': props.text
}))
</script>

<style scoped>
.base-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100px;
}

.base-loading--overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.8);
  z-index: 1000;
}

.base-loading--linear {
  min-height: auto;
  width: 100%;
}

.base-loading--skeleton {
  min-height: auto;
}

.loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.loading-text {
  color: rgb(var(--v-theme-on-surface));
  font-size: 0.875rem;
  text-align: center;
}

.base-loading--text {
  min-height: 120px;
}
</style>