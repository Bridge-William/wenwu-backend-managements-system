package com.wenwu.admin.system.controller;

import com.wenwu.admin.system.model.entity.ArtifactImageEntity;
import com.wenwu.admin.system.repository.ArtifactImageRepository;
import com.wenwu.admin.system.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Tag(name = "文件服务", description = "图片/文件访问")
@RestController
@RequestMapping("/api/admin/files")
@RequiredArgsConstructor
public class FileController {

    private final ArtifactImageRepository imageRepository;
    private final FileStorageService fileStorageService;

    @GetMapping("/{id}")
    @Operation(summary = "获取文件（图片）")
    public ResponseEntity<Resource> getFile(@PathVariable Long id) {
        ArtifactImageEntity image = imageRepository.findById(id)
                .orElse(null);
        if (image == null) {
            return ResponseEntity.notFound().build();
        }

        String fullPath = fileStorageService.getFullPath(image.getFilePath());
        Path filePath = Path.of(fullPath);
        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(filePath);
        String contentType = guessContentType(image.getFileName());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + image.getFileName() + "\"")
                .body(resource);
    }

    private String guessContentType(String fileName) {
        if (fileName == null) return "application/octet-stream";
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        return "application/octet-stream";
    }
}
