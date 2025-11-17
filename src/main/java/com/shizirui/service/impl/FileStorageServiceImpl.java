package com.shizirui.service.impl;


import com.shizirui.exception.BusinessException;
import com.shizirui.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件存储服务实现
 */
@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;

    @Value("${file.upload.url-prefix:/uploads/}")
    private String urlPrefix;

    @Override
    public String saveImage(MultipartFile file, String subPath) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只支持图片文件");
        }

        // 验证文件大小(10MB)
        long maxSize = 10 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new BusinessException("文件大小不能超过10MB");
        }

        try {
            // 生成文件名: 时间戳_UUID_原始文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            String filename = timestamp + "_" + uuid + extension;

            // 构建完整路径
            String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String fullSubPath = subPath + "/" + datePath;
            Path directoryPath = Paths.get(uploadPath, fullSubPath);

            // 创建目录
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            // 保存文件
            Path filePath = directoryPath.resolve(filename);
            file.transferTo(filePath.toFile());

            // 返回访问URL
            String fileUrl = urlPrefix + fullSubPath + "/" + filename;
            log.info("文件保存成功: {}", fileUrl);

            return fileUrl;

        } catch (IOException e) {
            log.error("文件保存失败: {}", e.getMessage(), e);
            throw new BusinessException("文件保存失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        try {
            // 从URL转换为实际文件路径
            String actualPath = filePath.replace(urlPrefix, uploadPath);
            File file = new File(actualPath);

            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                if (deleted) {
                    log.info("文件删除成功: {}", filePath);
                } else {
                    log.warn("文件删除失败: {}", filePath);
                }
            }
        } catch (Exception e) {
            log.error("文件删除异常: {}", e.getMessage(), e);
        }
    }
}