package com.example.rpacommon.dto.role;

import lombok.Data;
import java.util.List;

@Data
public class RolePermissionDTO {
    private List<Long> resourceIds;
}
