<template>
  <v-container>
    <v-row>
      <v-col cols="12">
        <h1 class="text-h4 mb-4">创建新产品</h1>
      </v-col>
    </v-row>

    <v-row>
      <v-col cols="12" lg="8" xl="6">
        <ProductForm
          ref="productForm"
          @submit="handleCreateProduct"
          @cancel="handleCancel"
        />
      </v-col>
    </v-row>

    <!-- 成功提示 -->
    <v-snackbar
      v-model="showSuccessMessage"
      color="success"
      :timeout="3000"
    >
      <div class="success-message">产品创建成功！</div>
      <template v-slot:actions>
        <v-btn
          variant="text"
          @click="showSuccessMessage = false"
        >
          关闭
        </v-btn>
      </template>
    </v-snackbar>

    <!-- 错误提示 -->
    <v-snackbar
      v-model="showError"
      color="error"
      :timeout="5000"
    >
      <div class="error-message">{{ errorMessage }}</div>
      <template v-slot:actions>
        <v-btn
          variant="text"
          @click="showError = false"
        >
          关闭
        </v-btn>
      </template>
    </v-snackbar>

    <!-- 加载中覆盖层 -->
    <v-overlay
      v-model="loading"
      persistent
      class="align-center justify-center"
    >
      <v-progress-circular
        indeterminate
        size="64"
        color="primary"
      />
      <div class="text-center mt-4">正在创建产品...</div>
    </v-overlay>

    <!-- 取消按钮 -->
    <v-row class="mt-4">
      <v-col cols="12">
        <v-btn
          variant="text"
          class="cancel-button"
          @click="handleCancel"
        >
          <v-icon start>mdi-arrow-left</v-icon>
          返回产品列表
        </v-btn>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useProductsStore } from '@/stores/products'
import { useToastStore } from '@/stores/toast'
import ProductForm from '@/components/ProductForm.vue'

const router = useRouter()
const productsStore = useProductsStore()
const toastStore = useToastStore()

const productForm = ref()
const loading = ref(false)
const showSuccessMessage = ref(false)
const showError = ref(false)
const errorMessage = ref('')
const nameAvailable = ref<boolean | null>(null)

// 处理产品创建
const handleCreateProduct = async (formData: any) => {
  loading.value = true
  errorMessage.value = ''
  showError.value = false

  try {
    // 准备请求数据
    const productData = {
      name: formData.name,
      category: formData.category,
      price: formData.price,
      description: formData.description || '',
      specifications: formData.specifications || '',
      stockStatus: formData.stockStatus,
      stockQuantity: formData.stockQuantity,
      supplierInfo: formData.supplierInfo || ''
    }

    // 创建产品
    const createdProduct = await productsStore.createProduct(productData, formData.image)

    // 显示成功消息
    showSuccessMessage.value = true
    toastStore.showSuccess('产品创建成功！')

    // 重置表单
    handleSuccess()

    // 延迟后跳转到产品列表
    setTimeout(() => {
      router.push('/products')
    }, 2000)

  } catch (error: any) {
    console.error('创建产品失败:', error)

    if (error.response?.status === 409) {
      errorMessage.value = '产品名称已存在'
    } else if (error.response?.data?.message) {
      errorMessage.value = error.response.data.message
    } else if (error.message) {
      errorMessage.value = error.message
    } else {
      errorMessage.value = '创建产品失败，请稍后重试'
    }

    showError.value = true
    toastStore.showError(errorMessage.value)
  } finally {
    loading.value = false
  }
}

// 处理成功
const handleSuccess = () => {
  productForm.value?.resetForm()
  nameAvailable.value = null
}

// 处理取消
const handleCancel = () => {
  router.push('/products')
}
</script>

<style scoped>
.cancel-button {
  text-transform: none;
}

.success-message,
.error-message {
  font-size: 14px;
}
</style>