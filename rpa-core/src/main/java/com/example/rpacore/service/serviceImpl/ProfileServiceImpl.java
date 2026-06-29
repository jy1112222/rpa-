package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.vo.profile.PersonalInfoVo;
import com.example.rpacommon.dto.profile.UpdatePasswordDto;
import com.example.rpacommon.dto.profile.UpdatePersonInfoDto;
import com.example.rpacore.entity.SysRole;
import com.example.rpacore.entity.SysUser;
import com.example.rpacore.mapper.SysRoleMapper;
import com.example.rpacore.mapper.SysUserMapper;
import com.example.rpacore.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ProfileServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ProfileService {
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    /**
     * 获取用户个人信息
     * @return
     */
    @Override
    public PersonalInfoVo getPersonalInfo() {
        // 1、获取当前登录用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //2、根据用户名查询用户信息
        SysUser sysUser = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        //3.根据角色编码查询出角色名称
        SysRole sysRole = sysRoleMapper.selectOne(new QueryWrapper<SysRole>().eq("role_code", sysUser.getRoleName()));
        //4.将查询到的用户信息保存到dto中
        PersonalInfoVo personalInfoDto = new PersonalInfoVo();
        personalInfoDto.setId(sysUser.getId());
        personalInfoDto.setUsername(sysUser.getUsername());
        personalInfoDto.setNickname(sysUser.getNickname());
        personalInfoDto.setEmail(sysUser.getEmail());
        personalInfoDto.setPhone(sysUser.getPhone());
        personalInfoDto.setAvatarUrl(sysUser.getAvatarUrl());
        personalInfoDto.setRoleName(sysRole.getRoleName());
        personalInfoDto.setRoleCode(sysUser.getRoleName());
        personalInfoDto.setCreateTime(sysUser.getCreateTime());

        return personalInfoDto;
    }

    /**
     * 更新用户个人信息
     * @return
     */
    @Override
    public int updatePersonInfo(UpdatePersonInfoDto personalInfoDto) {
        //1.获取当前登录用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //2.构建修改条件
        SysUser sysUser = new SysUser();
        if(personalInfoDto.getNickname() != null){
            sysUser.setNickname(personalInfoDto.getNickname());
            System.out.println("真实名"+personalInfoDto.getNickname());
        }
        if(personalInfoDto.getPhone() != null){
            sysUser.setPhone(personalInfoDto.getPhone());
            System.out.println("手机号"+personalInfoDto.getPhone());
        }
        if(personalInfoDto.getEmail() != null){
            sysUser.setEmail(personalInfoDto.getEmail());
            System.out.println("邮箱"+personalInfoDto.getEmail());
        }
        if(personalInfoDto.getAvatarUrl() != null){
            sysUser.setAvatarUrl(personalInfoDto.getAvatarUrl());
        }
        //3.修改用户信息
        int update = sysUserMapper.update(sysUser, new QueryWrapper<SysUser>().eq("username", username));
        System.out.println(update);
        return update;
    }

    @Override
    public int updatePassword(UpdatePasswordDto updatePasswordDto) {
        //1.获取当前登录用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        //2.判断旧密码是否正确
        SysUser sysUser = sysUserMapper.selectOne(new QueryWrapper<SysUser>().eq("username", username));
        if(!passwordEncoder.matches(updatePasswordDto.getOldPassword(), sysUser.getPasswordHash())){
            return 0;
        }
        //3.判断新密码和确认密码是否一致
        if(!updatePasswordDto.getNewPassword().equals(updatePasswordDto.getConfirmPassword())){
            return 0;
        }
        //4.修改密码
        sysUser.setPasswordHash(passwordEncoder.encode(updatePasswordDto.getNewPassword()));
        int update = sysUserMapper.update(sysUser, new QueryWrapper<SysUser>().eq("username", username));
        return update;
    }

}
