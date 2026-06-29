package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.vo.profile.PersonalInfoVo;
import com.example.rpacommon.dto.profile.UpdatePasswordDto;
import com.example.rpacommon.dto.profile.UpdatePersonInfoDto;
import com.example.rpacore.entity.SysUser;

public interface ProfileService extends IService<SysUser> {
    //获取个人信息
    PersonalInfoVo getPersonalInfo();
    //更新个人信息
    int updatePersonInfo(UpdatePersonInfoDto updatePersonInfoDto);
    //修改密码
    int updatePassword(UpdatePasswordDto updatePasswordDto);
}
