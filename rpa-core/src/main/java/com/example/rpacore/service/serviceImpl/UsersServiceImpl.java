package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.user.InsertUser;
import com.example.rpacommon.dto.user.UpdateUserDto;
import com.example.rpacommon.vo.user.RoleVo;
import com.example.rpacommon.vo.user.UserVo;
import com.example.rpacommon.dto.user.UserRequest;
import com.example.rpacommon.vo.user.UserResponse;
import com.example.rpacore.entity.SysRole;
import com.example.rpacore.entity.SysUser;
import com.example.rpacore.mapper.SysRoleMapper;
import com.example.rpacore.mapper.SysUserMapper;
import com.example.rpacore.service.UsersService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UsersServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UsersService {


    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 查询用户列表
     * @param request
     * @return
     */
    @Override
    public UserResponse getUserInfo(UserRequest request) {
        // 如果 request 为 null（前端未传任何数据），创建一个默认对象
        if (request == null) {
            request = new UserRequest();
        }

        // 1. 构建查询条件--模糊查询
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getUsername())) {
            wrapper.like(SysUser::getUsername, request.getUsername());
        }
        if (StringUtils.hasText(request.getNickname())) {
            wrapper.like(SysUser::getNickname, request.getNickname());
        }
        // 先通过角色名查询出角色编码
        if (StringUtils.hasText(request.getRoleName())) {
            SysRole roles = roleMapper.selectOne(
                    new LambdaQueryWrapper<SysRole>().like(SysRole::getRoleName, request.getRoleName()));
            if (roles != null) {
                wrapper.like(SysUser::getRoleName, roles.getRoleCode());
            }
        }

        // 2. 分页查询
        int pageNum = request.getPageNum() != null ? request.getPageNum() : 1;
        int pageSize = request.getPageSize() != null ? request.getPageSize() : 10;
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        IPage<SysUser> userPage = userMapper.selectPage(page, wrapper);

        // 3. 批量查询角色中文名
        List<SysUser> users = userPage.getRecords();
        Map<String, String> roleNameMap = new HashMap<>();
        if (!users.isEmpty()) {
            List<String> roleCodes = users.stream()
                    .map(SysUser::getRoleName)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            if (!roleCodes.isEmpty()) {
                roleNameMap = roleMapper.selectList(
                        new LambdaQueryWrapper<SysRole>().in(SysRole::getRoleCode, roleCodes)
                ).stream().collect(Collectors.toMap(SysRole::getRoleCode, SysRole::getRoleName));
            }
        }

        // 4. 转换为 UserVo
        final Map<String, String> finalRoleNameMap = roleNameMap;
        List<UserVo> records = users.stream().map(user -> {
            UserVo dto = new UserVo();
            BeanUtils.copyProperties(user, dto);
            dto.setRoleCode(user.getRoleName());
            if (user.getRoleName() != null) {
                dto.setRoleName(finalRoleNameMap.getOrDefault(user.getRoleName(), user.getRoleName()));
            }
            return dto;
        }).collect(Collectors.toList());

        // 5. 封装响应
        UserResponse response = new UserResponse();
        response.setTotal((int) userPage.getTotal());
        response.setPages((int) userPage.getPages());
        response.setSize((int) userPage.getSize());
        response.setCurrent((int) userPage.getCurrent());
        response.setRecords(records);

        return response;
    }

    /**
     * 根据id查询用户信息
     * @param id
     * @return
     */
    @Override
    public UserVo getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        UserVo dto = new UserVo();
        dto.setId(user.getId());
        dto.setRoleName(user.getRoleName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setNickname(user.getNickname());
        dto.setUsername(user.getUsername());
        dto.setStatus(user.getStatus());
        dto.setCreateTime(user.getCreateTime());
        return dto;
    }

    /**
     * 新增用户
     * @param insertUser
     * @return
     */
    @Override
    public Long insertUser(InsertUser insertUser) {
        //1.先判断用户名是否已存在
        SysUser userByName = userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, insertUser.getUsername()));
        if (userByName != null) {
            throw new RuntimeException("用户名已经存在");
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(insertUser, user);
        //先根据角色名查询出角色编码
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleName, insertUser.getRoleName()));
        if (role == null) {
            throw new RuntimeException("该角色不存在");
        }
        user.setRoleName(role.getRoleCode());
        user.setPasswordHash(passwordEncoder.encode(insertUser.getPassword()));
        int insert = userMapper.insert(user);
        return insert > 0 ? user.getId() : null;
    }

    /**
     * 修改用户
     * @param updateUserDto
     * @return
     */
    @Override
    public int updateById(Long id,UpdateUserDto updateUserDto) {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(updateUserDto, user);
        user.setId(id);
        int update = userMapper.updateById(user);
        return update;
    }

    /**
     * 重置密码
     * @param id
     * @return
     */

    @Override
    public int updatePassword(Long id) {
        String newPassword = "123456";
        int update = userMapper.update(null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, id)
                        .set(SysUser:: getPasswordHash,passwordEncoder.encode(newPassword))
        );
        return update;
    }

    /**
     * 修改用户状态
     * @param id
     * @return
     */
    @Override
    public int updateStatusById(Long id) {
        SysUser user = userMapper.selectById(id);
        //状态取反
        int newStatus = user.getStatus() == 1 ? 0 : 1;
        user.setStatus(newStatus);
        int update = userMapper.updateById(user);
        return update;
    }
    /**
     * 获取所有角色用于展示模糊查询板块的角色选择
     * @return
     */
    @Override
    public List<RoleVo> getAllRoles() {

        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 1);  // 只返回启用的角色
        List<SysRole> roles = roleMapper.selectList(wrapper);

        return roles.stream().map(role -> {
            RoleVo dto = new RoleVo();
            BeanUtils.copyProperties(role, dto);
            return dto;
        }).collect(Collectors.toList());
    }

}
