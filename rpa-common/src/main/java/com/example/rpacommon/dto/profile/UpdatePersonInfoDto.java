package com.example.rpacommon.dto.profile;

import lombok.Data;

@Data
public class UpdatePersonInfoDto {
    private String nickname;
    private String email;
    private String phone;
    private String avatarUrl;
}
