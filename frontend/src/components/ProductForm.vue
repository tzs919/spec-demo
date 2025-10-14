<template>
  <v-form ref="form" v-model="valid" @submit.prevent="handleSubmit">
    <v-card>
      <v-card-title>
        <span class="text-h5">产品信息</span>
      </v-card-title>

      <v-card-text>
        <v-container>
          <v-row>
            <!-- 产品名称 -->
            <v-col cols="12" md="6">
              <v-text-field
                v-model="formData.name"
                name="name"
                label="产品名称"
                :rules="nameRules"
                :loading="checkingName"
                :error-messages="nameErrors"
                @blur="checkNameAvailability"
                counter="100"
                required
              >
                <template v-slot:append-inner>
                  <v-icon v-if="nameAvailable === true" color="success">
                    mdi-check-circle
                  </v-icon>
                  <v-icon v-else-if="nameAvailable === false" color="error">
                    mdi-close-circle
                  </v-icon>
                </template>
              </v-text-field>
            </v-col>

            <!-- 产品分类 -->
            <v-col cols="12" md="6">
              <v-select
                v-model="formData.category"
                name="category"
                :items="categories"
                label="产品分类"
                :rules="categoryRules"
                required
              ></v-select>
            </v-col>

            <!-- 产品价格 -->
            <v-col cols="12" md="6">
              <v-text-field
                v-model.number="formData.price"
                name="price"
                label="产品价格"
                type="number"
                step="0.01"
                min="0.01"
                :rules="priceRules"
                prefix="¥"
                required
              >
                <template v-slot:message="{ message }">
                  <span class="price-error" v-if="message">{{ message }}</span>
                </template>
              </v-text-field>
            </v-col>

            <!-- 库存状态 -->
            <v-col cols="12" md="6">
              <v-select
                v-model="formData.stockStatus"
                name="stockStatus"
                :items="stockStatusOptions"
                label="库存状态"
                :rules="stockStatusRules"
                required
              ></v-select>
            </v-col>

            <!-- 库存数量 -->
            <v-col cols="12" md="6">
              <v-text-field
                v-model.number="formData.stockQuantity"
                name="stockQuantity"
                label="库存数量"
                type="number"
                min="0"
                :rules="stockQuantityRules"
                required
              ></v-text-field>
            </v-col>

            <!-- 供应商信息 -->
            <v-col cols="12" md="6">
              <v-text-field
                v-model="formData.supplierInfo"
                name="supplierInfo"
                label="供应商信息"
                counter="500"
              ></v-text-field>
            </v-col>

            <!-- 产品描述 -->
            <v-col cols="12">
              <v-textarea
                v-model="formData.description"
                name="description"
                label="产品描述"
                rows="3"
                counter="1000"
              ></v-textarea>
            </v-col>

            <!-- 产品规格 -->
            <v-col cols="12">
              <v-textarea
                v-model="formData.specifications"
                name="specifications"
                label="产品规格（JSON格式）"
                rows="3"
                counter="2000"
                :rules="specificationsRules"
                placeholder='{"brand":"品牌名","model":"型号"}'
              ></v-textarea>
            </v-col>

            <!-- 产品图片上传 -->
            <v-col cols="12">
              <v-file-input
                v-model="selectedImage"
                label="产品图片"
                accept="image/jpeg,image/jpg,image/png"
                prepend-icon="mdi-camera"
                show-size
                :rules="imageRules"
                @change="handleImageChange"
              >
                <template v-slot:message="{ message }">
                  <span class="file-error" v-if="message">{{ message }}</span>
                </template>
              </v-file-input>

              <!-- 图片预览 -->
              <v-img
                v-if="imagePreview"
                :src="imagePreview"
                class="mt-2 image-preview"
                max-height="200"
                contain
              >
                <template v-slot:placeholder>
                  <v-row class="fill-height ma-0" align="center" justify="center">
                    <v-progress-circular indeterminate color="grey lighten-5" />
                  </v-row>
                </template>
              </v-img>
            </v-col>
          </v-row>
        </v-container>

        <!-- 错误消息 -->
        <v-alert
          v-if="errorMessage"
          type="error"
          class="mt-4 error-message"
          dismissible
          @click:close="errorMessage = ''"
        >
          {{ errorMessage }}
        </v-alert>
      </v-card-text>

      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn
          color="grey"
          text
          type="reset"
          @click="resetForm"
        >
          重置
        </v-btn>
        <v-btn
          color="primary"
          type="submit"
          :loading="loading"
          :disabled="!valid || nameAvailable === false"
        >
          创建产品
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-form>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { useProductsStore } from '@/stores/products'
import type { VForm } from 'vuetify/components'

interface ProductFormData {
  name: string
  category: string
  price: number | null
  description: string
  specifications: string
  stockStatus: string
  stockQuantity: number | null
  supplierInfo: string
}

const emit = defineEmits<{
  submit: [data: ProductFormData & { image?: File }]
  cancel: []
}>()

const productsStore = useProductsStore()

const form = ref<VForm>()
const valid = ref(false)
const loading = ref(false)
const errorMessage = ref('')
const checkingName = ref(false)
const nameAvailable = ref<boolean | null>(null)
const nameErrors = ref<string[]>([])
const selectedImage = ref<File | null>(null)
const imagePreview = ref<string>('')

const formData = reactive<ProductFormData>({
  name: '',
  category: '',
  price: null,
  description: '',
  specifications: '',
  stockStatus: 'IN_STOCK',
  stockQuantity: null,
  supplierInfo: ''
})

// 分类选项（实际应从后端获取）
const categories = ref([
  '电子产品',
  '服装',
  '食品',
  '图书',
  '家居用品',
  '运动器材',
  '其他'
])

const stockStatusOptions = [
  { title: '有货', value: 'IN_STOCK' },
  { title: '缺货', value: 'OUT_OF_STOCK' }
]

// 验证规则
const nameRules = [
  (v: string) => !!v || '产品名称不能为空',
  (v: string) => (v && v.length <= 100) || '产品名称不能超过100个字符'
]

const categoryRules = [
  (v: string) => !!v || '请选择产品分类'
]

const priceRules = [
  (v: number) => v !== null || '产品价格不能为空',
  (v: number) => v > 0 || '价格必须大于0',
  (v: number) => {
    const str = String(v)
    const parts = str.split('.')
    if (parts.length > 1 && parts[1].length > 2) {
      return '价格最多2位小数'
    }
    return true
  }
]

const stockStatusRules = [
  (v: string) => !!v || '请选择库存状态'
]

const stockQuantityRules = [
  (v: number) => v !== null || '库存数量不能为空',
  (v: number) => v >= 0 || '库存数量不能为负数'
]

const specificationsRules = [
  (v: string) => {
    if (!v) return true // 可选字段
    try {
      JSON.parse(v)
      return true
    } catch {
      return '规格必须是有效的JSON格式'
    }
  }
]

const imageRules = [
  (v: File | null) => {
    if (!v) return true // 可选
    if (v.size > 2 * 1024 * 1024) {
      return '文件大小不能超过2MB'
    }
    const validTypes = ['image/jpeg', 'image/jpg', 'image/png']
    if (!validTypes.includes(v.type)) {
      return '只支持JPG和PNG格式'
    }
    return true
  }
]

// 检查产品名称是否可用
let nameCheckTimer: ReturnType<typeof setTimeout> | null = null
const checkNameAvailability = async () => {
  if (!formData.name || formData.name.length === 0) {
    nameAvailable.value = null
    return
  }

  // 防抖处理
  if (nameCheckTimer) {
    clearTimeout(nameCheckTimer)
  }

  nameCheckTimer = setTimeout(async () => {
    checkingName.value = true
    nameErrors.value = []

    try {
      const result = await productsStore.validateProductName(formData.name)
      nameAvailable.value = result.available
      if (!result.available) {
        nameErrors.value = ['产品名称已存在']
      }
    } catch (error) {
      console.error('验证产品名称失败:', error)
      nameAvailable.value = null
    } finally {
      checkingName.value = false
    }
  }, 500)
}

// 处理图片选择
const handleImageChange = (file: File | null) => {
  if (!file) {
    imagePreview.value = ''
    return
  }

  // 验证文件
  const validTypes = ['image/jpeg', 'image/jpg', 'image/png']
  if (!validTypes.includes(file.type)) {
    errorMessage.value = '只支持JPG和PNG格式'
    selectedImage.value = null
    return
  }

  if (file.size > 2 * 1024 * 1024) {
    errorMessage.value = '文件大小不能超过2MB'
    selectedImage.value = null
    return
  }

  // 创建预览
  const reader = new FileReader()
  reader.onload = (e) => {
    imagePreview.value = e.target?.result as string
  }
  reader.readAsDataURL(file)
}

// 提交表单
const handleSubmit = async () => {
  const { valid } = await form.value!.validate()

  if (!valid) {
    errorMessage.value = '请填写所有必填字段'
    return
  }

  if (nameAvailable.value === false) {
    errorMessage.value = '产品名称已存在，请使用其他名称'
    return
  }

  loading.value = true
  errorMessage.value = ''

  const submitData = {
    ...formData,
    image: selectedImage.value || undefined
  }

  emit('submit', submitData)
  loading.value = false
}

// 重置表单
const resetForm = () => {
  form.value?.reset()
  formData.name = ''
  formData.category = ''
  formData.price = null
  formData.description = ''
  formData.specifications = ''
  formData.stockStatus = 'IN_STOCK'
  formData.stockQuantity = null
  formData.supplierInfo = ''
  selectedImage.value = null
  imagePreview.value = ''
  nameAvailable.value = null
  nameErrors.value = []
  errorMessage.value = ''
}

// 监听名称变化
watch(() => formData.name, () => {
  nameAvailable.value = null
  nameErrors.value = []
})

// 暴露方法给父组件
defineExpose({
  resetForm,
  formData
})
</script>

<style scoped>
.image-preview {
  border: 1px solid #e0e0e0;
  border-radius: 4px;
}

.price-error,
.file-error {
  color: #f44336;
  font-size: 12px;
}

.error-message {
  margin-top: 16px;
}
</style>