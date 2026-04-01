package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("playlist")
public class Playlist {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private Long userId;
    
    private String cover;
    
    private String description;
    
    private Integer isPublic;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private Integer songCount;
    
    @TableField(exist = false)
    private List<Song> songs;
}
