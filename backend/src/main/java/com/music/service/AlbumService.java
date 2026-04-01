package com.music.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.BusinessException;
import com.music.common.PageResult;
import com.music.dto.AlbumDTO;
import com.music.entity.Album;
import com.music.mapper.AlbumMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlbumService {
    
    private final AlbumMapper albumMapper;
    
    public AlbumService(AlbumMapper albumMapper) {
        this.albumMapper = albumMapper;
    }
    
    public PageResult<Album> getPage(int page, int size, String keyword) {
        Page<Album> pageParam = new Page<>(page, size);
        var result = albumMapper.selectPageWithArtist(pageParam, keyword);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public List<Album> getAll() {
        return albumMapper.selectList(new LambdaQueryWrapper<Album>().orderByDesc(Album::getReleaseDate));
    }
    
    public Album getById(Long id) {
        Album album = albumMapper.selectByIdWithArtist(id);
        if (album == null) {
            throw new BusinessException("专辑不存在");
        }
        return album;
    }
    
    public void create(AlbumDTO dto) {
        Album album = new Album();
        BeanUtils.copyProperties(dto, album);
        albumMapper.insert(album);
    }
    
    public void update(Long id, AlbumDTO dto) {
        Album album = albumMapper.selectById(id);
        if (album == null) {
            throw new BusinessException("专辑不存在");
        }
        
        BeanUtils.copyProperties(dto, album);
        albumMapper.updateById(album);
    }
    
    public void delete(Long id) {
        albumMapper.deleteById(id);
    }
}
