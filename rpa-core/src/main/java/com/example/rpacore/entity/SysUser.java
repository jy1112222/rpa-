package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String nickname;
    private String passwordHash;  // 注意字段名与表一致
    private String email;
    private String phone;
    private String avatarUrl;
    private Integer status;       // 0禁用 1启用
    @TableField(value = "role_name")
    private String roleName;      // 角色编码

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private LocalDateTime lastLoginTime;
}