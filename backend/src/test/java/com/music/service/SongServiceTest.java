package com.music.service;

import com.music.common.BusinessException;
import com.music.entity.Song;
import com.music.mapper.FavoriteMapper;
import com.music.mapper.PlayHistoryMapper;
import com.music.mapper.SongMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("歌曲服务测试")
class SongServiceTest {

    @Mock
    private SongMapper songMapper;

    @Mock
    private FavoriteMapper favoriteMapper;

    @Mock
    private PlayHistoryMapper playHistoryMapper;

    private SongService songService;

    private Song testSong;

    @BeforeEach
    void setUp() {
        FavoriteService favoriteService = new FavoriteService(favoriteMapper);
        songService = new SongService(songMapper, playHistoryMapper, favoriteService);
        ReflectionTestUtils.setField(songService, "uploadPath", "./test-uploads");
        
        testSong = new Song();
        testSong.setId(1L);
        testSong.setTitle("测试歌曲");
        testSong.setFilePath("music/test.mp3");
        testSong.setDuration(180);
        testSong.setPlayCount(100L);
        testSong.setStatus(1);
    }

    @Test
    @DisplayName("获取歌曲详情成功")
    void getById_Success() {
        when(songMapper.selectByIdWithDetails(1L)).thenReturn(testSong);

        Song result = songService.getById(1L);

        assertNotNull(result);
        assertEquals("测试歌曲", result.getTitle());
        verify(songMapper, times(1)).selectByIdWithDetails(1L);
    }

    @Test
    @DisplayName("获取不存在的歌曲")
    void getById_NotFound() {
        when(songMapper.selectByIdWithDetails(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> songService.getById(999L));

        assertEquals("歌曲不存在", exception.getMessage());
    }

    @Test
    @DisplayName("记录播放成功")
    void recordPlay_Success() {
        when(songMapper.selectById(1L)).thenReturn(testSong);

        assertDoesNotThrow(() -> songService.recordPlay(1L));
        verify(songMapper, times(1)).incrementPlayCount(1L);
    }

    @Test
    @DisplayName("记录播放-歌曲不存在")
    void recordPlay_SongNotFound() {
        when(songMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> songService.recordPlay(999L));

        assertEquals("歌曲不存在", exception.getMessage());
    }

    @Test
    @DisplayName("删除歌曲成功")
    void delete_Success() {
        when(songMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> songService.delete(1L));
        verify(songMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("更新歌曲状态")
    void updateStatus_Success() {
        when(songMapper.selectById(1L)).thenReturn(testSong);
        when(songMapper.updateById(any())).thenReturn(1);

        assertDoesNotThrow(() -> songService.updateStatus(1L, 0));
        verify(songMapper, times(1)).updateById(any());
    }

    @Test
    @DisplayName("更新状态-歌曲不存在")
    void updateStatus_SongNotFound() {
        when(songMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> songService.updateStatus(999L, 0));

        assertEquals("歌曲不存在", exception.getMessage());
    }
}
