package com.music.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PlaylistDTO {
    @NotBlank(message = "歌单名不能为空")
    private String name;
    
    private String cover;
    
    private String description;
    
    private Integer isPublic = 1;
}
