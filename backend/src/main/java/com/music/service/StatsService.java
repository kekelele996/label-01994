package com.music.service;

import com.music.mapper.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class StatsService {
    
    private final UserMapper userMapper;
    private final SongMapper songMapper;
    private final ArtistMapper artistMapper;
    private final AlbumMapper albumMapper;
    private final PlaylistMapper playlistMapper;
    private final PlayHistoryMapper playHistoryMapper;
    
    public StatsService(UserMapper userMapper, SongMapper songMapper, 
                        ArtistMapper artistMapper, AlbumMapper albumMapper,
                        PlaylistMapper playlistMapper, PlayHistoryMapper playHistoryMapper) {
        this.userMapper = userMapper;
        this.songMapper = songMapper;
        this.artistMapper = artistMapper;
        this.albumMapper = albumMapper;
        this.playlistMapper = playlistMapper;
        this.playHistoryMapper = playHistoryMapper;
    }
    
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalUsers", userMapper.selectCount(null));
        result.put("totalSongs", songMapper.selectCount(null));
        result.put("totalArtists", artistMapper.selectCount(null));
        result.put("totalAlbums", albumMapper.selectCount(null));
        result.put("totalPlaylists", playlistMapper.selectCount(null));
        result.put("totalPlays", songMapper.getTotalPlayCount());
        return result;
    }
    
    public List<Map<String, Object>> getTopSongs(int limit) {
        return songMapper.getTopSongs(limit);
    }
    
    public List<Map<String, Object>> getTopArtists(int limit) {
        return artistMapper.getTopArtists(limit);
    }
    
    public List<Map<String, Object>> getRecentUsers(int days) {
        return userMapper.getRecentUsers(days);
    }
    
    public List<Map<String, Object>> getPlayTrend(int days) {
        List<Map<String, Object>> dbData = playHistoryMapper.getPlayTrend(days);
        
        // 创建日期到播放量的映射
        Map<String, Long> dateCountMap = new HashMap<>();
        for (Map<String, Object> item : dbData) {
            String date = item.get("date").toString();
            Long count = ((Number) item.get("count")).longValue();
            dateCountMap.put(date, count);
        }
        
        // 生成完整的日期列表（包含当天）
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days - 1);
        
        for (LocalDate date = startDate; !date.isAfter(today); date = date.plusDays(1)) {
            String dateStr = date.toString();
            Map<String, Object> item = new HashMap<>();
            item.put("date", dateStr);
            item.put("count", dateCountMap.getOrDefault(dateStr, 0L));
            result.add(item);
        }
        
        return result;
    }
}
