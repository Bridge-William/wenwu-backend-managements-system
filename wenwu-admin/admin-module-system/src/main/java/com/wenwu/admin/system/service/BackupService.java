package com.wenwu.admin.system.service;

import com.wenwu.admin.common.aop.OperationLog;
import com.wenwu.admin.common.context.CurrentUserHolder;
import com.wenwu.admin.common.enums.OperationType;
import com.wenwu.admin.common.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class BackupService {

    @Value("${spring.datasource.username:root}")
    private String dbUser;

    @Value("${spring.datasource.password:root123}")
    private String dbPass;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    private String dbName;
    private Path backupDir;

    @PostConstruct
    public void init() {
        // 从 JDBC URL 解析数据库名
        if (dbUrl != null && dbUrl.contains("/")) {
            String part = dbUrl.substring(dbUrl.lastIndexOf("/") + 1);
            if (part.contains("?")) part = part.substring(0, part.indexOf("?"));
            dbName = part;
        } else {
            dbName = "wenwu_admin";
        }
        backupDir = Paths.get(uploadDir).resolve("backups");
        try {
            Files.createDirectories(backupDir);
        } catch (IOException e) {
            log.error("创建备份目录失败", e);
        }
        log.info("备份服务初始化: db={}, dir={}", dbName, backupDir);
    }

    public List<Map<String, Object>> listBackups() {
        List<Map<String, Object>> list = new ArrayList<>();
        File[] files = backupDir.toFile().listFiles((d, n) -> n.endsWith(".sql"));
        if (files == null) return list;
        for (File f : files) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("fileName", f.getName());
            m.put("fileSize", f.length());
            m.put("lastModified", new java.util.Date(f.lastModified()));
            list.add(m);
        }
        list.sort((a, b) -> ((Comparable) b.get("lastModified"))
                .compareTo(a.get("lastModified")));
        return list;
    }

    @OperationLog(value = "手动备份", type = OperationType.BACKUP)
    public Map<String, Object> createBackup() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "backup_" + dbName + "_" + timestamp + ".sql";
        Path filePath = backupDir.resolve(fileName);

        try {
            // 使用 mysqldump
            ProcessBuilder pb = new ProcessBuilder(
                    "mysqldump",
                    "-u" + dbUser,
                    "-p" + dbPass,
                    "--set-charset",
                    "--routines",
                    "--single-transaction",
                    dbName
            );
            pb.redirectOutput(filePath.toFile());
            pb.redirectErrorStream(true);

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                try (InputStream is = process.getInputStream()) {
                    String err = new String(is.readAllBytes());
                    log.error("备份失败: {}", err);
                }
                throw new BizException("数据库备份失败，退出码: " + exitCode);
            }

            // 计算 SHA-256
            String checksum = sha256(filePath);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("fileName", fileName);
            result.put("fileSize", Files.size(filePath));
            result.put("checksum", checksum);
            result.put("createdAt", LocalDateTime.now().toString());
            log.info("备份完成: {}, 大小={}, SHA256={}",
                    fileName, Files.size(filePath), checksum);
            return result;
        } catch (IOException | InterruptedException e) {
            throw new BizException("备份失败: " + e.getMessage());
        }
    }

    @OperationLog(value = "恢复数据", type = OperationType.RESTORE)
    public void restore(String fileName) {
        Path filePath = backupDir.resolve(fileName);
        if (!Files.exists(filePath)) {
            throw new BizException("备份文件不存在: " + fileName);
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "mysql",
                    "-u" + dbUser,
                    "-p" + dbPass,
                    dbName
            );
            pb.redirectInput(filePath.toFile());
            pb.redirectErrorStream(true);

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                try (InputStream is = process.getInputStream()) {
                    String err = new String(is.readAllBytes());
                    log.error("恢复失败: {}", err);
                }
                throw new BizException("数据库恢复失败，退出码: " + exitCode);
            }
            log.info("数据恢复完成: {}", fileName);
        } catch (IOException | InterruptedException e) {
            throw new BizException("恢复失败: " + e.getMessage());
        }
    }

    private String sha256(Path filePath) throws IOException {
        MessageDigest md;
        try { md = MessageDigest.getInstance("SHA-256"); }
        catch (Exception e) { throw new RuntimeException(e); }
        byte[] data = Files.readAllBytes(filePath);
        byte[] hash = md.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
