<template>
  <div class="product-detail">
    <!-- 加载状态 -->
    <template v-if="loading">
      <v-row>
        <v-col cols="12" md="6">
          <v-skeleton-loader
            type="image"
            height="400"
          />
        </v-col>
        <v-col cols="12" md="6">
          <v-skeleton-loader
            type="article, actions"
            height="400"
          />
        </v-col>
      </v-row>
    </template>

    <!-- 产品详情内容 -->
    <template v-else-if="product">
      <v-row>
        <!-- 产品图片 -->
        <v-col cols="12" md="6">
          <base-card
            class="product-image-card"
            padding="none"
          >
            <v-img
              :src="product.imageUrl || placeholderImage"
              :alt="product.name"
              height="400"
              cover
              class="product-detail-image"
            >
              <template #placeholder>
                <div class="d-flex align-center justify-center fill-height">
                  <v-progress-circular
                    indeterminate
                    color="primary"
                    size="64"
                  />
                </div>
              </template>

              <template #error>
                <div class="d-flex align-center justify-center fill-height bg-grey-lighten-2">
                  <v-icon
                    icon="mdi-image-off"
                    size="120"
                    color="grey"
                  />
                </div>
              </template>
            </v-img>
          </base-card>
        </v-col>

        <!-- 产品信息 -->
        <v-col cols="12" md="6">
          <div class="product-info">
            <!-- 标题和分类 -->
            <div class="mb-4">
              <h1 class="text-h4 font-weight-bold mb-2">
                {{ product.name }}
              </h1>
              <v-chip
                :color="categoryColor"
                variant="tonal"
                size="small"
                class="mb-2"
              >
                {{ product.category }}
              </v-chip>
            </div>

            <!-- 价格和库存状态 -->
            <div class="price-section mb-4">
              <div class="d-flex align-center justify-space-between mb-3">
                <div class="text-h3 font-weight-bold text-primary">
                  ¥{{ formatPrice(product.price) }}
                </div>
                <v-chip
                  :color="stockStatusColor"
                  :variant="stockStatusVariant"
                  size="large"
                >
                  <v-icon
                    :icon="stockStatusIcon"
                    start
                  />
                  {{ stockStatusText }}
                </v-chip>
              </div>

              <div class="text-body-1 text-medium-emphasis">
                库存数量: {{ product.stockQuantity }} 件
              </div>
            </div>

            <!-- 产品描述 -->
            <div
              v-if="product.description"
              class="description-section mb-4"
            >
              <h3 class="text-h6 font-weight-bold mb-2">
                产品描述
              </h3>
              <div class="text-body-1">
                {{ product.description }}
              </div>
            </div>

            <!-- 产品规格 -->
            <div
              v-if="product.specifications && Object.keys(product.specifications).length > 0"
              class="specifications-section mb-4"
            >
              <h3 class="text-h6 font-weight-bold mb-3">
                产品规格
              </h3>
              <v-table density="compact">
                <tbody>
                  <tr
                    v-for="(value, key) in product.specifications"
                    :key="key"
                  >
                    <td class="font-weight-medium text-capitalize">
                      {{ formatSpecKey(key) }}
                    </td>
                    <td>{{ value }}</td>
                  </tr>
                </tbody>
              </v-table>
            </div>

            <!-- 供应商信息 -->
            <div
              v-if="product.supplierInfo"
              class="supplier-section mb-4"
            >
              <h3 class="text-h6 font-weight-bold mb-2">
                供应商信息
              </h3>
              <div class="text-body-1">
                {{ product.supplierInfo }}
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="actions-section">
              <v-row>
                <v-col cols="12" sm="6">
                  <base-button
                    block
                    size="large"
                    color="primary"
                    :disabled="product.stockStatus === 'OUT_OF_STOCK'"
                    @click="handleAddToCart"
                  >
                    <v-icon start>mdi-cart-plus</v-icon>
                    加入购物车
                  </base-button>
                </v-col>
                <v-col cols="12" sm="6">
                  <base-button
                    block
                    size="large"
                    variant="outlined"
                    color="primary"
                    @click="handleShare"
                  >
                    <v-icon start>mdi-share</v-icon>
                    分享商品
                  </base-button>
                </v-col>
              </v-row>
            </div>

            <!-- 元数据 -->
            <div class="metadata-section mt-4 pt-4 border-t">
              <div class="text-body-2 text-medium-emphasis">
                <div>创建时间: {{ formatDate(product.createdAt) }}</div>
                <div>更新时间: {{ formatDate(product.updatedAt) }}</div>
              </div>
            </div>
          </div>
        </v-col>
      </v-row>
    </template>

    <!-- 错误状态 -->
    <template v-else-if="error">
      <div class="error-state">
        <v-icon
          icon="mdi-alert-circle"
          size="120"
          color="error"
          class="mb-4"
        />
        <div class="text-h5 font-weight-medium text-error mb-2">
          加载失败
        </div>
        <div class="text-body-1 text-medium-emphasis mb-4">
          {{ error }}
        </div>
        <base-button
          color="primary"
          variant="outlined"
          @click="$emit('retry')"
        >
          重新加载
        </base-button>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { Product } from '@/types'
import { BaseCard, BaseButton } from '@/components/base'

interface Props {
  product?: Product | null
  loading?: boolean
  error?: string | null
}

const props = withDefaults(defineProps<Props>(), {
  product: null,
  loading: false,
  error: null
})

const emit = defineEmits<{
  'add-to-cart': [product: Product]
  'share': [product: Product]
  'retry': []
}>()

const placeholderImage = '/images/product-placeholder.jpg'

const categoryColor = computed(() => {
  const colors = ['primary', 'secondary', 'success', 'info', 'warning']
  const index = (props.product?.category.length || 0) % colors.length
  return colors[index]
})

const stockStatusColor = computed(() => {
  return props.product?.stockStatus === 'IN_STOCK' ? 'success' : 'warning'
})

const stockStatusVariant = computed(() => {
  return props.product?.stockStatus === 'IN_STOCK' ? 'tonal' : 'outlined'
})

const stockStatusIcon = computed(() => {
  return props.product?.stockStatus === 'IN_STOCK' ? 'mdi-check-circle' : 'mdi-alert-circle'
})

const stockStatusText = computed(() => {
  return props.product?.stockStatus === 'IN_STOCK' ? '现货供应' : '暂时缺货'
})

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(price)
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatSpecKey = (key: string) => {
  const keyMap: Record<string, string> = {
    brand: '品牌',
    model: '型号',
    storage: '存储',
    color: '颜色',
    warranty: '保修'
  }
  return keyMap[key] || key
}

const handleAddToCart = () => {
  if (props.product) {
    emit('add-to-cart', props.product)
  }
}

const handleShare = () => {
  if (props.product) {
    emit('share', props.product)
  }
}
</script>

<style scoped>
.product-detail {
  min-height: 500px;
}

.product-image-card {
  overflow: hidden;
}

.product-detail-image {
  transition: transform 0.3s ease;
}

.product-detail-image:hover {
  transform: scale(1.02);
}

.product-info {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
}

.price-section {
  border: 1px solid rgb(var(--v-border-color));
  border-radius: 8px;
  padding: 16px;
  background: rgb(var(--v-theme-surface-variant));
}

.specifications-section .v-table {
  border: 1px solid rgb(var(--v-border-color));
  border-radius: 8px;
}

.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  text-align: center;
  padding: 48px 24px;
}

.border-t {
  border-top: 1px solid rgb(var(--v-border-color));
}

@media (max-width: 768px) {
  .product-detail .text-h4 {
    font-size: 1.5rem !important;
  }

  .product-detail .text-h3 {
    font-size: 1.75rem !important;
  }

  .price-section {
    padding: 12px;
  }

  .actions-section .v-row {
    flex-direction: column;
    gap: 12px;
  }
}
</style>