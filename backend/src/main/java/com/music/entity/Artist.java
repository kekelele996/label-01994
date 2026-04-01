package com.music.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("artist")
public class Artist {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String avatar;
    
    private String introduction;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
