<template>
  <v-card
    :class="cardClasses"
    :elevation="elevation"
    :rounded="rounded"
    :variant="variant"
    v-bind="$attrs"
  >
    <v-card-title
      v-if="title || $slots.title"
      class="text-h6 font-weight-bold"
    >
      <slot name="title">{{ title }}</slot>
    </v-card-title>

    <v-card-subtitle
      v-if="subtitle || $slots.subtitle"
      class="text-body-2 text-medium-emphasis"
    >
      <slot name="subtitle">{{ subtitle }}</slot>
    </v-card-subtitle>

    <v-card-text
      v-if="$slots.default"
      :class="textClasses"
    >
      <slot />
    </v-card-text>

    <v-card-actions
      v-if="$slots.actions"
      :class="actionsClasses"
    >
      <slot name="actions" />
    </v-card-actions>
  </v-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  title?: string
  subtitle?: string
  elevation?: number | string
  rounded?: boolean | string
  variant?: 'elevated' | 'flat' | 'tonal' | 'outlined' | 'text' | 'plain'
  hover?: boolean
  loading?: boolean
  padding?: 'none' | 'small' | 'medium' | 'large'
  spacing?: 'compact' | 'comfortable' | 'spacious'
}

const props = withDefaults(defineProps<Props>(), {
  elevation: 2,
  rounded: true,
  variant: 'elevated',
  hover: false,
  loading: false,
  padding: 'medium',
  spacing: 'comfortable'
})

const cardClasses = computed(() => ({
  'base-card': true,
  'base-card--hover': props.hover,
  'base-card--loading': props.loading,
  [`base-card--padding-${props.padding}`]: props.padding,
  [`base-card--spacing-${props.spacing}`]: props.spacing
}))

const textClasses = computed(() => ({
  'base-card__text': true,
  [`base-card__text--padding-${props.padding}`]: props.padding
}))

const actionsClasses = computed(() => ({
  'base-card__actions': true,
  [`base-card__actions--spacing-${props.spacing}`]: props.spacing
}))
</script>

<style scoped>
.base-card {
  transition: all 0.3s ease;
}

.base-card--hover:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.base-card--loading {
  opacity: 0.7;
  pointer-events: none;
}

.base-card--padding-none .v-card-text {
  padding: 0;
}

.base-card--padding-small .v-card-text {
  padding: 8px;
}

.base-card--padding-medium .v-card-text {
  padding: 16px;
}

.base-card--padding-large .v-card-text {
  padding: 24px;
}

.base-card__text--padding-none {
  padding: 0 !important;
}

.base-card__text--padding-small {
  padding: 8px !important;
}

.base-card__text--padding-medium {
  padding: 16px !important;
}

.base-card__text--padding-large {
  padding: 24px !important;
}

.base-card__actions--spacing-compact {
  padding: 8px;
}

.base-card__actions--spacing-comfortable {
  padding: 12px;
}

.base-card__actions--spacing-spacious {
  padding: 16px;
}
</style>