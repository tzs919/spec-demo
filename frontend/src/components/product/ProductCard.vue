<template>
  <base-card
    :hover="true"
    class="product-card"
    @click="handleClick"
  >
    <div class="product-image-container">
      <v-img
        :src="product.imageUrl || placeholderImage"
        :alt="product.name"
        height="200"
        cover
        class="product-image"
      >
        <template #placeholder>
          <div class="d-flex align-center justify-center fill-height">
            <v-progress-circular
              indeterminate
              color="primary"
            />
          </div>
        </template>

        <template #error>
          <div class="d-flex align-center justify-center fill-height bg-grey-lighten-2">
            <v-icon
              icon="mdi-image-off"
              size="48"
              color="grey"
            />
          </div>
        </template>
      </v-img>

      <div class="stock-badge">
        <v-chip
          :color="stockStatusColor"
          :variant="stockStatusVariant"
          size="small"
          class="ma-2"
        >
          <v-icon
            :icon="stockStatusIcon"
            start
            size="small"
          />
          {{ stockStatusText }}
        </v-chip>
      </div>
    </div>

    <v-card-text class="pa-4">
      <div class="text-h6 font-weight-bold text-truncate mb-2">
        {{ product.name }}
      </div>

      <div class="text-body-2 text-medium-emphasis mb-2">
        {{ product.category }}
      </div>

      <div class="d-flex align-center justify-space-between">
        <div class="text-h5 font-weight-bold text-primary">
          ¥{{ formatPrice(product.price) }}
        </div>

        <base-button
          size="small"
          variant="outlined"
          color="primary"
          @click.stop="viewDetails"
        >
          查看详情
        </base-button>
      </div>
    </v-card-text>
  </base-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import type { ProductListItem } from '@/types'
import { BaseCard, BaseButton } from '@/components/base'

interface Props {
  product: ProductListItem
}

const props = defineProps<Props>()

const router = useRouter()

const placeholderImage = '/images/product-placeholder.jpg'

const stockStatusColor = computed(() => {
  return props.product.stockStatus === 'IN_STOCK' ? 'success' : 'warning'
})

const stockStatusVariant = computed(() => {
  return props.product.stockStatus === 'IN_STOCK' ? 'tonal' : 'outlined'
})

const stockStatusIcon = computed(() => {
  return props.product.stockStatus === 'IN_STOCK' ? 'mdi-check-circle' : 'mdi-alert-circle'
})

const stockStatusText = computed(() => {
  return props.product.stockStatus === 'IN_STOCK' ? '有库存' : '缺货'
})

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(price)
}

const handleClick = () => {
  viewDetails()
}

const viewDetails = () => {
  router.push({
    name: 'product-detail',
    params: { id: props.product.id }
  })
}
</script>

<style scoped>
.product-card {
  cursor: pointer;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.product-image-container {
  position: relative;
  overflow: hidden;
}

.product-image {
  transition: transform 0.3s ease;
}

.product-card:hover .product-image {
  transform: scale(1.05);
}

.stock-badge {
  position: absolute;
  top: 0;
  right: 0;
  z-index: 1;
}

.product-card .v-card-text {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

@media (max-width: 600px) {
  .product-image-container {
    height: 160px;
  }

  .text-h6 {
    font-size: 1rem !important;
  }

  .text-h5 {
    font-size: 1.125rem !important;
  }
}
</style>