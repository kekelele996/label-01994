package com.music.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.entity.PlayHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PlayHistoryMapper extends BaseMapper<PlayHistory> {
    
    @Select("SELECT ph.*, s.title, s.cover, s.duration, ar.name as artist_name " +
            "FROM play_history ph " +
            "LEFT JOIN song s ON ph.song_id = s.id " +
            "LEFT JOIN artist ar ON s.artist_id = ar.id " +
            "WHERE ph.user_id = #{userId} " +
            "ORDER BY ph.played_at DESC")
    IPage<PlayHistory> selectByUserIdPage(Page<PlayHistory> page, @Param("userId") Long userId);
    
    @Select("SELECT DATE(played_at) as date, COUNT(*) as count " +
            "FROM play_history WHERE played_at >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE(played_at) ORDER BY date")
    List<Map<String, Object>> getPlayTrend(@Param("days") int days);
}
