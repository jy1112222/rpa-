package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.role.InsertRoleDTO;
import com.example.rpacommon.dto.role.RoleListDTO;
import com.example.rpacommon.dto.role.RolePermissionDTO;
import com.example.rpacommon.vo.role.RoleListVO;
import com.example.rpacommon.vo.user.RoleVo;
import com.example.rpacore.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {
    RoleListVO getRoleList(RoleListDTO roleListDTO);
    //新增角色
    Long insertRole(InsertRoleDTO insertRoleDTO);
    //修改角色
    int updateRole(Long id, InsertRoleDTO insertRoleDTO);
    //删除角色
    int deleteRole(Long id);
    //获取该角色id所拥有的权限
    List<RoleVo> getRolePermissionsById(Long id);
    //角色权限分配，相当于批量插入数据到角色资源关联表
    int insertRolePermission(Long roleId, RolePermissionDTO permissionIds);
}
