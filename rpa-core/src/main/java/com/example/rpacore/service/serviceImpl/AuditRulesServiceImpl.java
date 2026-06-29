package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacore.entity.AuditRules;
import com.example.rpacore.entity.IndicatorData;
import com.example.rpacore.mapper.AuditRulesMapper;
import com.example.rpacore.mapper.IndicatorDataMapper;
import com.example.rpacore.service.AuditRulesService;
import com.example.rpacore.service.CozeWorkflowService;
import com.example.rpacommon.dto.coze.CozeWorkflowResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审核规则Service实现类
 */
@Service
public class AuditRulesServiceImpl extends ServiceImpl<AuditRulesMapper, AuditRules> implements AuditRulesService {

    private static final Logger logger = LoggerFactory.getLogger(AuditRulesServiceImpl.class);

    @Autowired
    private IndicatorDataMapper indicatorDataMapper;

    @Autowired
    private CozeWorkflowService cozeWorkflowService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 分页查询
     * @param page 页码
     * @param size 每页数量
     * @param quotaName 额度名称（可选，用于搜索）
     * @return
     */
    @Override
    public IPage<AuditRules> pageAuditRules(int page, int size, String quotaName) {
        Page<AuditRules> pageQuery = new Page<>(page, size);
        LambdaQueryWrapper<AuditRules> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(quotaName)) {
            queryWrapper.and(w -> w.like(AuditRules::getQuotaName, quotaName)
                    .or()
                    .like(AuditRules::getIndicatorCodes, quotaName));
        }
        
        queryWrapper.orderByDesc(AuditRules::getCreatedAt);
        return baseMapper.selectPage(pageQuery, queryWrapper);
    }

    @Override
    public AuditRules getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public AuditRules createAuditRule(AuditRules auditRules) {
        auditRules.setCreatedAt(LocalDateTime.now());
        auditRules.setUpdatedAt(LocalDateTime.now());
        
        // 在保存审核规则前，先执行额度计算
        calculateQuota(auditRules);
        
        baseMapper.insert(auditRules);
        return auditRules;
    }

    /**
     * 计算贷款额度
     * @param auditRules 审核规则
     */
    private void calculateQuota(AuditRules auditRules) {
        String indicatorCodes = auditRules.getIndicatorCodes();
        if (!StringUtils.hasText(indicatorCodes)) {
            logger.warn("审核规则未指定指标编码");
            return;
        }
        
        logger.info("开始计算审核规则额度, indicatorCodes={}", indicatorCodes);
        
        // 收集指标值
        Map<String, BigDecimal> indicatorValues = new HashMap<>();
        BigDecimal saleJshjSum = null;
        Double cv = null;
        String[] codes = indicatorCodes.split(",");
        
        for (String code : codes) {
            String trimmedCode = code.trim();
            LambdaQueryWrapper<IndicatorData> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(IndicatorData::getIndicatorCode, trimmedCode);
            IndicatorData indicator = indicatorDataMapper.selectOne(queryWrapper);
            
            if (indicator == null) {
                logger.warn("未找到指标, indicatorCode={}", trimmedCode);
                auditRules.setCalculatedResult("{\"error\":\"未找到指标: " + trimmedCode + "\"}");
                return;
            }
            
            if (!StringUtils.hasText(indicator.getIndicatorResult())) {
                logger.warn("指标未计算, indicatorCode={}", trimmedCode);
                auditRules.setCalculatedResult("{\"error\":\"指标未计算: " + trimmedCode + "\"}");
                return;
            }
            
            try {
                BigDecimal value = new BigDecimal(indicator.getIndicatorResult());
                indicatorValues.put(trimmedCode.toLowerCase(), value);
                
                if ("Sale_jshj_sum".equals(trimmedCode) || "priceSum".equals(trimmedCode)) {
                    saleJshjSum = value;
                } else if ("cv".equals(trimmedCode)) {
                    cv = value.doubleValue();
                }
                
                logger.debug("指标值, indicatorCode={}, value={}", trimmedCode, value);
                
            } catch (NumberFormatException e) {
                logger.error("解析指标值失败, indicatorCode={}, indicatorResult={}", trimmedCode, indicator.getIndicatorResult(), e);
                auditRules.setCalculatedResult("{\"error\":\"指标值格式错误: " + trimmedCode + "\"}");
                return;
            }
        }
        
        // 判断是否包含Sale_jshj_sum和cv指标
        boolean hasLoanIndicators = saleJshjSum != null && cv != null;
        
        if (hasLoanIndicators) {
            // 调用Coze工作流计算贷款额度
            try {
                logger.info("调用Coze工作流, saleJshjSum={}, cv={}", saleJshjSum, cv);
                CozeWorkflowResponse response = cozeWorkflowService.callWorkflow(saleJshjSum, cv);
                
                if (response.isSuccess()) {
                    CozeWorkflowResponse.WorkflowOutput output = response.getWorkflowOutput();
                    logger.info("工作流请求参数：{}",response);
                    if (output != null) {
                        // 将工作流输出结果封装成JSON
                        Map<String, Object> result = new HashMap<>();
                        result.put("IS_loanable", output.getIS_loanable());
                        result.put("loan_limit", output.getLoan_limit());
                        result.put("str_reason", output.getStr_reason());
                        
                        String resultJson = objectMapper.writeValueAsString(result);
                        auditRules.setCalculatedResult(resultJson);
                        
                        logger.info("Coze工作流调用成功, result={}", resultJson);
                    } else {
                        logger.warn("Coze工作流返回的输出为空");
                        auditRules.setCalculatedResult("{\"error\":\"工作流返回的输出为空\"}");
                    }
                } else {
                    logger.warn("Coze工作流调用失败, code={}, msg={}", response.getCode(), response.getMsg());
                    
                    // 使用降级方案：简单计算
                    double loanAmount = saleJshjSum.doubleValue() * (1 - cv) * 0.8;
                    Map<String, Object> fallbackResult = new HashMap<>();
                    fallbackResult.put("IS_loanable", "是");
                    fallbackResult.put("loan_limit", loanAmount);
                    fallbackResult.put("str_reason", "Coze工作流调用失败，使用降级计算方案: " + response.getMsg());
                    
                    String resultJson = objectMapper.writeValueAsString(fallbackResult);
                    auditRules.setCalculatedResult(resultJson);
                    
                    logger.info("使用降级方案计算, result={}", resultJson);
                }
                
            } catch (Exception e) {
                logger.error("调用Coze工作流时发生异常", e);
                
                // 使用降级方案：简单计算
                try {
                    double loanAmount = saleJshjSum.doubleValue() * (1 - cv) * 0.8;
                    Map<String, Object> fallbackResult = new HashMap<>();
                    fallbackResult.put("IS_loanable", "是");
                    fallbackResult.put("loan_limit", loanAmount);
                    fallbackResult.put("str_reason", "系统异常，使用降级计算方案: " + e.getMessage());
                    
                    String resultJson = objectMapper.writeValueAsString(fallbackResult);
                    auditRules.setCalculatedResult(resultJson);
                    
                    logger.info("使用降级方案计算, result={}", resultJson);
                } catch (Exception ex) {
                    logger.error("降级方案计算失败", ex);
                    auditRules.setCalculatedResult("{\"error\":\"系统异常: " + e.getMessage() + "\"}");
                }
            }
        } else {
            // 如果不是贷款额度计算，使用自定义公式计算
            String quotaCalculation = auditRules.getQuotaCalculation();
            if (StringUtils.hasText(quotaCalculation)) {
                try {
                    BigDecimal result = evaluateExpression(quotaCalculation, indicatorValues);
                    String resultVarName = auditRules.getResultVarName();
                    
                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put(resultVarName, result.doubleValue());
                    resultMap.put("calculationLogic", quotaCalculation);
                    
                    String resultJson = objectMapper.writeValueAsString(resultMap);
                    auditRules.setCalculatedResult(resultJson);
                    
                    logger.info("使用自定义公式计算成功, result={}", resultJson);
                } catch (Exception e) {
                    logger.error("公式计算失败", e);
                    auditRules.setCalculatedResult("{\"error\":\"公式计算失败: " + e.getMessage() + "\"}");
                }
            } else {
                // 将所有指标值保存为JSON结果
                try {
                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put("indicators", indicatorValues);
                    
                    String resultJson = objectMapper.writeValueAsString(resultMap);
                    auditRules.setCalculatedResult(resultJson);
                    
                    logger.info("保存指标值成功, result={}", resultJson);
                } catch (Exception e) {
                    logger.error("保存指标值失败", e);
                    auditRules.setCalculatedResult("{\"error\":\"保存指标值失败: " + e.getMessage() + "\"}");
                }
            }
        }
    }
    
    /**
     * 简单表达式求值
     * @param expression 表达式字符串
     * @param variables 变量映射
     * @return 计算结果
     */
    private BigDecimal evaluateExpression(String expression, Map<String, BigDecimal> variables) {
        // 简单实现：替换变量后，如果是纯数字则直接解析
        try {
            String evalExpr = expression;
            for (Map.Entry<String, BigDecimal> entry : variables.entrySet()) {
                evalExpr = evalExpr.replace(entry.getKey(), entry.getValue().toString());
            }
            
            // 尝试直接解析为数字
            return new BigDecimal(evalExpr);
        } catch (Exception e) {
            logger.warn("表达式解析失败，返回0，expression={}", expression);
            return BigDecimal.ZERO;
        }
    }

    @Override
    public void updateAuditRule(Long id, AuditRules auditRules) {
        AuditRules existing = baseMapper.selectById(id);
        if (existing != null) {
            auditRules.setId(id);
            auditRules.setCreatedAt(existing.getCreatedAt());
            auditRules.setUpdatedAt(LocalDateTime.now());
            baseMapper.updateById(auditRules);
        }
    }

    @Override
    public void deleteAuditRule(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> getIndicatorOptions() {
        List<IndicatorData> indicators = indicatorDataMapper.selectList(null);
        List<Map<String, Object>> options = new ArrayList<>();
        
        for (IndicatorData indicator : indicators) {
            Map<String, Object> option = new HashMap<>();
            option.put("code", indicator.getIndicatorCode());
            option.put("name", indicator.getIndicatorName());
            options.add(option);
        }
        
        return options;
    }

    @Override
    public Map<String, Object> calculate(Long id, Map<String, Object> inputData) {
        AuditRules auditRules = baseMapper.selectById(id);
        Map<String, Object> result = new HashMap<>();
        
        if (auditRules != null) {
            // 简单实现：返回审核规则信息和输入数据
            result.put("ruleId", id);
            result.put("quotaName", auditRules.getQuotaName());
            result.put("inputData", inputData);
            result.put("calculationLogic", auditRules.getQuotaCalculation());
            result.put("resultVarName", auditRules.getResultVarName());
            // 实际计算逻辑需要根据业务规则实现
        }
        
        return result;
    }

    @Override
    public boolean isIndicatorReferenced(String indicatorCode) {
        LambdaQueryWrapper<AuditRules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(AuditRules::getIndicatorCodes, indicatorCode);
        return baseMapper.exists(queryWrapper);
    }
}