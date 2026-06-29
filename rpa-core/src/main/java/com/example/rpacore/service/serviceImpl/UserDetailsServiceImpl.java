package com.example.rpacore.service.serviceImpl;
/**
 * 自定义 UserDetailsService 实现
 * 将用户允许访问的资源放入到对象中，便于直接在鉴权过程中验证用户权限
 */
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.rpacore.entity.SysResource;
import com.example.rpacore.entity.SysRole;
import com.example.rpacore.entity.SysRoleResource;
import com.example.rpacore.entity.SysUser;
import com.example.rpacore.mapper.SysResourceMapper;
import com.example.rpacore.mapper.SysRoleMapper;
import com.example.rpacore.mapper.SysRoleResourceMapper;
import com.example.rpacore.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private SysRoleResourceMapper sysRoleResourceMapper;
    @Autowired
    private SysResourceMapper sysResourceMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 根据用户名查询用户
        SysUser sysUser = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        if (sysUser == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 2. 获取角色编码，查询角色信息
        String roleCode = sysUser.getRoleName();  // 注意字段名：数据库中是 role_name，实体中可能为 roleName
        SysRole sysRole = sysRoleMapper.selectOne(new QueryWrapper<SysRole>().eq("role_code", roleCode));
        if (sysRole == null) {
            throw new UsernameNotFoundException("用户角色不存在");
        }

        // 3. 根据角色ID查询角色关联的资源ID列表
        List<SysRoleResource> roleResources = sysRoleResourceMapper.selectList(
                new QueryWrapper<SysRoleResource>().eq("role_id", sysRole.getId()));
        List<Long> resourceIds = roleResources.stream()
                .map(SysRoleResource::getResourceId)
                .collect(Collectors.toList());

        // 4. 构建权限列表（GrantedAuthority）
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // 4.1 添加角色权限（Spring Security 要求角色以 "ROLE_" 开头）
        authorities.add(new SimpleGrantedAuthority("ROLE_" + roleCode));

        // 4.2 如果有关联资源，则查询资源详情并添加权限编码
        if (!resourceIds.isEmpty()) {
            List<SysResource> sysResources = sysResourceMapper.selectBatchIds(resourceIds);
            // 从每个资源中提取 resource_code 作为权限标识
            List<String> permissions = sysResources.stream()
                    .map(SysResource::getResourceCode)
                    .collect(Collectors.toList());
            // 将每个权限编码包装为 SimpleGrantedAuthority加入列表
            permissions.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
        }
        // 如果没有资源，authorities 中只包含角色权限

        // 5. 返回 UserDetails 对象
        return new User(
                sysUser.getUsername(),
                sysUser.getPasswordHash(),   // 注意字段名：数据库中是 password_hash
                sysUser.getStatus() == 1,    // enabled：是否启用
                true,                         // accountNonExpired：账户未过期
                true,                         // credentialsNonExpired：凭证未过期
                true,                         // accountNonLocked：账户未锁定
                authorities                    // 权限列表
        );
    }
}