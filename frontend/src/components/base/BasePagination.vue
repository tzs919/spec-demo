<template>
  <div class="base-pagination">
    <v-row
      align="center"
      justify="space-between"
      no-gutters
      class="pa-2"
    >
      <v-col cols="auto">
        <div class="text-body-2 text-medium-emphasis">
          显示 {{ startItem }}-{{ endItem }} 条，共 {{ totalItems }} 条
        </div>
      </v-col>

      <v-col cols="auto">
        <v-row align="center" no-gutters>
          <v-col cols="auto" class="me-4">
            <v-select
              :model-value="pageSize"
              :items="pageSizeOptions"
              label="每页显示"
              variant="outlined"
              density="compact"
              hide-details
              style="width: 120px"
              @update:model-value="handlePageSizeChange"
            />
          </v-col>

          <v-col cols="auto">
            <v-pagination
              :model-value="currentPage"
              :length="totalPages"
              :total-visible="totalVisible"
              :disabled="disabled"
              density="compact"
              variant="elevated"
              @update:model-value="handlePageChange"
            />
          </v-col>
        </v-row>
      </v-col>
    </v-row>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  currentPage: number
  pageSize: number
  totalItems: number
  totalPages: number
  disabled?: boolean
  totalVisible?: number
  pageSizeOptions?: number[]
}

const props = withDefaults(defineProps<Props>(), {
  disabled: false,
  totalVisible: 7,
  pageSizeOptions: () => [10, 20, 50, 100]
})

const emit = defineEmits<{
  'update:page': [page: number]
  'update:pageSize': [pageSize: number]
}>()

const startItem = computed(() => {
  if (props.totalItems === 0) return 0
  return (props.currentPage - 1) * props.pageSize + 1
})

const endItem = computed(() => {
  const end = props.currentPage * props.pageSize
  return Math.min(end, props.totalItems)
})

const handlePageChange = (page: number) => {
  if (page !== props.currentPage && !props.disabled) {
    emit('update:page', page)
  }
}

const handlePageSizeChange = (newPageSize: number) => {
  if (newPageSize !== props.pageSize && !props.disabled) {
    emit('update:pageSize', newPageSize)
  }
}
</script>

<style scoped>
.base-pagination {
  border-top: 1px solid rgb(var(--v-border-color));
  background-color: rgb(var(--v-theme-surface));
}

@media (max-width: 768px) {
  .base-pagination .v-row {
    flex-direction: column;
    gap: 16px;
  }
}
</style>