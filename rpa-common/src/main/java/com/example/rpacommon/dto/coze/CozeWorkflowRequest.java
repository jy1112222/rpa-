package com.example.rpacommon.dto.coze;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Coze工作流请求DTO
 */
@Data
public class CozeWorkflowRequest {
    
    private String workflow_id;
    
    private Parameters parameters;
    
    @Data
    public static class Parameters {
        @JsonProperty("Sale_jshj_sum")
        private BigDecimal saleJshjSum;
        
        @JsonProperty("cv")
        private Double cv;
    }
    
    public static CozeWorkflowRequest create(String workflowId, BigDecimal saleJshjSum, Double cv) {
        CozeWorkflowRequest request = new CozeWorkflowRequest();
        request.setWorkflow_id(workflowId);
        
        Parameters parameters = new Parameters();
        parameters.setSaleJshjSum(saleJshjSum);
        parameters.setCv(cv);
        request.setParameters(parameters);
        
        return request;
    }
}
