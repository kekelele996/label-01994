package com.music.service;

import com.music.common.BusinessException;
import com.music.dto.PlaylistDTO;
import com.music.entity.Playlist;
import com.music.entity.PlaylistSong;
import com.music.mapper.FavoriteMapper;
import com.music.mapper.PlaylistMapper;
import com.music.mapper.PlaylistSongMapper;
import com.music.mapper.SongMapper;
import com.music.util.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("歌单服务测试")
class PlaylistServiceTest {

    @Mock
    private PlaylistMapper playlistMapper;

    @Mock
    private PlaylistSongMapper playlistSongMapper;

    @Mock
    private SongMapper songMapper;

    @Mock
    private FavoriteMapper favoriteMapper;

    private PlaylistService playlistService;

    private MockedStatic<UserContext> userContextMock;
    private Playlist testPlaylist;

    @BeforeEach
    void setUp() {
        userContextMock = mockStatic(UserContext.class);
        userContextMock.when(UserContext::getUserId).thenReturn(1L);

        FavoriteService favoriteService = new FavoriteService(favoriteMapper);
        playlistService = new PlaylistService(playlistMapper, playlistSongMapper, songMapper, favoriteService);

        testPlaylist = new Playlist();
        testPlaylist.setId(1L);
        testPlaylist.setName("测试歌单");
        testPlaylist.setUserId(1L);
        testPlaylist.setIsPublic(1);
    }

    @AfterEach
    void tearDown() {
        userContextMock.close();
    }

    @Test
    @DisplayName("创建歌单成功")
    void create_Success() {
        PlaylistDTO dto = new PlaylistDTO();
        dto.setName("新歌单");
        dto.setDescription("描述");
        dto.setIsPublic(1);

        when(playlistMapper.insert(any())).thenReturn(1);

        assertDoesNotThrow(() -> playlistService.create(dto));
        verify(playlistMapper, times(1)).insert(any());
    }

    @Test
    @DisplayName("更新自己的歌单成功")
    void update_OwnPlaylist_Success() {
        PlaylistDTO dto = new PlaylistDTO();
        dto.setName("更新后的名称");

        when(playlistMapper.selectById(1L)).thenReturn(testPlaylist);
        when(playlistMapper.updateById(any())).thenReturn(1);

        assertDoesNotThrow(() -> playlistService.update(1L, dto));
        verify(playlistMapper, times(1)).updateById(any());
    }

    @Test
    @DisplayName("更新他人歌单失败")
    void update_OtherPlaylist_Forbidden() {
        testPlaylist.setUserId(999L); // 其他用户的歌单
        PlaylistDTO dto = new PlaylistDTO();
        dto.setName("更新后的名称");

        when(playlistMapper.selectById(1L)).thenReturn(testPlaylist);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> playlistService.update(1L, dto));

        assertEquals("无权操作此歌单", exception.getMessage());
    }

    @Test
    @DisplayName("删除自己的歌单成功")
    void delete_OwnPlaylist_Success() {
        when(playlistMapper.selectById(1L)).thenReturn(testPlaylist);
        when(playlistMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> playlistService.delete(1L));
        verify(playlistMapper, times(1)).deleteById(1L);
        verify(playlistSongMapper, times(1)).delete(any());
    }

    @Test
    @DisplayName("删除他人歌单失败")
    void delete_OtherPlaylist_Forbidden() {
        testPlaylist.setUserId(999L);
        when(playlistMapper.selectById(1L)).thenReturn(testPlaylist);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> playlistService.delete(1L));

        assertEquals("无权操作此歌单", exception.getMessage());
    }

    @Test
    @DisplayName("添加歌曲到歌单成功")
    void addSong_Success() {
        when(playlistMapper.selectById(1L)).thenReturn(testPlaylist);
        when(playlistSongMapper.selectCount(any())).thenReturn(0L);
        when(playlistSongMapper.insert(any())).thenReturn(1);

        assertDoesNotThrow(() -> playlistService.addSong(1L, 1L));
        verify(playlistSongMapper, times(1)).insert(any());
    }

    @Test
    @DisplayName("重复添加歌曲失败")
    void addSong_AlreadyExists() {
        when(playlistMapper.selectById(1L)).thenReturn(testPlaylist);
        when(playlistSongMapper.selectCount(any())).thenReturn(1L);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> playlistService.addSong(1L, 1L));

        assertEquals("歌曲已在歌单中", exception.getMessage());
    }

    @Test
    @DisplayName("从歌单移除歌曲成功")
    void removeSong_Success() {
        when(playlistMapper.selectById(1L)).thenReturn(testPlaylist);
        when(playlistSongMapper.delete(any())).thenReturn(1);

        assertDoesNotThrow(() -> playlistService.removeSong(1L, 1L));
        verify(playlistSongMapper, times(1)).delete(any());
    }
}
