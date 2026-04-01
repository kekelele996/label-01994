package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.entity.Favorite;
import com.music.entity.Song;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
    
    @Select("SELECT s.*, ar.name as artist_name, al.name as album_name FROM song s " +
            "LEFT JOIN artist ar ON s.artist_id = ar.id " +
            "LEFT JOIN album al ON s.album_id = al.id " +
            "WHERE s.id IN (SELECT song_id FROM favorite WHERE user_id = #{userId}) " +
            "ORDER BY (SELECT created_at FROM favorite WHERE user_id = #{userId} AND song_id = s.id) DESC")
    IPage<Song> selectFavoriteSongs(Page<Song> page, @Param("userId") Long userId);
    
    @Select("SELECT song_id FROM favorite WHERE user_id = #{userId}")
    List<Long> selectSongIdsByUserId(@Param("userId") Long userId);
}
