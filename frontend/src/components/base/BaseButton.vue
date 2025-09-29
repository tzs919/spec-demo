<template>
  <v-btn
    :class="buttonClasses"
    :disabled="disabled || loading"
    :size="size"
    :variant="variant"
    :color="color"
    :rounded="rounded"
    :block="block"
    v-bind="$attrs"
    @click="handleClick"
  >
    <template v-if="loading">
      <v-progress-circular
        :size="progressSize"
        indeterminate
        class="me-2"
      />
    </template>

    <template v-if="prependIcon && !loading">
      <v-icon
        :icon="prependIcon"
        :size="iconSize"
        class="me-2"
      />
    </template>

    <slot />

    <template v-if="appendIcon">
      <v-icon
        :icon="appendIcon"
        :size="iconSize"
        class="ms-2"
      />
    </template>
  </v-btn>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  size?: 'x-small' | 'small' | 'default' | 'large' | 'x-large'
  variant?: 'elevated' | 'flat' | 'tonal' | 'outlined' | 'text' | 'plain'
  color?: string
  rounded?: boolean | string
  block?: boolean
  disabled?: boolean
  loading?: boolean
  prependIcon?: string
  appendIcon?: string
  type?: 'button' | 'submit' | 'reset'
}

const props = withDefaults(defineProps<Props>(), {
  size: 'default',
  variant: 'elevated',
  color: 'primary',
  rounded: true,
  block: false,
  disabled: false,
  loading: false,
  type: 'button'
})

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()

const buttonClasses = computed(() => ({
  'base-button': true,
  'base-button--loading': props.loading
}))

const progressSize = computed(() => {
  switch (props.size) {
    case 'x-small': return 12
    case 'small': return 16
    case 'large': return 20
    case 'x-large': return 24
    default: return 18
  }
})

const iconSize = computed(() => {
  switch (props.size) {
    case 'x-small': return 'small'
    case 'small': return 'small'
    case 'large': return 'default'
    case 'x-large': return 'large'
    default: return 'small'
  }
})

const handleClick = (event: MouseEvent) => {
  if (!props.disabled && !props.loading) {
    emit('click', event)
  }
}
</script>

<style scoped>
.base-button {
  transition: all 0.3s ease;
}

.base-button--loading {
  position: relative;
}

.base-button:not(.base-button--loading):hover {
  transform: translateY(-1px);
}

.base-button:not(.base-button--loading):active {
  transform: translateY(0);
}
</style>