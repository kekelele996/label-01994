package com.music.controller;

import com.music.annotation.Log;
import com.music.common.PageResult;
import com.music.common.Result;
import com.music.dto.AlbumDTO;
import com.music.entity.Album;
import com.music.service.AlbumService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AlbumController {
    
    private final AlbumService albumService;
    
    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }
    
    @GetMapping("/albums")
    public Result<PageResult<Album>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(albumService.getPage(page, size, keyword));
    }
    
    @GetMapping("/albums/all")
    public Result<List<Album>> getAll() {
        return Result.success(albumService.getAll());
    }
    
    @GetMapping("/albums/{id}")
    public Result<Album> getById(@PathVariable Long id) {
        return Result.success(albumService.getById(id));
    }
    
    @PostMapping("/admin/albums")
    @Log(module = "专辑管理", action = "新增专辑")
    public Result<Void> create(@Valid @RequestBody AlbumDTO dto) {
        albumService.create(dto);
        return Result.success();
    }
    
    @PutMapping("/admin/albums/{id}")
    @Log(module = "专辑管理", action = "更新专辑")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AlbumDTO dto) {
        albumService.update(id, dto);
        return Result.success();
    }
    
    @DeleteMapping("/admin/albums/{id}")
    @Log(module = "专辑管理", action = "删除专辑")
    public Result<Void> delete(@PathVariable Long id) {
        albumService.delete(id);
        return Result.success();
    }
}
