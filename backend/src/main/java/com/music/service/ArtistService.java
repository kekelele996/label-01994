package com.music.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.BusinessException;
import com.music.common.PageResult;
import com.music.dto.ArtistDTO;
import com.music.entity.Artist;
import com.music.mapper.ArtistMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ArtistService {
    
    private final ArtistMapper artistMapper;
    
    public ArtistService(ArtistMapper artistMapper) {
        this.artistMapper = artistMapper;
    }
    
    public PageResult<Artist> getPage(int page, int size, String keyword) {
        Page<Artist> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Artist> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Artist::getName, keyword);
        }
        wrapper.orderByDesc(Artist::getCreatedAt);
        
        Page<Artist> result = artistMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public List<Artist> getAll() {
        return artistMapper.selectList(new LambdaQueryWrapper<Artist>().orderByAsc(Artist::getName));
    }
    
    public Artist getById(Long id) {
        Artist artist = artistMapper.selectById(id);
        if (artist == null) {
            throw new BusinessException("歌手不存在");
        }
        return artist;
    }
    
    public void create(ArtistDTO dto) {
        Artist artist = new Artist();
        BeanUtils.copyProperties(dto, artist);
        artistMapper.insert(artist);
    }
    
    public void update(Long id, ArtistDTO dto) {
        Artist artist = artistMapper.selectById(id);
        if (artist == null) {
            throw new BusinessException("歌手不存在");
        }
        
        BeanUtils.copyProperties(dto, artist);
        artistMapper.updateById(artist);
    }
    
    public void delete(Long id) {
        artistMapper.deleteById(id);
    }
}
