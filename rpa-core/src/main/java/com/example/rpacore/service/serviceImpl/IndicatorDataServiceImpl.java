package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacore.entity.AuditRules;
import com.example.rpacore.entity.IndicatorData;
import com.example.rpacore.mapper.AuditRulesMapper;
import com.example.rpacore.mapper.IndicatorDataMapper;
import com.example.rpacore.service.IndicatorCalculateService;
import com.example.rpacore.service.IndicatorDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 指标数据Service实现类
 */
@Service
public class IndicatorDataServiceImpl extends ServiceImpl<IndicatorDataMapper, IndicatorData> implements IndicatorDataService {

    @Autowired
    private AuditRulesMapper auditRulesMapper;

    @Autowired
    private IndicatorCalculateService indicatorCalculateService;

    @Override
    public IPage<IndicatorData> pageIndicators(int page, int size, String keyword) {
        Page<IndicatorData> pageQuery = new Page<>(page, size);
        LambdaQueryWrapper<IndicatorData> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(w -> w.like(IndicatorData::getIndicatorName, keyword)
                    .or()
                    .like(IndicatorData::getIndicatorCode, keyword));
        }
        
        queryWrapper.orderByDesc(IndicatorData::getCreatedAt);
        return baseMapper.selectPage(pageQuery, queryWrapper);
    }

    @Override
    public IndicatorData getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public IndicatorData createIndicator(IndicatorData indicatorData) {
        indicatorData.setCreatedAt(LocalDateTime.now());
        indicatorData.setUpdatedAt(LocalDateTime.now());
        
        // 计算指标值
        Long taskId = indicatorData.getTaskId();
        String logicCode = indicatorData.getIndicatorLogic();
        Integer indicatorType = Integer.parseInt(logicCode);
        BigDecimal result = indicatorCalculateService.calculate(taskId, indicatorType);
        indicatorData.setIndicatorResult(result.toString());
        
        // 将数字转换为中文计算逻辑描述
        String logicDescription = convertLogicToDescription(indicatorType);
        indicatorData.setIndicatorLogic(logicDescription);
        
        baseMapper.insert(indicatorData);
        
        // 自动执行相关审核规则计算
        executeRelatedAuditRules(indicatorData.getIndicatorCode());
        
        return indicatorData;
    }
    
    /**
     * 将指标类型数字转换为中文描述
     * @param indicatorType 指标类型：1-销项总额，2-波动系数
     * @return 中文描述
     */
    private String convertLogicToDescription(Integer indicatorType) {
        switch (indicatorType) {
            case 1:
                return "近12个月销项总额 = Σ(价税合计)";
            case 2:
                return "近12个月销项波动系数 = 标准差/均值";
            default:
                return "未知计算逻辑";
        }
    }

    /**
     * 执行与指定指标相关的审核规则计算
     * @param indicatorCode 指标编码
     */
    private void executeRelatedAuditRules(String indicatorCode) {
        // 查找所有引用了该指标编码的审核规则
        LambdaQueryWrapper<AuditRules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(AuditRules::getIndicatorCodes, indicatorCode);
        List<AuditRules> rules = auditRulesMapper.selectList(queryWrapper);
        
        for (AuditRules rule : rules) {
            // 检查该审核规则的所有指标是否都已计算完成
            if (areAllIndicatorsCalculated(rule.getIndicatorCodes())) {
                // 执行工作流计算
                Map<String, Object> result = executeWorkflowForRule(rule);
                
                // 将计算结果保存到审核规则
                if (result != null && result.containsKey("calculatedResult")) {
                    rule.setCalculatedResult(result.get("calculatedResult").toString());
                    auditRulesMapper.updateById(rule);
                }
            }
        }
    }

    /**
     * 检查审核规则中的所有指标是否都已计算完成
     * @param indicatorCodes 指标编码列表（逗号分隔）
     * @return 是否所有指标都已计算完成
     */
    private boolean areAllIndicatorsCalculated(String indicatorCodes) {
        if (!StringUtils.hasText(indicatorCodes)) {
            return false;
        }
        
        String[] codes = indicatorCodes.split(",");
        for (String code : codes) {
            String trimmedCode = code.trim();
            LambdaQueryWrapper<IndicatorData> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(IndicatorData::getIndicatorCode, trimmedCode);
            IndicatorData indicator = baseMapper.selectOne(queryWrapper);
            
            // 如果指标不存在或结果为空或为0，则认为未计算完成
            if (indicator == null || !StringUtils.hasText(indicator.getIndicatorResult())) {
                return false;
            }
            
            try {
                BigDecimal result = new BigDecimal(indicator.getIndicatorResult());
                if (result.compareTo(BigDecimal.ZERO) == 0) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 执行审核规则的计算
     * @param rule 审核规则
     * @return 计算结果
     */
    private Map<String, Object> executeWorkflowForRule(AuditRules rule) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String indicatorCodes = rule.getIndicatorCodes();
            if (!StringUtils.hasText(indicatorCodes)) {
                result.put("error", "未配置指标编码");
                return result;
            }
            
            // 收集所有指标值
            Map<String, Object> params = new HashMap<>();
            String[] codes = indicatorCodes.split(",");
            for (String code : codes) {
                String trimmedCode = code.trim();
                LambdaQueryWrapper<IndicatorData> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(IndicatorData::getIndicatorCode, trimmedCode);
                IndicatorData indicator = baseMapper.selectOne(queryWrapper);
                
                if (indicator != null && StringUtils.hasText(indicator.getIndicatorResult())) {
                    try {
                        BigDecimal value = new BigDecimal(indicator.getIndicatorResult());
                        params.put(trimmedCode, value.doubleValue());
                    } catch (NumberFormatException e) {
                        params.put(trimmedCode, indicator.getIndicatorResult());
                    }
                }
            }
            
            result.put("inputData", params);
            
            // 使用简单计算逻辑（贷款额度 = 销项总额 * (1 - 波动系数) * 0.8）
            if (params.containsKey("Sale_jshj_sum") && params.containsKey("cv")) {
                double saleSum = ((Number) params.get("Sale_jshj_sum")).doubleValue();
                double cv = ((Number) params.get("cv")).doubleValue();
                double loanAmount = saleSum * (1 - cv) * 0.8;
                result.put("calculatedResult", loanAmount);
                result.put("workflowResult", "使用内置计算逻辑");
            } else {
                result.put("error", "缺少必要的指标值（Sale_jshj_sum 和 cv）");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", "计算失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public void updateIndicator(Long id, IndicatorData indicatorData) {
        IndicatorData existing = baseMapper.selectById(id);
        if (existing != null) {
            indicatorData.setId(id);
            indicatorData.setCreatedAt(existing.getCreatedAt());
            indicatorData.setUpdatedAt(LocalDateTime.now());
            baseMapper.updateById(indicatorData);
        }
    }

    @Override
    public boolean deleteIndicator(Long id) {
        // 检查是否被审核规则引用
        LambdaQueryWrapper<AuditRules> queryWrapper = new LambdaQueryWrapper<>();
        IndicatorData indicator = baseMapper.selectById(id);
        if (indicator != null) {
            queryWrapper.like(AuditRules::getIndicatorCodes, indicator.getIndicatorCode());
            if (auditRulesMapper.exists(queryWrapper)) {
                return false; // 被引用，无法删除
            }
        }
        baseMapper.deleteById(id);
        return true;
    }

    @Override
    public boolean existsByCode(String indicatorCode) {
        LambdaQueryWrapper<IndicatorData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IndicatorData::getIndicatorCode, indicatorCode);
        return baseMapper.exists(queryWrapper);
    }

    @Override
    public boolean existsByCode(String indicatorCode, Long excludeId) {
        LambdaQueryWrapper<IndicatorData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IndicatorData::getIndicatorCode, indicatorCode)
                   .ne(excludeId != null, IndicatorData::getId, excludeId);
        return baseMapper.exists(queryWrapper);
    }
}