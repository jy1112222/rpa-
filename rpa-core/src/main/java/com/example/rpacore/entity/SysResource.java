package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_resource")
public class SysResource {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String resourceCode;// 资源编码
    private String resourceName;// 资源名称
    private Integer resourceType;  // 1菜单 2按钮 3接口
    private Long parentId;// 父级id
    private String path;// 路径
    private String icon;// 图标
    private Integer sortOrder;// 排序
    private Integer status;// 状态

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
