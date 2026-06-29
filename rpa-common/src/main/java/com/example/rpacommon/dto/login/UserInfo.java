package com.example.rpacommon.dto.login;

import lombok.Data;

@Data
public class UserInfo {
    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String roleName;  // 角色编码
}
