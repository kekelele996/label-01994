package com.music.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SongDTO {
    @NotBlank(message = "歌曲名不能为空")
    private String title;
    
    private Long artistId;
    
    private Long albumId;
    
    @NotBlank(message = "音乐文件不能为空")
    private String filePath;
    
    private String cover;
    
    private Integer duration;
    
    private String lyrics;
    
    private String tag;
}
