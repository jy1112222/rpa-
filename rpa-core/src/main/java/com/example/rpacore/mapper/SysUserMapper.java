package com.example.rpacore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.rpacore.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
//    /**
//     * 根据角色编码列表统计用户数量
//     * @param roleCodes 角色编码列表（如 ["ADMIN", "USER"]）
//     * @return Map<角色编码, 用户数量>
//     */
//    Map<String, Integer> countUsersByRoleCodes(@Param("roleCodes") List<String> roleCodes);
}
