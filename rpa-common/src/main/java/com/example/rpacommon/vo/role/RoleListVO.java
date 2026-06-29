package com.example.rpacommon.vo.role;

import lombok.Data;

import java.util.List;

@Data
public class RoleListVO {
    private Integer total;//总记录数
    private Integer pages;//总页数
    private Integer size;//每页记录数
    private Integer current;//当前页
    private List<RoleVO> records;
}
