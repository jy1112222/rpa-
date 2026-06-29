package com.example.rpacommon.dto.resources;

import lombok.Data;

@Data
public class InsertResourceDTO {
    private String resourceName;
    private String resourceCode;
    private String icon;
    private String path;
    private Integer resourceType;
    private Integer status;
    private Integer sortOrder;
    private Long parentId;
}
