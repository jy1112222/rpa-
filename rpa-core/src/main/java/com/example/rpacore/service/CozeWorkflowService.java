package com.example.rpacore.service;

import com.example.rpacommon.dto.coze.CozeWorkflowResponse;

import java.math.BigDecimal;

/**
 * Coze工作流服务接口
 */
public interface CozeWorkflowService {
    
    /**
     * 调用Coze工作流计算贷款额度
     * @param saleJshjSum 销项总额
     * @param cv 波动系数
     * @return 工作流响应结果
     */
    CozeWorkflowResponse callWorkflow(BigDecimal saleJshjSum, Double cv);
    
    /**
     * 调用Coze工作流计算贷款额度（使用指定的工作流ID）
     * @param workflowId 工作流ID
     * @param saleJshjSum 销项总额
     * @param cv 波动系数
     * @return 工作流响应结果
     */
    CozeWorkflowResponse callWorkflow(String workflowId, BigDecimal saleJshjSum, Double cv);
}