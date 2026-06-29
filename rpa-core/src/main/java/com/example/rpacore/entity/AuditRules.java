package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 审核规则表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("audit_rules")
public class AuditRules {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("quota_name")
    private String quotaName;

    @TableField("indicator_codes")
    private String indicatorCodes;

    @TableField("conditions")
    private String conditions;

    @TableField("quota_calculation")
    private String quotaCalculation;

    @TableField("result_var_name")
    private String resultVarName;

    @TableField("calculated_result")
    private String calculatedResult;

    @TableField("output_template")
    private String outputTemplate;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}