package com.example.rpacommon.dto.role;

import lombok.Data;

@Data
public class RoleListDTO {
    private String roleName;
    private String roleCode;
    private Integer pageNum;//页码
    private Integer pageSize;//条数
}
