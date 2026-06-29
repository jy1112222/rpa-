package com.example.rpaapi.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.rpaapi.controller.dto.AuditRulesDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacore.entity.AuditRules;
import com.example.rpacore.service.AuditRulesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 审核规则控制器
 */
@RestController
@RequestMapping("/audit-rules")
public class AuditRulesController {

    @Autowired
    private AuditRulesService auditRulesService;

    /**
     * 分页查询审核规则列表
     */
    @GetMapping
    public Result<Map<String, Object>> getAuditRuleList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        
        IPage<AuditRules> pageResult = auditRulesService.pageAuditRules(page, size, keyword);
        
        // 将实体列表转换为DTO列表
        List<AuditRulesDTO> records = pageResult.getRecords().stream()
                .map(AuditRulesDTO::fromEntity)
                .collect(Collectors.toList());
        
        // 构建返回结果
        Map<String, Object> result = Map.of(
                "total", pageResult.getTotal(),
                "pages", pageResult.getPages(),
                "current", pageResult.getCurrent(),
                "records", records
        );
        
        return Result.success(result,"success");
    }

    /**
     * 新增审核规则
     */
    @PostMapping
    public Result<List<AuditRulesDTO>> createAuditRule(@RequestBody Map<String, Object> request) {
        AuditRules auditRules = new AuditRules();
        
        // 设置额度名称
        auditRules.setQuotaName((String) request.get("quotaName"));
        
        // 处理指标编码列表
        List<String> indicatorCodes = (List<String>) request.get("indicatorCodes");
        auditRules.setIndicatorCodes(String.join(",", indicatorCodes));
        
        // 处理判断条件列表
        List<String> conditions = (List<String>) request.get("conditions");
        if (conditions == null || conditions.isEmpty()) {
            return Result.error("判断逻辑至少需要一个分支");
        }
        auditRules.setConditions(String.join("\n", conditions));
        
        // 设置其他字段
        auditRules.setQuotaCalculation((String) request.get("quotaCalculation"));
        auditRules.setResultVarName((String) request.get("resultVarName"));
        auditRules.setOutputTemplate((String) request.get("outputTemplate"));
        
        AuditRules created = auditRulesService.createAuditRule(auditRules);
        return Result.success(List.of(AuditRulesDTO.fromEntity(created)), "新增成功");
    }

    /**
     * 编辑审核规则
     */
    @PutMapping("/{id}")
    public Result<List<AuditRulesDTO>> updateAuditRule(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        
        AuditRules auditRules = new AuditRules();
        
        // 设置额度名称
        auditRules.setQuotaName((String) request.get("quotaName"));
        
        // 处理指标编码列表
        List<String> indicatorCodes = (List<String>) request.get("indicatorCodes");
        auditRules.setIndicatorCodes(String.join(",", indicatorCodes));
        
        // 处理判断条件列表
        List<String> conditions = (List<String>) request.get("conditions");
        auditRules.setConditions(String.join("\n", conditions));
        
        // 设置其他字段
        auditRules.setQuotaCalculation((String) request.get("quotaCalculation"));
        auditRules.setResultVarName((String) request.get("resultVarName"));
        auditRules.setOutputTemplate((String) request.get("outputTemplate"));
        
        auditRulesService.updateAuditRule(id, auditRules);
        
        // 查询更新后的记录并返回DTO格式
        AuditRules updatedRule = auditRulesService.getById(id);
        return Result.success(List.of(AuditRulesDTO.fromEntity(updatedRule)), "修改成功");
    }

    /**
     * 删除审核规则
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteAuditRule(@PathVariable Long id) {
        AuditRules existing = auditRulesService.getById(id);
        if (existing == null) {
            return Result.error("审核规则不存在");
        }
        
        auditRulesService.deleteAuditRule(id);
        return Result.success("删除成功");
    }

    /**
     * 获取指标列表（用于多选下拉）
     */
    @GetMapping("/indicators")
    public Result<List<Map<String, Object>>> getIndicatorOptions() {
        List<Map<String, Object>> indicators = auditRulesService.getIndicatorOptions();
        return Result.success(indicators, "success");
    }

    /**
     * 执行指标计算
     */
    @PostMapping("/{id}/calculate")
    public Result<Map<String, Object>> calculate(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        
        @SuppressWarnings("unchecked")
        Map<String, Object> inputData = (Map<String, Object>) request.get("inputData");
        Map<String, Object> result = auditRulesService.calculate(id, inputData);
        return Result.success(result, "计算成功");
    }
}
