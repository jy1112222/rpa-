package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.login.LoginRequest;
import com.example.rpacommon.vo.login.LoginResponse;
import com.example.rpacommon.vo.login.ResourceTreeNode;
import com.example.rpacommon.dto.login.UserInfo;
import com.example.rpacore.entity.SysResource;
import com.example.rpacore.entity.SysRole;
import com.example.rpacore.entity.SysRoleResource;
import com.example.rpacore.entity.SysUser;
import com.example.rpacore.mapper.SysResourceMapper;
import com.example.rpacore.mapper.SysRoleMapper;
import com.example.rpacore.mapper.SysRoleResourceMapper;
import com.example.rpacore.mapper.SysUserMapper;
import com.example.rpacore.service.UserLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserLoginService {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysRoleMapper roleMapper;           // 需要注入
    @Autowired
    private SysResourceMapper resourceMapper;
    @Autowired
    private SysRoleResourceMapper roleResourceMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;     // 用于密码比对

    /**
     * 登录模块
     * @param request
     * @return response
     */
    @Override
    public LoginResponse Login(LoginRequest request) {
        // 1. 根据用户名查询用户
        String username = request.getUsername();
        SysUser user = userMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if(user.getStatus() == 0){
            throw new RuntimeException("用户被禁用");
        }

        // 2. 使用 PasswordEncoder 比对密码（重要！）
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("用户名或密码错误");
        }


        // 3. 构建用户信息返回
        UserInfo userInfo = new UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setNickname(user.getNickname());
        userInfo.setAvatarUrl(user.getAvatarUrl());
        userInfo.setRoleName(user.getRoleName());

        // 4. 查询该用户拥有的所有资源（菜单、按钮等）
        String roleCode = user.getRoleName();
        // 4.1 根据角色编码查询角色ID
        SysRole role = roleMapper.selectOne(new QueryWrapper<SysRole>().eq("role_code", roleCode));
        if (role == null) {
            throw new RuntimeException("用户角色不存在");
        }

        // 4.2 根据角色ID查询关联的资源ID
        List<Long> resourceIds = roleResourceMapper.selectList(
                        new QueryWrapper<SysRoleResource>().eq("role_id", role.getId()))
                .stream()
                .map(SysRoleResource::getResourceId)
                .collect(Collectors.toList());
        System.out.println("resourceIds size: " + resourceIds.size());
        System.out.println("resourceIds: " + resourceIds);

//        List<SysResource> resourcesList = new ArrayList<>();
//        if (!resourceIds.isEmpty()) {
//            // 4.3 根据资源ID列表查询资源详情
//            resourcesList = resourceMapper.selectBatchIds(resourceIds);
//            System.out.println("resourcesList size: " + resourcesList.size());
//            for (SysResource r : resourcesList) {
//                System.out.println("id=" + r.getId() + ", name=" + r.getResourceName() + ", parentId=" + r.getParentId());
//            }
//        }
        // 4.2 收集所有需要展示的资源ID（包含缺失的祖先节点）
        Set<Long> allResourceIds = new HashSet<>(resourceIds);
        for (Long rid : resourceIds) {
            // 向上查找所有祖先节点（直到 parentId = 0）
            Long parentId = resourceMapper.selectById(rid).getParentId();
            while (parentId != null && parentId != 0L) {
                allResourceIds.add(parentId);
                parentId = resourceMapper.selectById(parentId).getParentId();
            }
        }

        // 4.3 批量查询所有资源详情
        List<SysResource> resourcesList = new ArrayList<>();
        if (!allResourceIds.isEmpty()) {
            resourcesList = resourceMapper.selectBatchIds(allResourceIds);
        }


        List<ResourceTreeNode> tree = buildResourceTree(resourcesList);

        // 5. 组装登录响应
        LoginResponse response = new LoginResponse();
        response.setUserInfo(userInfo);
        response.setPermissions(tree);
        return response;
    }
    //构建树结构
    public List<ResourceTreeNode> buildResourceTree(List<SysResource> allResources) {
        // 过滤出顶级节点（parentId = 0）
        return allResources.stream()
                .filter(r -> r.getParentId() == 0L)
                //对筛选出来的父级资源为0的资源进行排序
                .sorted(Comparator.comparingInt(SysResource::getSortOrder))
                .map(r -> convertToTreeNode(r, allResources))
                .collect(Collectors.toList());
    }

    private ResourceTreeNode convertToTreeNode(SysResource resource, List<SysResource> allResources) {
        ResourceTreeNode node = new ResourceTreeNode();
        node.setResourceName(resource.getResourceName());
        node.setPath(resource.getPath());
        node.setType(resource.getResourceType());
        node.setPermission(resource.getStatus());

        // 递归查找子节点
        List<ResourceTreeNode> children = allResources.stream()
                //筛选出该资源的父级id=给钱资源父级的id的所有资源
                .filter(r -> r.getParentId().equals(resource.getId()))
                //对所得到的子资源进行排序
                .sorted(Comparator.comparingInt(SysResource::getSortOrder))
                .map(r -> convertToTreeNode(r, allResources))
                .collect(Collectors.toList());
        node.setChildren(children);
        return node;
    }
}
