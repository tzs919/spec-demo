<template>
  <v-text-field
    :class="inputClasses"
    :model-value="modelValue"
    :label="label"
    :placeholder="placeholder"
    :type="type"
    :disabled="disabled"
    :readonly="readonly"
    :error-messages="errorMessages"
    :rules="rules"
    :clearable="clearable"
    :variant="variant"
    :density="density"
    :prepend-inner-icon="prependIcon"
    :append-inner-icon="appendIcon"
    v-bind="$attrs"
    @update:model-value="updateValue"
    @focus="handleFocus"
    @blur="handleBlur"
    @click:clear="handleClear"
  >
    <template v-if="$slots.prepend" #prepend>
      <slot name="prepend" />
    </template>

    <template v-if="$slots.append" #append>
      <slot name="append" />
    </template>

    <template v-if="$slots.details" #details>
      <slot name="details" />
    </template>
  </v-text-field>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  modelValue?: string | number
  label?: string
  placeholder?: string
  type?: string
  disabled?: boolean
  readonly?: boolean
  errorMessages?: string | string[]
  rules?: Array<(value: any) => boolean | string>
  clearable?: boolean
  variant?: 'filled' | 'outlined' | 'underlined' | 'plain' | 'solo' | 'solo-inverted' | 'solo-filled'
  density?: 'default' | 'comfortable' | 'compact'
  prependIcon?: string
  appendIcon?: string
  required?: boolean
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  type: 'text',
  disabled: false,
  readonly: false,
  clearable: false,
  variant: 'outlined',
  density: 'default',
  required: false,
  loading: false
})

const emit = defineEmits<{
  'update:modelValue': [value: string | number]
  focus: [event: FocusEvent]
  blur: [event: FocusEvent]
  clear: []
}>()

const inputClasses = computed(() => ({
  'base-input': true,
  'base-input--required': props.required,
  'base-input--loading': props.loading
}))

const updateValue = (value: string | number) => {
  emit('update:modelValue', value)
}

const handleFocus = (event: FocusEvent) => {
  emit('focus', event)
}

const handleBlur = (event: FocusEvent) => {
  emit('blur', event)
}

const handleClear = () => {
  emit('clear')
  emit('update:modelValue', '')
}
</script>

<style scoped>
.base-input {
  transition: all 0.3s ease;
}

.base-input--required :deep(.v-label) {
  color: rgb(var(--v-theme-error));
}

.base-input--loading {
  opacity: 0.7;
  pointer-events: none;
}

.base-input :deep(.v-field__overlay) {
  transition: all 0.3s ease;
}

.base-input:hover :deep(.v-field__overlay) {
  opacity: 0.08;
}
</style>