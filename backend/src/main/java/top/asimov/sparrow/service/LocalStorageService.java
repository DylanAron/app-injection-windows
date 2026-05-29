package top.asimov.sparrow.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import top.asimov.sparrow.config.StorageConfig;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Slf4j
@Service
public class LocalStorageService {

    @Autowired
    private StorageConfig storageConfig;

    /**
     * Upload file to local storage and return the download URL
     */
    public String uploadFile(byte[] bytes, String fileName, String contentType) {
        return uploadFile(new java.io.ByteArrayInputStream(bytes), bytes.length, fileName, contentType);
    }

    /**
     * Upload file to local storage using stream and return the download URL
     */
    public String uploadFile(InputStream stream, long size, String fileName, String contentType) {
        try {
            Path targetDir = Path.of(storageConfig.getApkPath());
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            Path targetFile = targetDir.resolve(fileName);
            Files.copy(stream, targetFile, StandardCopyOption.REPLACE_EXISTING);

            String url = storageConfig.getDownloadUrlPrefix() + "?file=" + fileName;
            log.info("文件上传成功: {}", url);
            return url;
        } catch (IOException e) {
            log.error("上传文件到本地存储失败: {}", e.getMessage(), e);
            throw new RuntimeException("上传文件到本地存储失败: " + e.getMessage(), e);
        }
    }

    /**
     * Get file path by file name
     */
    public Path getFilePath(String fileName) {
        return Path.of(storageConfig.getApkPath()).resolve(fileName);
    }

    /**
     * Check if file exists
     */
    public boolean fileExists(String fileName) {
        return Files.exists(getFilePath(fileName));
    }

    /**
     * Delete file by file name
     */
    public boolean deleteFile(String fileName) {
        try {
            return Files.deleteIfExists(getFilePath(fileName));
        } catch (IOException e) {
            log.error("删除文件失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Get the storage directory path
     */
    public String getStoragePath() {
        return storageConfig.getApkPath();
    }
}
