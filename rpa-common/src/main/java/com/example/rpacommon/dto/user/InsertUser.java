package com.example.rpacommon.dto.user;

import lombok.Data;

@Data
public class InsertUser {
    private String username;
    private String nickname;
    private String password;
    private String phone;
    private String email;
    private String roleName;
    private Integer status;
}
