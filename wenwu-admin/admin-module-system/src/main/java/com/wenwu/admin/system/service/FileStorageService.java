package com.wenwu.admin.system.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    private Path rootPath;

    @PostConstruct
    public void init() {
        rootPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootPath);
            log.info("文件存储目录: {}", rootPath);
        } catch (IOException e) {
            throw new RuntimeException("无法创建文件存储目录: " + rootPath, e);
        }
    }

    /**
     * 存储文件并返回文件元信息
     */
    public FileMeta store(MultipartFile file, String module) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;

        // 目录结构: {module}/{date}/{filename}
        Path targetDir = rootPath.resolve(module).resolve(dateStr);
        try {
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(filename);
            file.transferTo(targetPath.toFile());

            FileMeta meta = new FileMeta();
            meta.setOriginalName(originalName);
            meta.setFileName(filename);
            meta.setFilePath(module + "/" + dateStr + "/" + filename);
            meta.setFileSize(file.getSize());
            meta.setContentType(file.getContentType());
            return meta;
        } catch (IOException e) {
            throw new RuntimeException("文件存储失败: " + originalName, e);
        }
    }

    /**
     * 生成缩略图（简化版：直接返回原图路径，生产环境应使用 ImageIO 缩放）
     */
    public ThumbnailMeta generateThumbnail(String filePath, int width, int height) {
        ThumbnailMeta meta = new ThumbnailMeta();
        meta.setPath(filePath); // 简化：缩略图直接引用原图
        meta.setWidth(width);
        meta.setHeight(height);
        return meta;
    }

    public void delete(String filePath) {
        try {
            Path target = rootPath.resolve(filePath).normalize();
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("文件删除失败: {}", filePath, e);
        }
    }

    public String getFullPath(String filePath) {
        return rootPath.resolve(filePath).normalize().toString();
    }

    // -- Inner classes --

    @lombok.Data
    public static class FileMeta {
        private String originalName;
        private String fileName;
        private String filePath;
        private long fileSize;
        private String contentType;
    }

    @lombok.Data
    public static class ThumbnailMeta {
        private String path;
        private int width;
        private int height;
    }
}
