<template>
  <responsive-container>
    <div class="product-detail-view">
      <!-- Breadcrumbs -->
      <v-breadcrumbs
        :items="breadcrumbItems"
        class="pa-0 mb-4"
      >
        <template #divider>
          <v-icon>mdi-chevron-right</v-icon>
        </template>
        <template #item="{ item }">
          <v-breadcrumbs-item
            :disabled="item.disabled"
            :href="item.href"
            @click.prevent="item.onClick"
          >
            {{ item.title }}
          </v-breadcrumbs-item>
        </template>
      </v-breadcrumbs>

      <!-- Back Button -->
      <div class="back-button mb-4">
        <base-button
          variant="text"
          color="primary"
          @click="goBack"
        >
          <v-icon start>mdi-arrow-left</v-icon>
          返回产品列表
        </base-button>
      </div>

      <!-- Product Detail Component -->
      <product-detail
        :product="product"
        :loading="loading"
        :error="error"
        @add-to-cart="handleAddToCart"
        @share="handleShare"
        @retry="handleRetry"
      />

      <!-- Related Products Section -->
      <section
        v-if="relatedProducts.length > 0 && !loading"
        class="related-products mt-8"
      >
        <div class="text-center mb-6">
          <h2 class="text-h4 font-weight-bold mb-3">
            相关产品
          </h2>
          <p class="text-body-1 text-medium-emphasis">
            您可能感兴趣的其他产品
          </p>
        </div>

        <v-row>
          <v-col
            v-for="relatedProduct in relatedProducts"
            :key="relatedProduct.id"
            cols="12"
            sm="6"
            md="3"
          >
            <product-card
              :product="relatedProduct"
              @click="goToProduct(relatedProduct.id)"
            />
          </v-col>
        </v-row>

        <div class="text-center mt-6">
          <base-button
            variant="outlined"
            color="primary"
            @click="viewAllProducts"
          >
            查看更多产品
          </base-button>
        </div>
      </section>

      <!-- Share Dialog -->
      <v-dialog
        v-model="shareDialog"
        max-width="500"
      >
        <v-card>
          <v-card-title class="text-h5">
            分享产品
          </v-card-title>
          <v-card-text>
            <div class="share-content">
              <div class="text-body-1 mb-4">
                分享 "{{ product?.name }}" 给您的朋友
              </div>

              <div class="share-url mb-4">
                <v-text-field
                  :model-value="shareUrl"
                  label="产品链接"
                  readonly
                  variant="outlined"
                  density="compact"
                  append-inner-icon="mdi-content-copy"
                  @click:append-inner="copyToClipboard"
                />
              </div>

              <div class="share-buttons">
                <v-row>
                  <v-col cols="6">
                    <base-button
                      block
                      variant="outlined"
                      color="primary"
                      @click="shareToWeChat"
                    >
                      <v-icon start>mdi-wechat</v-icon>
                      微信
                    </base-button>
                  </v-col>
                  <v-col cols="6">
                    <base-button
                      block
                      variant="outlined"
                      color="info"
                      @click="shareToWeibo"
                    >
                      <v-icon start>mdi-sina-weibo</v-icon>
                      微博
                    </base-button>
                  </v-col>
                </v-row>
              </div>
            </div>
          </v-card-text>
          <v-card-actions>
            <v-spacer />
            <base-button
              color="primary"
              @click="shareDialog = false"
            >
              关闭
            </base-button>
          </v-card-actions>
        </v-card>
      </v-dialog>
    </div>
  </responsive-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useProductsStore, useToastStore, useAppStore } from '@/stores'
import type { Product, ProductListItem } from '@/types'
import { BaseButton } from '@/components/base'
import { ResponsiveContainer } from '@/components/responsive'
import { ProductDetail, ProductCard } from '@/components/product'

const router = useRouter()
const route = useRoute()
const productsStore = useProductsStore()
const toastStore = useToastStore()
const appStore = useAppStore()

// Local state
const shareDialog = ref(false)
const relatedProducts = ref<ProductListItem[]>([])

// Store state
const product = computed(() => productsStore.currentProduct)
const loading = computed(() => productsStore.loading)
const error = computed(() => productsStore.error)

// Computed
const productId = computed(() => {
  const id = route.params.id
  return typeof id === 'string' ? parseInt(id) : null
})

const shareUrl = computed(() => {
  return window.location.href
})

const breadcrumbItems = computed(() => [
  {
    title: '首页',
    href: '/',
    disabled: false,
    onClick: () => router.push('/')
  },
  {
    title: '产品列表',
    href: '/products',
    disabled: false,
    onClick: () => router.push('/products')
  },
  {
    title: product.value?.name || '产品详情',
    disabled: true,
    onClick: () => {}
  }
])

// Event handlers
const handleAddToCart = (productData: Product) => {
  // TODO: Implement add to cart functionality
  toastStore.success('已添加到购物车', `${productData.name} 已成功添加到购物车`)
}

const handleShare = (productData: Product) => {
  shareDialog.value = true
}

const handleRetry = () => {
  if (productId.value) {
    loadProduct(productId.value)
  }
}

const goBack = () => {
  // Try to go back in history, otherwise go to products page
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    router.push('/products')
  }
}

const goToProduct = (id: number) => {
  router.push(`/products/${id}`)
}

const viewAllProducts = () => {
  if (product.value?.category) {
    router.push({
      path: '/products',
      query: { category: product.value.category }
    })
  } else {
    router.push('/products')
  }
}

// Share functions
const copyToClipboard = async () => {
  try {
    await navigator.clipboard.writeText(shareUrl.value)
    toastStore.success('复制成功', '产品链接已复制到剪贴板')
  } catch (err) {
    toastStore.error('复制失败', '无法复制链接到剪贴板')
  }
}

const shareToWeChat = () => {
  // TODO: Implement WeChat sharing
  toastStore.info('分享到微信', '请使用微信扫一扫功能分享此页面')
  shareDialog.value = false
}

const shareToWeibo = () => {
  // TODO: Implement Weibo sharing
  const url = encodeURIComponent(shareUrl.value)
  const title = encodeURIComponent(`${product.value?.name} - 产品展示系统`)
  const weiboUrl = `https://service.weibo.com/share/share.php?url=${url}&title=${title}`
  window.open(weiboUrl, '_blank', 'width=600,height=400')
  shareDialog.value = false
}

// Data loading
const loadProduct = async (id: number) => {
  try {
    await productsStore.fetchProductById(id)

    if (product.value) {
      // Update page title
      appStore.setTitle(`${product.value.name} - 产品详情`)

      // Load related products
      await loadRelatedProducts(product.value)
    }
  } catch (err) {
    toastStore.error('加载失败', '无法加载产品详情，请检查网络连接或产品是否存在')
  }
}

const loadRelatedProducts = async (currentProduct: Product) => {
  try {
    // Load products from the same category
    const response = await productsStore.fetchProducts({
      category: currentProduct.category,
      size: 8
    })

    // Filter out current product and take first 4
    relatedProducts.value = productsStore.products
      .filter(p => p.id !== currentProduct.id)
      .slice(0, 4)
  } catch (err) {
    console.error('Failed to load related products:', err)
    // Don't show error for related products as it's not critical
  }
}

// Lifecycle
onMounted(() => {
  if (productId.value) {
    loadProduct(productId.value)
  } else {
    toastStore.error('无效的产品ID', '请提供有效的产品ID')
    router.push('/products')
  }
})

// Watch for route changes
watch(
  () => route.params.id,
  (newId) => {
    if (newId && typeof newId === 'string') {
      const id = parseInt(newId)
      if (!isNaN(id)) {
        loadProduct(id)
      }
    }
  }
)

// Cleanup when leaving
watch(
  () => route.path,
  (newPath) => {
    if (!newPath.includes('/products/')) {
      // Reset page title when leaving product detail
      appStore.setTitle('产品展示系统')
    }
  }
)
</script>

<style scoped>
.product-detail-view {
  min-height: 80vh;
}

.back-button {
  border-bottom: 1px solid rgb(var(--v-border-color));
  padding-bottom: 16px;
}

.related-products {
  border-top: 1px solid rgb(var(--v-border-color));
  padding-top: 48px;
}

.share-content .share-url {
  background: rgb(var(--v-theme-surface-variant));
  border-radius: 8px;
  padding: 16px;
}

.share-buttons {
  margin-top: 16px;
}

@media (max-width: 768px) {
  .related-products {
    padding-top: 32px;
  }

  .related-products .text-h4 {
    font-size: 1.25rem !important;
  }
}
</style>