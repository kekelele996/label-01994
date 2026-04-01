package com.music.controller;

import com.music.annotation.Log;
import com.music.common.PageResult;
import com.music.common.Result;
import com.music.entity.Song;
import com.music.service.FavoriteService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    private final FavoriteService favoriteService;
    
    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }
    
    @GetMapping
    public Result<PageResult<Song>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(favoriteService.getPage(page, size));
    }
    
    @PostMapping("/{songId}")
    @Log(module = "收藏管理", action = "收藏歌曲")
    public Result<Void> add(@PathVariable Long songId) {
        favoriteService.add(songId);
        return Result.success();
    }
    
    @DeleteMapping("/{songId}")
    @Log(module = "收藏管理", action = "取消收藏")
    public Result<Void> remove(@PathVariable Long songId) {
        favoriteService.remove(songId);
        return Result.success();
    }
}
