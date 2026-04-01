package com.music.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.BusinessException;
import com.music.common.PageResult;
import com.music.dto.PlaylistDTO;
import com.music.entity.Playlist;
import com.music.entity.PlaylistSong;
import com.music.entity.Song;
import com.music.mapper.FavoriteMapper;
import com.music.mapper.PlaylistMapper;
import com.music.mapper.PlaylistSongMapper;
import com.music.mapper.SongMapper;
import com.music.util.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlaylistService {
    
    private final PlaylistMapper playlistMapper;
    private final PlaylistSongMapper playlistSongMapper;
    private final SongMapper songMapper;
    private final FavoriteMapper favoriteMapper;
    
    public PlaylistService(PlaylistMapper playlistMapper, PlaylistSongMapper playlistSongMapper,
                           SongMapper songMapper, FavoriteMapper favoriteMapper) {
        this.playlistMapper = playlistMapper;
        this.playlistSongMapper = playlistSongMapper;
        this.songMapper = songMapper;
        this.favoriteMapper = favoriteMapper;
    }
    
    public PageResult<Playlist> getPublicPage(int page, int size) {
        Page<Playlist> pageParam = new Page<>(page, size);
        var result = playlistMapper.selectPublicPage(pageParam);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public PageResult<Playlist> getMyPage(int page, int size) {
        Long userId = UserContext.getUserId();
        Page<Playlist> pageParam = new Page<>(page, size);
        var result = playlistMapper.selectByUserIdPage(pageParam, userId);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public Playlist getById(Long id) {
        Playlist playlist = playlistMapper.selectByIdWithDetails(id);
        if (playlist == null) {
            throw new BusinessException("歌单不存在");
        }
        
        // 获取歌单中的歌曲
        List<Song> songs = songMapper.selectByPlaylistId(id);
        
        // 标记收藏状态
        Long userId = UserContext.getUserId();
        if (userId != null && !songs.isEmpty()) {
            List<Long> favoriteIds = favoriteMapper.selectSongIdsByUserId(userId);
            songs.forEach(song -> 
                song.setIsFavorite(favoriteIds.contains(song.getId()))
            );
        }
        
        playlist.setSongs(songs);
        
        return playlist;
    }
    
    public void create(PlaylistDTO dto) {
        Playlist playlist = new Playlist();
        BeanUtils.copyProperties(dto, playlist);
        playlist.setUserId(UserContext.getUserId());
        playlistMapper.insert(playlist);
    }
    
    public void update(Long id, PlaylistDTO dto) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new BusinessException("歌单不存在");
        }
        
        // 检查权限
        if (!playlist.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("无权修改此歌单");
        }
        
        BeanUtils.copyProperties(dto, playlist);
        playlistMapper.updateById(playlist);
    }
    
    @Transactional
    public void delete(Long id) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw new BusinessException("歌单不存在");
        }
        
        // 检查权限
        if (!playlist.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("无权删除此歌单");
        }
        
        // 删除歌单歌曲关联
        playlistSongMapper.delete(
                new LambdaQueryWrapper<PlaylistSong>().eq(PlaylistSong::getPlaylistId, id)
        );
        
        // 删除歌单
        playlistMapper.deleteById(id);
    }
    
    public void addSong(Long playlistId, Long songId) {
        Playlist playlist = playlistMapper.selectById(playlistId);
        if (playlist == null) {
            throw new BusinessException("歌单不存在");
        }
        
        // 检查权限
        if (!playlist.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("无权修改此歌单");
        }
        
        // 检查是否已存在
        Long count = playlistSongMapper.selectCount(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .eq(PlaylistSong::getSongId, songId)
        );
        
        if (count > 0) {
            throw new BusinessException("歌曲已在歌单中");
        }
        
        // 获取最大排序号
        Integer maxOrder = playlistSongMapper.getMaxSortOrder(playlistId);
        
        PlaylistSong playlistSong = new PlaylistSong();
        playlistSong.setPlaylistId(playlistId);
        playlistSong.setSongId(songId);
        playlistSong.setSortOrder(maxOrder == null ? 0 : maxOrder + 1);
        
        playlistSongMapper.insert(playlistSong);
    }
    
    public void removeSong(Long playlistId, Long songId) {
        Playlist playlist = playlistMapper.selectById(playlistId);
        if (playlist == null) {
            throw new BusinessException("歌单不存在");
        }
        
        // 检查权限
        if (!playlist.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("无权修改此歌单");
        }
        
        playlistSongMapper.delete(
                new LambdaQueryWrapper<PlaylistSong>()
                        .eq(PlaylistSong::getPlaylistId, playlistId)
                        .eq(PlaylistSong::getSongId, songId)
        );
    }
    
    public List<Long> getPlaylistIdsContainingSong(Long songId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return List.of();
        }
        return playlistSongMapper.selectPlaylistIdsByUserAndSong(userId, songId);
    }
}
