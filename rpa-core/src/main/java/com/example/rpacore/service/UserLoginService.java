package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.login.LoginRequest;
import com.example.rpacommon.vo.login.LoginResponse;
import com.example.rpacore.entity.SysUser;


public interface UserLoginService extends IService<SysUser> {
    LoginResponse Login(LoginRequest  request);
}
