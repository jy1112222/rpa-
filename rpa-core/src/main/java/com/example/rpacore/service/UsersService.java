package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.user.InsertUser;
import com.example.rpacommon.dto.user.UpdateUserDto;
import com.example.rpacommon.vo.user.RoleVo;
import com.example.rpacommon.vo.user.UserVo;
import com.example.rpacommon.dto.user.UserRequest;
import com.example.rpacommon.vo.user.UserResponse;
import com.example.rpacore.entity.SysUser;

import java.util.List;

public interface UsersService extends IService<SysUser> {
    UserResponse getUserInfo(UserRequest request);
    UserVo getUserById(Long id);
    Long insertUser(InsertUser insertUser);
    int updateById(Long id,UpdateUserDto updateUserDto);
    int updatePassword(Long id);
    int updateStatusById(Long id);
    List<RoleVo> getAllRoles();
}
