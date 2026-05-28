package com.gamevault.controller;

import com.gamevault.dto.ApiResponse;
import com.gamevault.entity.GameArticle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import com.gamevault.repository.GameArticleRepository;

@RestController
@RequestMapping("/api")
public class FileController {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    // 允许的图片格式
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
        ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp", ".svg"
    ));

    // 内存存储已上传图片信息（生产环境应该用数据库）
    private final Map<String, ImageInfo> uploadedImages = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // 启动时扫描uploads目录，从文件名恢复图片信息
        // 避免服务器重启后内存数据丢失但文件还在的问题
        scanExistingFiles();
    }

    private void scanExistingFiles() {
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists() || !uploadDir.isDirectory()) {
            return;
        }
        File[] files = uploadDir.listFiles((dir, name) -> {
            String lower = name.toLowerCase();
            return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                   lower.endsWith(".png") || lower.endsWith(".gif") ||
                   lower.endsWith(".bmp") || lower.endsWith(".webp") ||
                   lower.endsWith(".svg");
        });
        if (files == null) return;
        for (File file : files) {
            String filename = file.getName();
            if (!uploadedImages.containsKey(filename)) {
                ImageInfo info = new ImageInfo(filename, filename, file.length());
                uploadedImages.put(filename, info);
            }
        }
    }

    @Autowired
    private GameArticleRepository articleRepository;

    public static class ImageInfo {
        private String filename;
        private String url;
        private String originalName;
        private long size;
        private long uploadedAt;

        public ImageInfo(String filename, String originalName, long size) {
            this.filename = filename;
            this.url = "/api/uploads/" + filename;
            this.originalName = originalName;
            this.size = size;
            this.uploadedAt = System.currentTimeMillis();
        }

        public String getFilename() { return filename; }
        public String getUrl() { return url; }
        public String getOriginalName() { return originalName; }
        public long getSize() { return size; }
        public long getUploadedAt() { return uploadedAt; }
    }

    @PostMapping("/upload/image")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadImage(@RequestParam("image") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("文件不能为空"));
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(ApiResponse.error("只能上传图片文件"));
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("不支持的图片格式，支持: " + String.join(", ", ALLOWED_EXTENSIONS)));
        }

        try {
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String filename = UUID.randomUUID().toString() + extension;

            Path filePath = Paths.get(uploadPath, filename);
            Files.write(filePath, file.getBytes());

            ImageInfo imageInfo = new ImageInfo(filename, originalFilename, file.getSize());
            uploadedImages.put(filename, imageInfo);

            Map<String, Object> result = new HashMap<>();
            result.put("url", imageInfo.getUrl());
            result.put("filename", filename);
            result.put("originalName", originalFilename);
            result.put("size", file.getSize());

            return ResponseEntity.ok(ApiResponse.success(result));

        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("上传失败: " + e.getMessage()));
        }
    }

    @GetMapping("/upload/images")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUploadedImages() {
        List<Map<String, Object>> images = uploadedImages.values().stream()
            .map(img -> {
                Map<String, Object> map = new HashMap<>();
                map.put("filename", img.getFilename());
                map.put("url", img.getUrl());
                map.put("originalName", img.getOriginalName());
                map.put("size", img.getSize());
                map.put("uploadedAt", img.getUploadedAt());
                return map;
            })
            .collect(Collectors.toList());
        
        // 按上传时间倒序
        Collections.reverse(images);
        
        return ResponseEntity.ok(ApiResponse.success(images));
    }

    @DeleteMapping("/upload/images/{filename}")
    public ResponseEntity<ApiResponse<String>> deleteImage(@PathVariable String filename) {
        ImageInfo imageInfo = uploadedImages.remove(filename);
        if (imageInfo == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("图片不存在"));
        }

        try {
            Path filePath = Paths.get(uploadPath, filename);
            Files.deleteIfExists(filePath);
            return ResponseEntity.ok(ApiResponse.success("删除成功"));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("删除失败: " + e.getMessage()));
        }
    }

    @GetMapping("/upload/images/used")
    public ResponseEntity<ApiResponse<Set<String>>> getUsedImageFilenames() {
        Set<String> usedFilenames = new HashSet<>();
        List<GameArticle> articles = articleRepository.findAll();
        
        for (GameArticle article : articles) {
            // 检查封面图
            if (article.getCoverImage() != null && !article.getCoverImage().isEmpty()) {
                extractFilename(article.getCoverImage(), usedFilenames);
            }
            // 检查正文中的图片
            if (article.getContent() != null && !article.getContent().isEmpty()) {
                extractFilenamesFromMarkdown(article.getContent(), usedFilenames);
            }
        }
        
        return ResponseEntity.ok(ApiResponse.success(usedFilenames));
    }
    
    private void extractFilename(String url, Set<String> set) {
        if (url == null) return;
        // 从 URL 中提取文件名，例如 /api/uploads/xxx.png -> xxx.png
        if (url.contains("/uploads/")) {
            String filename = url.substring(url.lastIndexOf("/uploads/") + "/uploads/".length());
            set.add(filename);
        }
    }
    
    private void extractFilenamesFromMarkdown(String content, Set<String> set) {
        // 从 Markdown 图片语法中提取: ![alt](url) 或 ![alt](http://.../api/uploads/filename)
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("!\\[.*?\\]\\((.*?)\\)");
        java.util.regex.Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            extractFilename(matcher.group(1), set);
        }
    }

    @GetMapping("/uploads/{filename}")
    public ResponseEntity<byte[]> getImage(@PathVariable String filename) throws IOException {
        Path filePath = Paths.get(uploadPath, filename);
        if (Files.exists(filePath)) {
            byte[] imageBytes = Files.readAllBytes(filePath);
            String contentType = Files.probeContentType(filePath);
            return ResponseEntity.ok()
                    .header("Content-Type", contentType != null ? contentType : "image/jpeg")
                    .body(imageBytes);
        }
        return ResponseEntity.notFound().build();
    }
}