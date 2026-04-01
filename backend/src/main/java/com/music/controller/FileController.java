package com.music.controller;

import com.music.annotation.Log;
import com.music.common.Result;
import com.music.service.FileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class FileController {
    
    private final FileService fileService;
    
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    
    @PostMapping("/image")
    @Log(module = "文件上传", action = "上传图片")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        String path = fileService.uploadImage(file);
        Map<String, String> result = new HashMap<>();
        // 统一返回格式：/files/images/xxx.jpg
        result.put("url", "/files/" + path);
        return Result.success(result);
    }
    
    @PostMapping("/music")
    @Log(module = "文件上传", action = "上传音乐")
    public Result<Map<String, String>> uploadMusic(@RequestParam("file") MultipartFile file) {
        String path = fileService.uploadMusic(file);
        Map<String, String> result = new HashMap<>();
        // 统一返回格式：/files/music/xxx.mp3（与图片保持一致）
        result.put("url", "/files/" + path);
        return Result.success(result);
    }
}
