package com.example.rpacommon.dto.resources;

import lombok.Data;

@Data
public class ResourcesListDTO {
    private Boolean tree;
    private String resourceName;
    private Integer resourceType;
}
