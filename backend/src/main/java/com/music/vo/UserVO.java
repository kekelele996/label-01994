package com.music.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private Integer role;
    private Integer status;
    private LocalDateTime createdAt;
}
