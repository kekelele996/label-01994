package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.entity.PlaylistSong;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PlaylistSongMapper extends BaseMapper<PlaylistSong> {
    
    @Select("SELECT MAX(sort_order) FROM playlist_song WHERE playlist_id = #{playlistId}")
    Integer getMaxSortOrder(@Param("playlistId") Long playlistId);
    
    @Select("SELECT ps.playlist_id FROM playlist_song ps " +
            "INNER JOIN playlist p ON ps.playlist_id = p.id " +
            "WHERE p.user_id = #{userId} AND ps.song_id = #{songId}")
    List<Long> selectPlaylistIdsByUserAndSong(@Param("userId") Long userId, @Param("songId") Long songId);
}
