package com.example.api.upload.controller;

import com.example.common.upload.handler.UploadProgressHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

@RestController
@RequestMapping("/api")
@Tag(name = "文件上传接口")
public class FileUploadController {

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Upload-ID") String uploadId) throws IOException {

        // 1. 获取文件信息
        long fileSize = file.getSize();
        byte[] buffer = new byte[1024 * 1024]; // 1MB缓冲区

        // 2. 创建目标文件
        Path uploadDir = Paths.get("C:/Users/hjl/Desktop/111");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        Path filePath = uploadDir.resolve(Objects.requireNonNull(file.getOriginalFilename()));

        // 3. 带进度监控的写入
        try (InputStream is = file.getInputStream();
             OutputStream os = Files.newOutputStream(filePath)) {

            long totalRead = 0;
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
                totalRead += bytesRead;

                // 计算并推送进度
                int progress = (int) ((totalRead * 100) / fileSize);
                UploadProgressHandler.sendProgress(uploadId, progress);
            }
        }
        return ResponseEntity.ok("上传完成");
    }
}