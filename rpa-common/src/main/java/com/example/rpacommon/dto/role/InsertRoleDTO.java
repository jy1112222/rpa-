package com.example.rpacommon.dto.role;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InsertRoleDTO {
    @NotNull
    private String roleName;
    @NotNull
    private String roleCode;
    private String description;
    private Integer status;
}
