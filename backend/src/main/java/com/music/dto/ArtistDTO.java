package com.music.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ArtistDTO {
    @NotBlank(message = "歌手名不能为空")
    private String name;
    
    private String avatar;
    
    private String introduction;
}
