package com.example.rpacore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.rpacore.entity.AuditRules;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审核规则Mapper接口
 */
@Mapper
public interface AuditRulesMapper extends BaseMapper<AuditRules> {
}