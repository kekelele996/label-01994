package com.music.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.BusinessException;
import com.music.common.PageResult;
import com.music.dto.SongDTO;
import com.music.entity.PlayHistory;
import com.music.entity.Song;
import com.music.mapper.FavoriteMapper;
import com.music.mapper.PlayHistoryMapper;
import com.music.mapper.SongMapper;
import com.music.util.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SongService {
    
    private final SongMapper songMapper;
    private final FavoriteMapper favoriteMapper;
    private final PlayHistoryMapper playHistoryMapper;
    
    @Value("${upload.path}")
    private String uploadPath;
    
    public SongService(SongMapper songMapper, FavoriteMapper favoriteMapper, 
                       PlayHistoryMapper playHistoryMapper) {
        this.songMapper = songMapper;
        this.favoriteMapper = favoriteMapper;
        this.playHistoryMapper = playHistoryMapper;
    }
    
    public PageResult<Song> getPage(int page, int size, String keyword, Long artistId, Long albumId, String sort, String tag) {
        Page<Song> pageParam = new Page<>(page, size);
        var result = songMapper.selectPageWithDetails(pageParam, keyword, artistId, albumId, sort, tag);
        
        // 标记收藏状态
        Long userId = UserContext.getUserId();
        if (userId != null) {
            List<Long> favoriteIds = favoriteMapper.selectSongIdsByUserId(userId);
            result.getRecords().forEach(song -> 
                song.setIsFavorite(favoriteIds.contains(song.getId()))
            );
        }
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public Song getById(Long id) {
        Song song = songMapper.selectByIdWithDetails(id);
        if (song == null) {
            throw new BusinessException("歌曲不存在");
        }
        
        Long userId = UserContext.getUserId();
        if (userId != null) {
            List<Long> favoriteIds = favoriteMapper.selectSongIdsByUserId(userId);
            song.setIsFavorite(favoriteIds.contains(song.getId()));
        }
        
        return song;
    }
    
    public Resource getStream(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new BusinessException("歌曲不存在");
        }
        
        try {
            // 处理路径，移除可能的前导斜杠和 files/ 前缀
            String filePath = song.getFilePath();
            if (filePath.startsWith("/")) {
                filePath = filePath.substring(1);
            }
            // 上传接口返回 /files/music/xxx，实际存储在 /uploads/music/xxx
            if (filePath.startsWith("files/")) {
                filePath = filePath.substring(6);
            }
            
            // 使用绝对路径解析，确保路径正确
            Path basePath = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path fullPath = basePath.resolve(filePath).normalize();
            
            // 安全校验：确保解析后的路径仍在上传根目录内，防止路径遍历攻击
            if (!fullPath.startsWith(basePath)) {
                throw new BusinessException("非法的文件路径");
            }
            
            Resource resource = new UrlResource(fullPath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new BusinessException("音乐文件不存在: " + fullPath);
            }
        } catch (MalformedURLException e) {
            throw new BusinessException("音乐文件路径错误");
        }
    }
    
    public void recordPlay(Long id) {
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new BusinessException("歌曲不存在");
        }
        
        // 增加播放次数
        songMapper.incrementPlayCount(id);
        
        // 记录播放历史（需要登录）
        Long userId = UserContext.getUserId();
        if (userId != null) {
            PlayHistory history = new PlayHistory();
            history.setUserId(userId);
            history.setSongId(id);
            history.setPlayedAt(LocalDateTime.now());
            playHistoryMapper.insert(history);
        }
    }
    
    public void create(SongDTO dto) {
        Song song = new Song();
        BeanUtils.copyProperties(dto, song);
        song.setPlayCount(0L);
        song.setStatus(1);
        songMapper.insert(song);
    }
    
    public void update(Long id, SongDTO dto) {
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new BusinessException("歌曲不存在");
        }
        
        BeanUtils.copyProperties(dto, song);
        songMapper.updateById(song);
    }
    
    public void delete(Long id) {
        songMapper.deleteById(id);
    }
    
    public void updateStatus(Long id, Integer status) {
        Song song = songMapper.selectById(id);
        if (song == null) {
            throw new BusinessException("歌曲不存在");
        }
        
        song.setStatus(status);
        songMapper.updateById(song);
    }
}
