import { test, expect } from '@playwright/test'

test.describe('Product Creation E2E', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('http://localhost:5173')
  })

  test('complete product creation flow', async ({ page }) => {
    // Navigate to create product page
    await page.click('text=创建产品')
    await expect(page).toHaveURL(/.*\/products\/create/)

    // Fill in product form
    await page.fill('input[name="name"]', 'E2E测试产品')
    await page.selectOption('select[name="category"]', '电子产品')
    await page.fill('input[name="price"]', '299.99')
    await page.fill('textarea[name="description"]', 'E2E测试产品描述')
    await page.selectOption('select[name="stockStatus"]', 'IN_STOCK')
    await page.fill('input[name="stockQuantity"]', '100')
    await page.fill('textarea[name="specifications"]', '{"brand":"测试品牌","model":"E2E-001"}')
    await page.fill('input[name="supplierInfo"]', 'E2E测试供应商')

    // Upload image
    const fileInput = await page.locator('input[type="file"]')
    await fileInput.setInputFiles({
      name: 'test-product.jpg',
      mimeType: 'image/jpeg',
      buffer: Buffer.from('test image content')
    })

    // Submit form
    await page.click('button[type="submit"]')

    // Wait for success message
    await expect(page.locator('.success-message')).toContainText('产品创建成功')

    // Verify redirect to products list
    await page.waitForURL(/.*\/products$/)

    // Verify new product appears in list
    await expect(page.locator('text=E2E测试产品')).toBeVisible()
  })

  test('validates required fields', async ({ page }) => {
    await page.goto('http://localhost:5173/products/create')

    // Try to submit empty form
    await page.click('button[type="submit"]')

    // Check validation messages
    await expect(page.locator('.error-message')).toContainText('请填写所有必填字段')
    await expect(page.locator('input[name="name"]')).toHaveClass(/error/)
    await expect(page.locator('select[name="category"]')).toHaveClass(/error/)
    await expect(page.locator('input[name="price"]')).toHaveClass(/error/)
  })

  test('validates product name uniqueness', async ({ page }) => {
    await page.goto('http://localhost:5173/products/create')

    // Create first product
    await page.fill('input[name="name"]', '唯一产品名称')
    await page.selectOption('select[name="category"]', '电子产品')
    await page.fill('input[name="price"]', '99.99')
    await page.selectOption('select[name="stockStatus"]', 'IN_STOCK')
    await page.fill('input[name="stockQuantity"]', '10')
    await page.click('button[type="submit"]')

    await expect(page.locator('.success-message')).toBeVisible()

    // Try to create product with same name
    await page.goto('http://localhost:5173/products/create')
    await page.fill('input[name="name"]', '唯一产品名称')

    // Wait for async validation
    await page.waitForTimeout(500)

    await expect(page.locator('.name-validation-message')).toContainText('产品名称已存在')

    // Submit button should be disabled
    await expect(page.locator('button[type="submit"]')).toBeDisabled()
  })

  test('validates price format', async ({ page }) => {
    await page.goto('http://localhost:5173/products/create')

    // Test negative price
    await page.fill('input[name="price"]', '-10')
    await page.click('body') // Trigger blur
    await expect(page.locator('.price-error')).toContainText('价格必须大于0')

    // Test excessive decimal places
    await page.fill('input[name="price"]', '99.999')
    await page.click('body')
    await expect(page.locator('.price-error')).toContainText('价格最多2位小数')

    // Test valid price
    await page.fill('input[name="price"]', '99.99')
    await page.click('body')
    await expect(page.locator('.price-error')).not.toBeVisible()
  })

  test('validates image upload', async ({ page }) => {
    await page.goto('http://localhost:5173/products/create')

    const fileInput = await page.locator('input[type="file"]')

    // Test invalid file type
    await fileInput.setInputFiles({
      name: 'document.pdf',
      mimeType: 'application/pdf',
      buffer: Buffer.from('pdf content')
    })
    await expect(page.locator('.file-error')).toContainText('只支持JPG和PNG格式')

    // Test file size limit
    const largeBuffer = Buffer.alloc(3 * 1024 * 1024) // 3MB
    await fileInput.setInputFiles({
      name: 'large.jpg',
      mimeType: 'image/jpeg',
      buffer: largeBuffer
    })
    await expect(page.locator('.file-error')).toContainText('文件大小不能超过2MB')

    // Test valid image
    await fileInput.setInputFiles({
      name: 'valid.jpg',
      mimeType: 'image/jpeg',
      buffer: Buffer.from('valid image')
    })
    await expect(page.locator('.file-error')).not.toBeVisible()
    await expect(page.locator('.image-preview')).toBeVisible()
  })

  test('cancel product creation', async ({ page }) => {
    await page.goto('http://localhost:5173/products/create')

    // Fill some data
    await page.fill('input[name="name"]', '取消测试产品')
    await page.fill('input[name="price"]', '199.99')

    // Click cancel
    await page.click('button.cancel-button')

    // Verify redirect without saving
    await expect(page).toHaveURL(/.*\/products$/)

    // Verify product was not created
    await expect(page.locator('text=取消测试产品')).not.toBeVisible()
  })

  test('handles server errors gracefully', async ({ page, context }) => {
    // Intercept API calls to simulate error
    await context.route('**/api/products', route => {
      route.fulfill({
        status: 500,
        contentType: 'application/json',
        body: JSON.stringify({ error: '服务器内部错误' })
      })
    })

    await page.goto('http://localhost:5173/products/create')

    // Fill and submit form
    await page.fill('input[name="name"]', '错误测试产品')
    await page.selectOption('select[name="category"]', '电子产品')
    await page.fill('input[name="price"]', '99.99')
    await page.selectOption('select[name="stockStatus"]', 'IN_STOCK')
    await page.fill('input[name="stockQuantity"]', '10')
    await page.click('button[type="submit"]')

    // Check error message
    await expect(page.locator('.error-message')).toContainText('服务器内部错误')
  })
})