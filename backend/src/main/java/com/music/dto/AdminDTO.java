package com.music.dto;

import lombok.Data;

@Data
public class AdminDTO {
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String email;
    private Integer role;
    private Integer status;
}
