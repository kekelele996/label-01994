package com.music.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.BusinessException;
import com.music.common.PageResult;
import com.music.entity.Favorite;
import com.music.entity.Song;
import com.music.mapper.FavoriteMapper;
import com.music.util.UserContext;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class FavoriteService {
    
    private final FavoriteMapper favoriteMapper;
    
    public FavoriteService(FavoriteMapper favoriteMapper) {
        this.favoriteMapper = favoriteMapper;
    }
    
    public PageResult<Song> getPage(int page, int size) {
        Long userId = UserContext.getUserId();
        Page<Song> pageParam = new Page<>(page, size);
        var result = favoriteMapper.selectFavoriteSongs(pageParam, userId);
        
        // 标记为已收藏
        result.getRecords().forEach(song -> song.setIsFavorite(true));
        
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public void add(Long songId) {
        Long userId = UserContext.getUserId();
        
        // 检查是否已收藏
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getSongId, songId)
        );
        
        if (count > 0) {
            throw new BusinessException("已收藏该歌曲");
        }
        
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setSongId(songId);
        favoriteMapper.insert(favorite);
    }
    
    public void remove(Long songId) {
        Long userId = UserContext.getUserId();
        favoriteMapper.delete(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getSongId, songId)
        );
    }

    public void markFavoriteStatus(List<Song> songs) {
        if (songs == null || songs.isEmpty()) {
            return;
        }
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return;
        }
        List<Long> favoriteIds = favoriteMapper.selectSongIdsByUserId(userId);
        if (favoriteIds == null) {
            favoriteIds = List.of();
        }
        for (Song song : songs) {
            if (song != null && song.getId() != null) {
                song.setIsFavorite(favoriteIds.contains(song.getId()));
            }
        }
    }

    public void markFavoriteStatus(Song song) {
        if (song == null) {
            return;
        }
        markFavoriteStatus(Collections.singletonList(song));
    }
}
