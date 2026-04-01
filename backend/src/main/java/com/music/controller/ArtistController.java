package com.music.controller;

import com.music.annotation.Log;
import com.music.common.PageResult;
import com.music.common.Result;
import com.music.dto.ArtistDTO;
import com.music.entity.Artist;
import com.music.service.ArtistService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ArtistController {
    
    private final ArtistService artistService;
    
    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }
    
    @GetMapping("/artists")
    public Result<PageResult<Artist>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(artistService.getPage(page, size, keyword));
    }
    
    @GetMapping("/artists/all")
    public Result<List<Artist>> getAll() {
        return Result.success(artistService.getAll());
    }
    
    @GetMapping("/artists/{id}")
    public Result<Artist> getById(@PathVariable Long id) {
        return Result.success(artistService.getById(id));
    }
    
    @PostMapping("/admin/artists")
    @Log(module = "歌手管理", action = "新增歌手")
    public Result<Void> create(@Valid @RequestBody ArtistDTO dto) {
        artistService.create(dto);
        return Result.success();
    }
    
    @PutMapping("/admin/artists/{id}")
    @Log(module = "歌手管理", action = "更新歌手")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ArtistDTO dto) {
        artistService.update(id, dto);
        return Result.success();
    }
    
    @DeleteMapping("/admin/artists/{id}")
    @Log(module = "歌手管理", action = "删除歌手")
    public Result<Void> delete(@PathVariable Long id) {
        artistService.delete(id);
        return Result.success();
    }
}
