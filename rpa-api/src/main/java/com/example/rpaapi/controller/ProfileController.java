package com.example.rpaapi.controller;

import com.example.rpacommon.vo.profile.PersonalInfoVo;
import com.example.rpacommon.dto.profile.UpdatePasswordDto;
import com.example.rpacommon.dto.profile.UpdatePersonInfoDto;
import com.example.rpacommon.response.Result;
import com.example.rpacore.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProfileController {
    @Autowired
    private ProfileService profileService;
    /**
     * 获取用户个人信息
     * @return
     */
    @GetMapping("/profile")
    public Result<PersonalInfoVo> profile() {
        PersonalInfoVo personalInfo = profileService.getPersonalInfo();
        return Result.success(personalInfo,"success");
    }

    /**
     * 更新用户个人信息
     * @return
     */
    @PutMapping("/profile")
    public Result<String> updatePersonInfo(@RequestBody UpdatePersonInfoDto updatePersonInfoDto) {
        int update = profileService.updatePersonInfo(updatePersonInfoDto);
        return update > 0 ? Result.success("更新用户个人信息成功") : Result.error("更新用户个人信息失败");
    }

    /**
     * 修改密码
     * @return
     */
    @PutMapping("/profile/password")
    public Result<String> updatePassword(@RequestBody UpdatePasswordDto updatePasswordDto) {
        int update = profileService.updatePassword(updatePasswordDto);
        return update > 0 ? Result.success("修改密码成功") : Result.error("修改密码失败");
    }
}
