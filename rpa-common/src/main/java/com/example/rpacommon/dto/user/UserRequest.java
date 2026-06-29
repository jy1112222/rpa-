package com.example.rpacommon.dto.user;

import lombok.Data;

@Data
public class UserRequest {
    private String username;
    private String nickname;
    private String roleName;
    private Integer pageNum;
    private Integer pageSize;
}
