package com.example.rpacommon.vo.login;


import com.example.rpacommon.dto.login.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String tokenType = "Bearer";
    private UserInfo userInfo;
    private List<ResourceTreeNode> permissions;
}