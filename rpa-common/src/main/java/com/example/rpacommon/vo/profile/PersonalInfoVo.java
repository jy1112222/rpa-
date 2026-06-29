package com.example.rpacommon.vo.profile;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PersonalInfoVo {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatarUrl;
    private String roleName;//角色名
    private String roleCode;//角色编码
    private LocalDateTime createTime;

}
