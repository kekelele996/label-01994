package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.music.entity.Artist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ArtistMapper extends BaseMapper<Artist> {
    
    @Select("SELECT ar.id, ar.name, ar.avatar, " +
            "COUNT(s.id) as songCount, COALESCE(SUM(s.play_count), 0) as totalPlays " +
            "FROM artist ar LEFT JOIN song s ON ar.id = s.artist_id " +
            "GROUP BY ar.id ORDER BY totalPlays DESC LIMIT #{limit}")
    List<Map<String, Object>> getTopArtists(@Param("limit") int limit);
}
