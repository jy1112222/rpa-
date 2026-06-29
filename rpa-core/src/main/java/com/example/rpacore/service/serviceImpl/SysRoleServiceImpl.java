package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.role.InsertRoleDTO;
import com.example.rpacommon.dto.role.RoleListDTO;
import com.example.rpacommon.dto.role.RolePermissionDTO;
import com.example.rpacommon.vo.role.PermissionVO;
import com.example.rpacommon.vo.role.RoleListVO;
import com.example.rpacommon.vo.role.RoleVO;
import com.example.rpacommon.vo.user.RoleVo;
import com.example.rpacore.entity.SysResource;
import com.example.rpacore.entity.SysRole;
import com.example.rpacore.entity.SysRoleResource;
import com.example.rpacore.entity.SysUser;
import com.example.rpacore.mapper.SysResourceMapper;
import com.example.rpacore.mapper.SysRoleMapper;
import com.example.rpacore.mapper.SysRoleResourceMapper;
import com.example.rpacore.mapper.SysUserMapper;
import com.example.rpacore.service.SysRoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Period;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysRoleResourceMapper roleResourceMapper;
    @Autowired
    private SysResourceMapper resourceMapper;

    /**
     * 分页查询角色列表（包括模糊查询功能）
     *
     * @param roleListDTO
     * @return
     */
    @Override
    public RoleListVO getRoleList(RoleListDTO roleListDTO) {
        if(roleListDTO == null){
            roleListDTO = new RoleListDTO();
        }
        //1.构建查询条件--模糊查询
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(roleListDTO.getRoleName())) {
            wrapper.like(SysRole::getRoleName, roleListDTO.getRoleName());
        }
        if (StringUtils.hasText(roleListDTO.getRoleCode())) {
            wrapper.like(SysRole::getRoleCode, roleListDTO.getRoleCode());
        }
        //2.执行分页查询
        int pageNum = roleListDTO.getPageNum() != null ? roleListDTO.getPageNum() : 1;
        int pageSize = roleListDTO.getPageSize() != null ? roleListDTO.getPageSize() : 10;
        Page<SysRole> page = new Page<>(pageNum, pageSize);
        IPage<SysRole> rolePage = roleMapper.selectPage(page, wrapper);
        List<SysRole> roles = rolePage.getRecords();

        //3.统计用户数
        Map<Long, Integer> roleUserCountMap = new HashMap<>();
        for (SysRole role : roles) {
            int count = Math.toIntExact(userMapper.selectCount(
                    new LambdaQueryWrapper<SysUser>().eq(SysUser::getRoleName, role.getRoleCode())
            ));
            roleUserCountMap.put(role.getId(), count);
        }

        //4.获取该角色的所有权限
        // 4.1 通过角色id获取该角色所有权限关联
        Map<Long, List<SysRoleResource>> rolePermissionsMap = new HashMap<>();
        for (SysRole role : roles) {
            List<SysRoleResource> permissions = roleResourceMapper.selectList(
                    new LambdaQueryWrapper<SysRoleResource>().eq(SysRoleResource::getRoleId, role.getId())
            );
            rolePermissionsMap.put(role.getId(), permissions);
        }

        // 4.2 收集所有权限ID，批量查询资源信息
        List<Long> permissionIds = rolePermissionsMap.values().stream()
                .flatMap(List::stream)
                .map(SysRoleResource::getResourceId)
                .distinct()
                .collect(Collectors.toList());

        // 构建资源ID -> 资源对象的映射
        Map<Long, SysResource> resourceMap;
        if (!permissionIds.isEmpty()) {
            List<SysResource> resources = resourceMapper.selectBatchIds(permissionIds);
            resourceMap = resources.stream().collect(Collectors.toMap(SysResource::getId, Function.identity()));
        } else {
            resourceMap = new HashMap<>();
        }

        //5.封装返回
        RoleListVO roleListVO = new RoleListVO();
        roleListVO.setTotal((int) rolePage.getTotal());
        roleListVO.setPages((int) rolePage.getPages());
        roleListVO.setSize((int) rolePage.getSize());
        roleListVO.setCurrent((int) rolePage.getCurrent());

        List<RoleVO> records = roles.stream().map(role -> {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(role, vo);
            vo.setUserCount(roleUserCountMap.getOrDefault(role.getId(), 0));

            // 获取当前角色关联的资源ID列表
            List<SysRoleResource> roleResources = rolePermissionsMap.getOrDefault(role.getId(), Collections.emptyList());
            List<PermissionVO> permissionVOList = roleResources.stream()
                    .map(roleResource -> {
                        Long resourceId = roleResource.getResourceId();
                        SysResource resource = resourceMap.get(resourceId);
                        if (resource != null) {
                            PermissionVO permissionVO = new PermissionVO();
                            permissionVO.setId(resource.getId());
                            permissionVO.setResourceName(resource.getResourceName());
                            return permissionVO;
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            vo.setPermissions(permissionVOList);
            return vo;
        }).collect(Collectors.toList());

        roleListVO.setRecords(records);
        return roleListVO;
    }

    /**
     *新增角色
     * @return
     */
    @Override
    public Long insertRole(InsertRoleDTO insertRoleDTO) {
        //1.检查角色编码会否已经存在
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, insertRoleDTO.getRoleCode());
        if (roleMapper.selectOne(wrapper) != null) {
            throw new RuntimeException("角色编码已经存在");
        }
        //2.创建实体并赋值
        SysRole role = new SysRole();
        role.setRoleName(insertRoleDTO.getRoleName());
        role.setRoleCode(insertRoleDTO.getRoleCode());
        role.setDescription(insertRoleDTO.getDescription());
        role.setStatus(insertRoleDTO.getStatus() != null ? insertRoleDTO.getStatus() : 1);
        //3.插入数据库
        roleMapper.insert(role);

        //返回新增角色id
        return role.getId();
    }

    /**
     * 修改角色
     * @param id
     * @param insertRoleDTO
     * @return
     */
    @Override
    public int updateRole(Long id, InsertRoleDTO insertRoleDTO) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setRoleName(insertRoleDTO.getRoleName());
        role.setRoleCode(insertRoleDTO.getRoleCode());
        role.setDescription(insertRoleDTO.getDescription());
        role.setStatus(insertRoleDTO.getStatus());
        return roleMapper.updateById(role);
    }

    /**
     * 删除角色包括删除角色资源关联表中的相关角色资源
     * @param id
     * @return
     */
    @Override
    public int deleteRole(Long id) {
        //1.检查角色下是否有用户
        SysRole role = roleMapper.selectById(id);
        int count = Math.toIntExact(userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRoleName, role.getRoleCode())));
        if(count > 0){
            throw new RuntimeException("该角色下有用户，请先删除用户");
        }
        //2.删除角色
        int delete = roleMapper.deleteById(id);
        //2.删除角色资源关联表中的相关角色资源
        if(delete > 0){
             roleResourceMapper.delete(new LambdaQueryWrapper<SysRoleResource>().eq(SysRoleResource::getRoleId, id));
        }
        return delete;
    }

    /**
     * 获取该角色id所拥有的权限
     * @param id
     * @return
     */
    @Override
    public List<RoleVo> getRolePermissionsById(Long id) {
        //1.通过角色id查询所拥有的资源id
        LambdaQueryWrapper<SysRoleResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoleResource::getRoleId, id);
        List<Long> roleResourceIds = roleResourceMapper.selectList(wrapper).stream()
                .map(SysRoleResource::getResourceId)
                .toList();
        // 如果没有权限，直接返回空列表
        if (roleResourceIds.isEmpty()) {
            return Collections.emptyList();
        }
        //2.通过资源id查询所拥有的权限
        List<SysResource> resources = resourceMapper.selectBatchIds(roleResourceIds);
        // 3. 转换为 RoleVo 列表
        return resources.stream()
                .map(resource -> new RoleVo(resource.getId(), resource.getResourceName()))
                .collect(Collectors.toList());
    }

    /**
     * 角色权限分配
     * @param roleId
     * @param permissionIds
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertRolePermission(Long roleId, RolePermissionDTO permissionIds) {
        int successCount = 0;
        //1.删除原有的角色权限相关数据
        int delete = roleResourceMapper.delete(new LambdaQueryWrapper<SysRoleResource>().eq(SysRoleResource::getRoleId, roleId));
        //2.如果返回为数组没有数据则是该用户没有任何权限，则返回1
        if(permissionIds == null || permissionIds.getResourceIds().isEmpty()){
            successCount=1;
        }
        //3.批量插入角色权限数据
        List<SysRoleResource> list = permissionIds.getResourceIds().stream()
                .map(resourceId -> {
                    SysRoleResource relation = new SysRoleResource();
                    relation.setRoleId(roleId);
                    relation.setResourceId(resourceId);
                    return relation;
                })
                .toList();
        for (SysRoleResource relation : list) {
            successCount += roleResourceMapper.insert(relation);
        }
        return successCount;
    }
}
