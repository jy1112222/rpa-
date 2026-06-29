package com.example.rpacommon.vo.resources;

import lombok.Data;

@Data
public class ResourceVO {
    private Long id;
    private String resourceCode;
    private String resourceName;
    private Integer resourceType;
    private Long parentId;
    private String path;
    private String icon;
    private Integer sortOrder;
    private Integer status;
}
