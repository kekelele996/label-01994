package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("song")
public class Song {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private Long artistId;
    
    private Long albumId;
    
    private String filePath;
    
    private String cover;
    
    private Integer duration;
    
    private String lyrics;
    
    private Long playCount;
    
    private String tag;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private String artistName;
    
    @TableField(exist = false)
    private String albumName;
    
    @TableField(exist = false)
    private Boolean isFavorite;
}
