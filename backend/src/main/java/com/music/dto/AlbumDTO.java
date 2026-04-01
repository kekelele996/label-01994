package com.music.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AlbumDTO {
    @NotBlank(message = "专辑名不能为空")
    private String name;
    
    private Long artistId;
    
    private String cover;
    
    private LocalDate releaseDate;
    
    private String description;
}
