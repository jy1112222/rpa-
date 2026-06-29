package com.example.rpacommon.vo.resources;

import lombok.Data;

import java.util.List;

@Data
public class ResourceListTreeVO {
    private Long id;
    private Long parentId;
    private String resourceName;
    private String resourceCode;
    private String icon;
    private String path;
    private Integer resourceType;
    private Integer status;
    private Integer sortOrder;
    private List<ResourceListTreeVO> children;
}
