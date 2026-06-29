package com.example.rpaapi.controller;

import com.example.rpacommon.dto.resources.ResourcesListDTO;
import com.example.rpacommon.dto.role.InsertRoleDTO;
import com.example.rpacommon.dto.role.RoleListDTO;
import com.example.rpacommon.dto.role.RolePermissionDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.role.RoleListVO;
import com.example.rpacommon.vo.role.SimpleResourceTreeNode;
import com.example.rpacommon.vo.user.RoleVo;
import com.example.rpacore.entity.SysRoleResource;
import com.example.rpacore.service.SysResourcesService;
import com.example.rpacore.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RoleController {
    @Autowired
    private SysRoleService roleService;
    @Autowired
    private SysResourcesService resourceService;
    /**
     * 获取角色列表
     * @param roleListDTO
     * @return
     */

    @PostMapping("/roleList")
    public Result<RoleListVO> getRoleList(@RequestBody(required = false) RoleListDTO roleListDTO) {
        RoleListVO roleListVO = roleService.getRoleList(roleListDTO);
        return roleListVO != null ? Result.success(roleListVO,"success") : Result.error("获取角色列表失败");

    }
    /**
     * 新增角色
     * @param insertRoleDTO
     * @return
     */
    @PostMapping("/roles")
    public Result<Long> insertRole(@RequestBody InsertRoleDTO insertRoleDTO) {
        Long roleId = roleService.insertRole(insertRoleDTO);
        return roleId != null ? Result.success(roleId,"新增角色成功") : Result.error("新增角色失败");
    }
    /**
     * 修改角色
     * @param id
     * @param insertRoleDTO
     */
    @PutMapping("/roles/{id}")
    public Result<String> updateRole(@PathVariable("id") Long id, @RequestBody InsertRoleDTO insertRoleDTO) {
        int update = roleService.updateRole(id,insertRoleDTO);
        return update > 0 ? Result.success("修改角色成功") : Result.error("修改角色失败");
    }
    /**
     * 删除角色同时还要删除角色资源表相关数据
     * @param id
     * @return
     */
    @DeleteMapping("/roles/{id}")
    public Result<String> deleteRole(@PathVariable("id") Long id) {
        int delete = roleService.deleteRole(id);
        return delete > 0? Result.success("删除角色成功") : Result.error("删除角色失败");
    }
    /**
     * 获取该角色id所拥有的资源
     * @param id
     * @return
     */
    @GetMapping("/roles/{id}/permission")
    public Result<List<RoleVo>> getRolePermission(@PathVariable("id") Long id) {
        List<RoleVo> rolePermissions = roleService.getRolePermissionsById(id);
        return rolePermissions != null ? Result.success(rolePermissions,"success") : Result.error("获取角色权限失败");
    }

    /**
     * 角色权限分配，相当于批量插入数据到角色资源关联表
     */
    @PostMapping("/roles/{id}/permissions")
    public Result<String> insertRolePermission(@PathVariable("id") Long id, @RequestBody RolePermissionDTO permissionIds) {
        int successCount = roleService.insertRolePermission(id,permissionIds);
        return successCount > 0 ? Result.success("角色权限分配成功") : Result.error("角色权限分配失败");
    }
    /**
     * 权限列表
     */
    @GetMapping("/roles/permission")
    public Result<List<SimpleResourceTreeNode>> getSimpleTree(ResourcesListDTO dto) {
        List<SimpleResourceTreeNode> simpleTree = resourceService.getSimpleResourceTree(dto);
        return Result.success(simpleTree);
    }
}
