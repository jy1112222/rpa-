package com.example.rpacommon.vo.user;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVo {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String roleName;//角色名
    private String roleCode;//角色编码
    private Integer status;
    private LocalDateTime createTime;

}
