package com.music.controller;

import com.music.annotation.Log;
import com.music.common.PageResult;
import com.music.common.Result;
import com.music.dto.PlaylistDTO;
import com.music.entity.Playlist;
import com.music.service.PlaylistService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {
    
    private final PlaylistService playlistService;
    
    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }
    
    @GetMapping
    public Result<PageResult<Playlist>> getPublicPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(playlistService.getPublicPage(page, size));
    }
    
    @GetMapping("/my")
    public Result<PageResult<Playlist>> getMyPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(playlistService.getMyPage(page, size));
    }
    
    @GetMapping("/{id}")
    public Result<Playlist> getById(@PathVariable Long id) {
        return Result.success(playlistService.getById(id));
    }
    
    @GetMapping("/check-song/{songId}")
    public Result<java.util.List<Long>> checkSongInPlaylists(@PathVariable Long songId) {
        return Result.success(playlistService.getPlaylistIdsContainingSong(songId));
    }
    
    @PostMapping
    @Log(module = "歌单管理", action = "创建歌单")
    public Result<Void> create(@Valid @RequestBody PlaylistDTO dto) {
        playlistService.create(dto);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    @Log(module = "歌单管理", action = "更新歌单")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PlaylistDTO dto) {
        playlistService.update(id, dto);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    @Log(module = "歌单管理", action = "删除歌单")
    public Result<Void> delete(@PathVariable Long id) {
        playlistService.delete(id);
        return Result.success();
    }
    
    @PostMapping("/{id}/songs")
    @Log(module = "歌单管理", action = "添加歌曲到歌单")
    public Result<Void> addSong(@PathVariable Long id, @RequestParam Long songId) {
        playlistService.addSong(id, songId);
        return Result.success();
    }
    
    @DeleteMapping("/{id}/songs/{songId}")
    @Log(module = "歌单管理", action = "从歌单移除歌曲")
    public Result<Void> removeSong(@PathVariable Long id, @PathVariable Long songId) {
        playlistService.removeSong(id, songId);
        return Result.success();
    }
}
