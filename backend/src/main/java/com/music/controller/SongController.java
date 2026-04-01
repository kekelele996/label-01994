package com.music.controller;

import com.music.annotation.Log;
import com.music.common.PageResult;
import com.music.common.Result;
import com.music.dto.SongDTO;
import com.music.entity.Song;
import com.music.service.SongService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SongController {
    
    private final SongService songService;
    
    public SongController(SongService songService) {
        this.songService = songService;
    }
    
    @GetMapping("/songs")
    public Result<PageResult<Song>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long artistId,
            @RequestParam(required = false) Long albumId,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String tag) {
        return Result.success(songService.getPage(page, size, keyword, artistId, albumId, sort, tag));
    }
    
    @GetMapping("/songs/{id}")
    public Result<Song> getById(@PathVariable Long id) {
        return Result.success(songService.getById(id));
    }
    
    @GetMapping("/songs/{id}/stream")
    public ResponseEntity<Resource> stream(@PathVariable Long id) {
        Resource resource = songService.getStream(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(resource);
    }
    
    @PostMapping("/songs/{id}/play")
    public Result<Void> recordPlay(@PathVariable Long id) {
        songService.recordPlay(id);
        return Result.success();
    }
    
    @PostMapping("/admin/songs")
    @Log(module = "歌曲管理", action = "新增歌曲")
    public Result<Void> create(@Valid @RequestBody SongDTO dto) {
        songService.create(dto);
        return Result.success();
    }
    
    @PutMapping("/admin/songs/{id}")
    @Log(module = "歌曲管理", action = "更新歌曲")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody SongDTO dto) {
        songService.update(id, dto);
        return Result.success();
    }
    
    @PutMapping("/admin/songs/{id}/status")
    @Log(module = "歌曲管理", action = "更新歌曲状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        songService.updateStatus(id, status);
        return Result.success();
    }
    
    @DeleteMapping("/admin/songs/{id}")
    @Log(module = "歌曲管理", action = "删除歌曲")
    public Result<Void> delete(@PathVariable Long id) {
        songService.delete(id);
        return Result.success();
    }
}
