package com.music.service;

import com.music.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileService {
    
    @Value("${upload.path}")
    private String uploadPath;
    
    @Value("${upload.music-path}")
    private String musicPath;
    
    @Value("${upload.image-path}")
    private String imagePath;
    
    @Value("${upload.allowed-music-types}")
    private String allowedMusicTypes;
    
    @Value("${upload.allowed-image-types}")
    private String allowedImageTypes;
    
    public String uploadMusic(MultipartFile file) {
        return upload(file, musicPath, getAllowedTypes(allowedMusicTypes));
    }
    
    public String uploadImage(MultipartFile file) {
        return upload(file, imagePath, getAllowedTypes(allowedImageTypes));
    }
    
    private String upload(MultipartFile file, String subPath, List<String> allowedTypes) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException("文件名不能为空");
        }
        
        String extension = getExtension(originalFilename);
        if (!allowedTypes.contains(extension.toLowerCase())) {
            throw new BusinessException("不支持的文件类型: " + extension);
        }
        
        String newFilename = UUID.randomUUID().toString() + "." + extension;
        // 移除 subPath 的前导斜杠，避免 resolve() 将其视为绝对路径
        String normalizedSubPath = subPath.startsWith("/") ? subPath.substring(1) : subPath;
        Path uploadRoot = Paths.get(uploadPath).toAbsolutePath().normalize();
        Path targetPath = uploadRoot.resolve(normalizedSubPath).resolve(newFilename).normalize();
        
        // 安全校验：确保目标路径仍在上传根目录内，防止路径遍历攻击
        if (!targetPath.startsWith(uploadRoot)) {
            throw new BusinessException("非法的文件路径");
        }
        
        try {
            Files.createDirectories(targetPath.getParent());
            Files.copy(file.getInputStream(), targetPath);
            // 返回相对路径，不带前导斜杠
            return normalizedSubPath + "/" + newFilename;
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }
    
    private String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex == -1) {
            return "";
        }
        return filename.substring(dotIndex + 1);
    }
    
    private List<String> getAllowedTypes(String types) {
        return Arrays.asList(types.split(","));
    }
}
