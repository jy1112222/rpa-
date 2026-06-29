package com.example.rpaapi.controller.dto;

import com.example.rpacore.entity.AuditRules;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 审核规则DTO - 用于返回格式转换
 */
@Data
public class AuditRulesDTO {
    
    private Long id;
    private String quotaName;
    private String indicatorCodes;
    private List<String> conditions;
    private String quotaCalculation;
    private String resultVarName;
    private String calculatedResult;
    private String outputTemplate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    /**
     * 从实体转换为DTO
     */
    public static AuditRulesDTO fromEntity(AuditRules entity) {
        AuditRulesDTO dto = new AuditRulesDTO();
        dto.setId(entity.getId());
        dto.setQuotaName(entity.getQuotaName());
        
        dto.setIndicatorCodes(entity.getIndicatorCodes());
        
        // 将换行分隔的字符串转换为数组
        if (entity.getConditions() != null && !entity.getConditions().isEmpty()) {
            dto.setConditions(Arrays.asList(entity.getConditions().split("\n")));
        }
        
        dto.setQuotaCalculation(entity.getQuotaCalculation());
        dto.setResultVarName(entity.getResultVarName());
        dto.setCalculatedResult(entity.getCalculatedResult());
        dto.setOutputTemplate(entity.getOutputTemplate());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        return dto;
    }
}