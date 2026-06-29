package com.example.rpacommon.vo.login;

import lombok.Data;
import java.util.List;

@Data
public class ResourceTreeNode {
    private String resourceName;
    private String path;
    private Integer type;
    private Integer permission;//状态是否可用
    private List<ResourceTreeNode> children;   // 子节点
}