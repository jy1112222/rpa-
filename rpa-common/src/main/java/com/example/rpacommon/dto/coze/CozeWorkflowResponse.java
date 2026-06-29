package com.example.rpacommon.dto.coze;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Coze工作流响应DTO
 */
@Data
public class CozeWorkflowResponse {
    
    private Integer code;
    private String msg;
    
    /**
     * data字段是JSON字符串，需要二次解析
     */
    private String data;
    
    private String execute_id;
    
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return code != null && code == 0 && data != null && !data.isEmpty();
    }
    
    /**
     * 获取工作流输出结果（从data字段解析）
     */
    public WorkflowOutput getWorkflowOutput() {
        if (data == null || data.isEmpty()) {
            return null;
        }
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode dataNode = mapper.readTree(data);
            
            WorkflowOutput output = new WorkflowOutput();
            
            // 解析 is_loanable
            JsonNode isLoanableNode = dataNode.get("is_loanable");
            if (isLoanableNode != null) {
                if (isLoanableNode.isBoolean()) {
                    output.setIS_loanable(isLoanableNode.asBoolean() ? "是" : "否");
                } else {
                    output.setIS_loanable(isLoanableNode.asText());
                }
            }
            
            // 解析 loan_limit
            JsonNode loanLimitNode = dataNode.get("loan_limit");
            if (loanLimitNode != null) {
                if (loanLimitNode.isNumber()) {
                    output.setLoan_limit(new BigDecimal(loanLimitNode.asText()));
                } else {
                    try {
                        output.setLoan_limit(new BigDecimal(loanLimitNode.asText()));
                    } catch (Exception e) {
                        output.setLoan_limit(BigDecimal.ZERO);
                    }
                }
            }
            
            // 解析 reason (注意是reason不是str_reason)
            JsonNode reasonNode = dataNode.get("reason");
            if (reasonNode != null) {
                output.setStr_reason(reasonNode.asText());
            }
            
            return output;
        } catch (JsonProcessingException e) {
            return null;
        }
    }
    
    /**
     * 工作流输出结果
     */
    @Data
    public static class WorkflowOutput {
        private String IS_loanable;
        private BigDecimal loan_limit;
        private String str_reason;
    }
}
