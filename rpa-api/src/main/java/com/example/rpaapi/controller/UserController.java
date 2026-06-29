package com.example.rpaapi.controller;

import com.example.rpacommon.dto.user.InsertUser;
import com.example.rpacommon.dto.user.UpdateUserDto;
import com.example.rpacommon.vo.user.RoleVo;
import com.example.rpacommon.vo.user.UserVo;
import com.example.rpacommon.dto.user.UserRequest;
import com.example.rpacommon.vo.user.UserResponse;
import com.example.rpacommon.response.Result;
import com.example.rpacore.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    @Autowired
    private UsersService usersService;
    /**
     * 查询用户列表(包括模糊查询)
     * @param request
     * @return
     */
    @PostMapping("/usersList")
    public Result<UserResponse> userList(@RequestBody(required = false) UserRequest  request) {
        UserResponse userResponse = usersService.getUserInfo(request);
        return userResponse!= null ? Result.success(userResponse,"success") :Result.success(userResponse,"查询失败");
    }
    /**
     * 获取单个用户id
     * @param id
     * @return
     */
    @GetMapping("/users/{id}")
    public Result<UserVo> getUserById(@PathVariable("id") Long id) {
        UserVo user = usersService.getUserById(id);
        return user != null ? Result.success(user,"success") : Result.success(user,"查询失败");
    }
    /**
     * 新增用户
     * @param insertUser
     * @return
     */
    @PostMapping("/users")
    public Result<Long> insertUser(@RequestBody InsertUser insertUser) {
        Long userId = usersService.insertUser(insertUser);
        return userId != null ? Result.success(userId, "新增用户成功") : Result.error("新增用户失败");
    }

    /**
     * 修改用户
     * @param id
     * @param updateUserDto
     * @return
     */
    @PutMapping("/users/{id}")
    public Result<String> updateUser(@PathVariable("id") Long id, @RequestBody UpdateUserDto updateUserDto) {
        int update = usersService.updateById(id,updateUserDto);
        return update > 0 ? Result.success("更新成功") : Result.error("更新失败");
    }
    /**
     *重置用户密码
     * @param id
     * @return
     */
    @PutMapping("/users/{id}/reset-password")
    public Result<String> resetPassword(@PathVariable("id") Long id) {
        int update = usersService.updatePassword(id);
        return update > 0 ? Result.success("重置成功") : Result.error("重置失败");
    }
    /**
     * 删除用户
     * @param id
     * @return
     */
    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable("id") Long id) {
        boolean delete = usersService.removeById(id);
        return delete ? Result.success("删除成功") : Result.error("删除失败");
    }
    /**
     * 修改用户状态
     * @param id
     * @return
     */
    @PostMapping("/users/{id}/status")
    public Result<String> updateUserStatus(@PathVariable("id") Long id) {
        int update = usersService.updateStatusById(id);
        return update > 0 ? Result.success("修改成功") : Result.error("修改失败");
    }
    /**
     * 获取所有的角色名用于前端展示角色选项
     * @return
     */
    @GetMapping("/users/roles")
    public Result<List<RoleVo>>getAllRoles() {
        List<RoleVo> roles = usersService.getAllRoles();
        return roles != null ? Result.success(roles,"success"): Result.success("查询失败");
    }
}
