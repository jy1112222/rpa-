package com.example.rpacore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacore.entity.AuditRules;

import java.util.List;
import java.util.Map;

/**
 * 审核规则Service接口
 */
public interface AuditRulesService extends IService<AuditRules> {

    /**
     * 分页查询审核规则列表
     * @param page 页码
     * @param size 每页数量
     * @param quotaName 额度名称（可选，用于搜索）
     * @return 分页数据
     */
    IPage<AuditRules> pageAuditRules(int page, int size, String quotaName);

    /**
     * 根据ID查询审核规则
     * @param id 审核规则ID
     * @return 审核规则实体
     */
    AuditRules getById(Long id);

    /**
     * 新增审核规则
     * @param auditRules 审核规则实体
     * @return 创建的审核规则实体
     */
    AuditRules createAuditRule(AuditRules auditRules);

    /**
     * 更新审核规则
     * @param id 审核规则ID
     * @param auditRules 审核规则实体
     */
    void updateAuditRule(Long id, AuditRules auditRules);

    /**
     * 删除审核规则
     * @param id 审核规则ID
     */
    void deleteAuditRule(Long id);

    /**
     * 获取指标列表（用于多选下拉）
     * @return 指标选项列表
     */
    List<Map<String, Object>> getIndicatorOptions();

    /**
     * 执行指标计算
     * @param id 审核规则ID
     * @param inputData 输入数据
     * @return 计算结果
     */
    Map<String, Object> calculate(Long id, Map<String, Object> inputData);

    /**
     * 检查指标是否被审核规则引用
     * @param indicatorCode 指标编码
     * @return 是否被引用
     */
    boolean isIndicatorReferenced(String indicatorCode);
}