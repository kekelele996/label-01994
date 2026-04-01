package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.entity.Song;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface SongMapper extends BaseMapper<Song> {
    
    @Select("<script>" +
            "SELECT s.*, ar.name as artist_name, al.name as album_name FROM song s " +
            "LEFT JOIN artist ar ON s.artist_id = ar.id " +
            "LEFT JOIN album al ON s.album_id = al.id " +
            "WHERE s.status = 1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (s.title LIKE CONCAT('%', #{keyword}, '%') OR ar.name LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='artistId != null'>AND s.artist_id = #{artistId} </if>" +
            "<if test='albumId != null'>AND s.album_id = #{albumId} </if>" +
            "<if test='tag != null and tag != \"\"'>AND s.tag = #{tag} </if>" +
            "<choose>" +
            "<when test='sort == \"latest\"'>ORDER BY s.created_at DESC</when>" +
            "<when test='sort == \"hot\"'>ORDER BY s.play_count DESC</when>" +
            "<when test='sort == \"random\"'>ORDER BY RAND()</when>" +
            "<otherwise>ORDER BY s.created_at DESC</otherwise>" +
            "</choose>" +
            "</script>")
    IPage<Song> selectPageWithDetails(Page<Song> page, @Param("keyword") String keyword, 
                                       @Param("artistId") Long artistId, @Param("albumId") Long albumId,
                                       @Param("sort") String sort, @Param("tag") String tag);
    
    @Select("SELECT s.*, ar.name as artist_name, al.name as album_name FROM song s " +
            "LEFT JOIN artist ar ON s.artist_id = ar.id " +
            "LEFT JOIN album al ON s.album_id = al.id " +
            "WHERE s.id = #{id}")
    Song selectByIdWithDetails(@Param("id") Long id);
    
    @Select("SELECT s.*, ar.name as artist_name, al.name as album_name FROM song s " +
            "LEFT JOIN artist ar ON s.artist_id = ar.id " +
            "LEFT JOIN album al ON s.album_id = al.id " +
            "WHERE s.id IN (SELECT song_id FROM playlist_song WHERE playlist_id = #{playlistId}) " +
            "ORDER BY (SELECT sort_order FROM playlist_song WHERE playlist_id = #{playlistId} AND song_id = s.id)")
    List<Song> selectByPlaylistId(@Param("playlistId") Long playlistId);
    
    @Update("UPDATE song SET play_count = play_count + 1 WHERE id = #{id}")
    void incrementPlayCount(@Param("id") Long id);
    
    @Select("SELECT COALESCE(SUM(play_count), 0) FROM song")
    Long getTotalPlayCount();
    
    @Select("SELECT s.id, s.title, s.cover, s.play_count as playCount, ar.name as artistName " +
            "FROM song s LEFT JOIN artist ar ON s.artist_id = ar.id " +
            "ORDER BY s.play_count DESC LIMIT #{limit}")
    List<Map<String, Object>> getTopSongs(@Param("limit") int limit);
}
