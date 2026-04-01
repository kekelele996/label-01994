package com.music.controller;

import com.music.common.Result;
import com.music.service.StatsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    
    private final StatsService statsService;
    
    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }
    
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(statsService.getOverview());
    }
    
    @GetMapping("/top-songs")
    public Result<Object> getTopSongs(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(statsService.getTopSongs(limit));
    }
    
    @GetMapping("/top-artists")
    public Result<Object> getTopArtists(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(statsService.getTopArtists(limit));
    }
    
    @GetMapping("/recent-users")
    public Result<Object> getRecentUsers(@RequestParam(defaultValue = "7") int days) {
        return Result.success(statsService.getRecentUsers(days));
    }
    
    @GetMapping("/play-trend")
    public Result<Object> getPlayTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(statsService.getPlayTrend(days));
    }
}
