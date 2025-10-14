package com.example.productdisplay.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileUploadService {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadService.class);

    // 支持的图片类型
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg",
            "image/jpg",
            "image/png"
    );

    // 最大文件大小（2MB）
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    @Value("${upload.path:uploads}")
    private String uploadPath;

    @Value("${upload.url-prefix:http://localhost:8080/uploads}")
    private String urlPrefix;

    /**
     * 上传产品图片
     *
     * @param file 图片文件
     * @return 图片访问URL
     * @throws IOException 上传失败时抛出异常
     */
    public String uploadProductImage(MultipartFile file) throws IOException {
        logger.debug("开始上传产品图片: {}", file.getOriginalFilename());

        // 验证文件
        validateImageFile(file);

        // 生成唯一文件名
        String fileName = generateUniqueFileName(file.getOriginalFilename());

        // 确保上传目录存在
        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
            logger.info("创建上传目录: {}", uploadDir.toAbsolutePath());
        }

        // 保存文件
        Path targetPath = uploadDir.resolve(fileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        logger.info("文件保存成功: {}", targetPath.toAbsolutePath());

        // 返回访问URL
        String imageUrl = urlPrefix + "/" + fileName;
        logger.debug("图片访问URL: {}", imageUrl);

        return imageUrl;
    }

    /**
     * 删除产品图片
     *
     * @param imageUrl 图片URL
     * @return 是否删除成功
     */
    public boolean deleteProductImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return false;
        }

        try {
            // 从URL中提取文件名
            String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
            Path filePath = Paths.get(uploadPath, fileName);

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                logger.info("删除图片文件: {}", filePath.toAbsolutePath());
                return true;
            } else {
                logger.warn("图片文件不存在: {}", filePath.toAbsolutePath());
                return false;
            }
        } catch (Exception e) {
            logger.error("删除图片失败: {}", imageUrl, e);
            return false;
        }
    }

    /**
     * 验证图片文件
     *
     * @param file 待验证的文件
     * @throws IllegalArgumentException 验证失败时抛出异常
     */
    private void validateImageFile(MultipartFile file) {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的图片");
        }

        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    String.format("文件大小超过限制(最大%dMB)", MAX_FILE_SIZE / (1024 * 1024))
            );
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型，仅支持JPG和PNG格式");
        }

        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            String extension = getFileExtension(originalFilename).toLowerCase();
            if (!Arrays.asList("jpg", "jpeg", "png").contains(extension)) {
                throw new IllegalArgumentException("文件扩展名无效，仅支持.jpg, .jpeg, .png");
            }
        }
    }

    /**
     * 生成唯一文件名
     *
     * @param originalFilename 原始文件名
     * @return 唯一文件名
     */
    private String generateUniqueFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String uniqueId = UUID.randomUUID().toString();
        return String.format("product_%s_%d.%s",
                uniqueId,
                System.currentTimeMillis(),
                extension
        );
    }

    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 扩展名（不含点号）
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "jpg"; // 默认扩展名
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 获取上传目录路径
     *
     * @return 上传目录路径
     */
    public String getUploadPath() {
        return uploadPath;
    }

    /**
     * 获取URL前缀
     *
     * @return URL前缀
     */
    public String getUrlPrefix() {
        return urlPrefix;
    }
}