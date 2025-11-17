package com.shizirui.service;


import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务接口
 */
public interface FileStorageService {

    /**
     * 保存图片
     * @param file 图片文件
     * @param subPath 子路径(如: plates/京A12345)
     * @return 图片访问URL
     */
    String saveImage(MultipartFile file, String subPath) throws Exception;

    /**
     * 删除文件
     * @param filePath 文件路径
     */
    void deleteFile(String filePath);
}