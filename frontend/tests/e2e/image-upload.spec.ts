import { test, expect } from '@playwright/test'
import path from 'path'
import fs from 'fs'

test.describe('Image Upload E2E', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('http://localhost:5173/products/create')
  })

  test('uploads image successfully', async ({ page }) => {
    // Create a test image file
    const testImagePath = path.join(__dirname, 'test-image.jpg')
    fs.writeFileSync(testImagePath, Buffer.from('test image content'))

    try {
      // Upload the image
      const fileInput = await page.locator('input[type="file"]')
      await fileInput.setInputFiles(testImagePath)

      // Verify preview appears
      await expect(page.locator('.image-preview')).toBeVisible()
      await expect(page.locator('.image-preview img')).toHaveAttribute('src', /^data:image/)

      // Verify upload status
      await expect(page.locator('.upload-status')).toContainText('图片已选择')

      // Submit form with image
      await page.fill('input[name="name"]', '带图片的产品')
      await page.selectOption('select[name="category"]', '电子产品')
      await page.fill('input[name="price"]', '199.99')
      await page.selectOption('select[name="stockStatus"]', 'IN_STOCK')
      await page.fill('input[name="stockQuantity"]', '50')
      await page.click('button[type="submit"]')

      // Wait for success
      await expect(page.locator('.success-message')).toBeVisible()

      // Verify product with image in list
      await page.goto('http://localhost:5173/products')
      const productCard = page.locator('.product-card').filter({ hasText: '带图片的产品' })
      await expect(productCard.locator('img')).toBeVisible()
    } finally {
      // Clean up test file
      if (fs.existsSync(testImagePath)) {
        fs.unlinkSync(testImagePath)
      }
    }
  })

  test('displays upload progress', async ({ page }) => {
    const fileInput = await page.locator('input[type="file"]')

    // Set up file with simulated upload
    await fileInput.setInputFiles({
      name: 'large-image.jpg',
      mimeType: 'image/jpeg',
      buffer: Buffer.alloc(1024 * 1024) // 1MB file
    })

    // Check for progress indicator
    await expect(page.locator('.upload-progress')).toBeVisible()
    await expect(page.locator('.upload-progress-bar')).toBeVisible()

    // Wait for upload to complete
    await expect(page.locator('.upload-complete')).toBeVisible({ timeout: 5000 })
  })

  test('supports drag and drop upload', async ({ page }) => {
    const dropZone = await page.locator('.image-drop-zone')

    // Create a data transfer
    await page.evaluate(() => {
      const dropArea = document.querySelector('.image-drop-zone') as HTMLElement
      const dt = new DataTransfer()
      const file = new File(['test content'], 'drag-test.jpg', { type: 'image/jpeg' })
      dt.items.add(file)

      const dragEvent = new DragEvent('dragenter', { dataTransfer: dt })
      dropArea.dispatchEvent(dragEvent)
    })

    // Verify drop zone is active
    await expect(dropZone).toHaveClass(/drag-over/)

    // Simulate drop
    await page.evaluate(() => {
      const dropArea = document.querySelector('.image-drop-zone') as HTMLElement
      const dt = new DataTransfer()
      const file = new File(['test content'], 'drag-test.jpg', { type: 'image/jpeg' })
      dt.items.add(file)

      const dropEvent = new DragEvent('drop', { dataTransfer: dt })
      dropArea.dispatchEvent(dropEvent)
    })

    // Verify file is uploaded
    await expect(page.locator('.image-preview')).toBeVisible()
    await expect(page.locator('.upload-status')).toContainText('drag-test.jpg')
  })

  test('allows image removal', async ({ page }) => {
    // Upload an image
    const fileInput = await page.locator('input[type="file"]')
    await fileInput.setInputFiles({
      name: 'removable.jpg',
      mimeType: 'image/jpeg',
      buffer: Buffer.from('test image')
    })

    // Verify image is uploaded
    await expect(page.locator('.image-preview')).toBeVisible()

    // Click remove button
    await page.click('.remove-image-button')

    // Verify image is removed
    await expect(page.locator('.image-preview')).not.toBeVisible()
    await expect(page.locator('.upload-status')).toContainText('未选择图片')

    // Verify file input is cleared
    const inputValue = await fileInput.inputValue()
    expect(inputValue).toBe('')
  })

  test('supports multiple image format types', async ({ page }) => {
    const fileInput = await page.locator('input[type="file"]')

    // Test JPG
    await fileInput.setInputFiles({
      name: 'test.jpg',
      mimeType: 'image/jpeg',
      buffer: Buffer.from('jpg content')
    })
    await expect(page.locator('.file-error')).not.toBeVisible()
    await expect(page.locator('.image-preview')).toBeVisible()

    // Clear and test PNG
    await page.click('.remove-image-button')
    await fileInput.setInputFiles({
      name: 'test.png',
      mimeType: 'image/png',
      buffer: Buffer.from('png content')
    })
    await expect(page.locator('.file-error')).not.toBeVisible()
    await expect(page.locator('.image-preview')).toBeVisible()

    // Clear and test unsupported format
    await page.click('.remove-image-button')
    await fileInput.setInputFiles({
      name: 'test.gif',
      mimeType: 'image/gif',
      buffer: Buffer.from('gif content')
    })
    await expect(page.locator('.file-error')).toContainText('只支持JPG和PNG格式')
  })

  test('validates image dimensions', async ({ page }) => {
    // Create image with specific dimensions
    await page.evaluate(() => {
      const canvas = document.createElement('canvas')
      canvas.width = 5000  // Too wide
      canvas.height = 5000 // Too tall
      canvas.toBlob((blob) => {
        if (blob) {
          const file = new File([blob], 'large-dimensions.jpg', { type: 'image/jpeg' })
          const dt = new DataTransfer()
          dt.items.add(file)
          const input = document.querySelector('input[type="file"]') as HTMLInputElement
          input.files = dt.files
          input.dispatchEvent(new Event('change', { bubbles: true }))
        }
      }, 'image/jpeg')
    })

    // Check for dimension error
    await expect(page.locator('.file-error')).toContainText('图片尺寸不能超过')
  })

  test('handles network errors during upload', async ({ page, context }) => {
    // Intercept upload request
    await context.route('**/api/products/upload-image', route => {
      route.abort('failed')
    })

    // Try to upload
    const fileInput = await page.locator('input[type="file"]')
    await fileInput.setInputFiles({
      name: 'network-test.jpg',
      mimeType: 'image/jpeg',
      buffer: Buffer.from('test content')
    })

    // Check error message
    await expect(page.locator('.upload-error')).toContainText('上传失败')

    // Verify retry button
    await expect(page.locator('.retry-upload-button')).toBeVisible()

    // Remove interception for retry
    await context.unroute('**/api/products/upload-image')

    // Click retry
    await page.click('.retry-upload-button')

    // Should succeed now
    await expect(page.locator('.upload-complete')).toBeVisible()
  })
})