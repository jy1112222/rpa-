package com.example.rpacommon.dto.user;

import lombok.Data;

@Data
public class UpdateUserDto {
    private String nickname;
    private String email;
    private String phone;
    private String avatarUrl;
    private Integer status;
}
