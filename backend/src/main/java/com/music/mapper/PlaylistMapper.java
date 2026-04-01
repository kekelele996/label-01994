package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.entity.Playlist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PlaylistMapper extends BaseMapper<Playlist> {
    
    @Select("SELECT p.id, p.name, p.user_id, p.description, p.is_public, p.created_at, p.updated_at, " +
            "u.username, " +
            "(SELECT COUNT(*) FROM playlist_song WHERE playlist_id = p.id) as song_count, " +
            "(SELECT s.cover FROM song s " +
            "INNER JOIN playlist_song ps ON s.id = ps.song_id " +
            "WHERE ps.playlist_id = p.id ORDER BY ps.sort_order LIMIT 1) as cover " +
            "FROM playlist p LEFT JOIN user u ON p.user_id = u.id " +
            "WHERE p.is_public = 1 " +
            "AND EXISTS (SELECT 1 FROM playlist_song WHERE playlist_id = p.id) " +
            "ORDER BY p.created_at DESC")
    IPage<Playlist> selectPublicPage(Page<Playlist> page);
    
    @Select("SELECT p.id, p.name, p.user_id, p.description, p.is_public, p.created_at, p.updated_at, " +
            "u.username, " +
            "(SELECT COUNT(*) FROM playlist_song WHERE playlist_id = p.id) as song_count, " +
            "(SELECT s.cover FROM song s " +
            "INNER JOIN playlist_song ps ON s.id = ps.song_id " +
            "WHERE ps.playlist_id = p.id ORDER BY ps.sort_order LIMIT 1) as cover " +
            "FROM playlist p LEFT JOIN user u ON p.user_id = u.id " +
            "WHERE p.user_id = #{userId} " +
            "ORDER BY p.created_at DESC")
    IPage<Playlist> selectByUserIdPage(Page<Playlist> page, @Param("userId") Long userId);
    
    @Select("SELECT p.id, p.name, p.user_id, p.description, p.is_public, p.created_at, p.updated_at, " +
            "u.username, " +
            "(SELECT COUNT(*) FROM playlist_song WHERE playlist_id = p.id) as song_count, " +
            "(SELECT s.cover FROM song s " +
            "INNER JOIN playlist_song ps ON s.id = ps.song_id " +
            "WHERE ps.playlist_id = p.id ORDER BY ps.sort_order LIMIT 1) as cover " +
            "FROM playlist p LEFT JOIN user u ON p.user_id = u.id " +
            "WHERE p.id = #{id}")
    Playlist selectByIdWithDetails(@Param("id") Long id);
}
