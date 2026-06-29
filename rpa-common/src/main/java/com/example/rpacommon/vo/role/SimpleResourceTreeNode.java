package com.example.rpacommon.vo.role;

import lombok.Data;
import java.util.List;

@Data
public class SimpleResourceTreeNode {
    private Long key;
    private String title;
    private Long parentId;
    private List<SimpleResourceTreeNode> children;
}
