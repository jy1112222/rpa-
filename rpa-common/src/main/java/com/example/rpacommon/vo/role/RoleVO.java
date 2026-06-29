package com.example.rpacommon.vo.role;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
public class RoleVO {
    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private Integer status;
    private Integer userCount;//用户数
    private List<PermissionVO> permissions;
    private LocalDateTime createTime;
}
