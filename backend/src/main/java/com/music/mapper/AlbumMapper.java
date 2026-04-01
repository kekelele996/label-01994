package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.entity.Album;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AlbumMapper extends BaseMapper<Album> {
    
    @Select("SELECT a.*, ar.name as artist_name, " +
            "(SELECT COUNT(*) FROM song s WHERE s.album_id = a.id) as song_count " +
            "FROM album a " +
            "LEFT JOIN artist ar ON a.artist_id = ar.id " +
            "WHERE (#{keyword} IS NULL OR a.name LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY a.created_at DESC")
    IPage<Album> selectPageWithArtist(Page<Album> page, @Param("keyword") String keyword);
    
    @Select("SELECT a.*, ar.name as artist_name, " +
            "(SELECT COUNT(*) FROM song s WHERE s.album_id = a.id) as song_count " +
            "FROM album a " +
            "LEFT JOIN artist ar ON a.artist_id = ar.id " +
            "WHERE a.id = #{id}")
    Album selectByIdWithArtist(@Param("id") Long id);
}
