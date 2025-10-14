package com.example.productdisplay.controller;

import com.example.productdisplay.service.FileUploadService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductImageUploadTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileUploadService fileUploadService;

    @Test
    public void testUploadImage_Success() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "image",
                "product.jpg",
                "image/jpeg",
                "test image content".getBytes()
        );

        when(fileUploadService.uploadProductImage(any())).thenReturn("/uploads/product.jpg");

        mockMvc.perform(multipart("/api/products/upload-image")
                        .file(image))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").value("/uploads/product.jpg"))
                .andExpect(jsonPath("$.message").value("图片上传成功"));
    }

    @Test
    public void testUploadImage_InvalidFileType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "image",
                "document.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        mockMvc.perform(multipart("/api/products/upload-image")
                        .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("不支持的文件类型"));
    }

    @Test
    public void testUploadImage_FileTooLarge() throws Exception {
        byte[] largeContent = new byte[3 * 1024 * 1024]; // 3MB
        MockMultipartFile largeFile = new MockMultipartFile(
                "image",
                "large.jpg",
                "image/jpeg",
                largeContent
        );

        mockMvc.perform(multipart("/api/products/upload-image")
                        .file(largeFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("文件大小超过限制(最大2MB)"));
    }

    @Test
    public void testUploadImage_MissingFile() throws Exception {
        mockMvc.perform(multipart("/api/products/upload-image"))
                .andExpect(status().isBadRequest());
    }
}