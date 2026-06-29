package com.example.rpacore.service.serviceImpl;

import com.example.rpacommon.dto.coze.CozeWorkflowRequest;
import com.example.rpacommon.dto.coze.CozeWorkflowResponse;
import com.example.rpacore.service.CozeWorkflowService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

/**
 * Coze工作流服务实现类
 */
@Service
public class CozeWorkflowServiceImpl implements CozeWorkflowService {

    private static final Logger logger = LoggerFactory.getLogger(CozeWorkflowServiceImpl.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${coze.api.url}")
    private String cozeApiUrl;

    @Value("${coze.api.workflow-id}")
    private String defaultWorkflowId;

    @Value("${coze.api.token}")
    private String cozeApiToken;

    @Value("${coze.api.timeout:30000}")
    private int timeout;

    @Override
    public CozeWorkflowResponse callWorkflow(BigDecimal saleJshjSum, Double cv) {
        return callWorkflow(defaultWorkflowId, saleJshjSum, cv);
    }

    @Override
    public CozeWorkflowResponse callWorkflow(String workflowId, BigDecimal saleJshjSum, Double cv) {
        logger.info("开始调用Coze工作流, workflowId={}, saleJshjSum={}, cv={}", workflowId, saleJshjSum, cv);

        try {
            CozeWorkflowRequest request = CozeWorkflowRequest.create(workflowId, saleJshjSum, cv);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(cozeApiToken);

            HttpEntity<CozeWorkflowRequest> requestEntity = new HttpEntity<>(request, headers);

            // 打印实际发送的JSON请求体
            try {
                String requestJson = objectMapper.writeValueAsString(request);
                logger.info("发送Coze API请求, url={}, JSON请求体={}", cozeApiUrl, requestJson);
            } catch (Exception e) {
                logger.info("发送Coze API请求, url={}, request={}", cozeApiUrl, request);
            }

            // 先获取原始响应字符串
            ResponseEntity<String> stringResponse = restTemplate.exchange(
                    cozeApiUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (!stringResponse.getStatusCode().is2xxSuccessful()) {
                logger.error("Coze API调用失败, statusCode={}", stringResponse.getStatusCode());
                return createErrorResponse("API调用失败, 状态码: " + stringResponse.getStatusCode());
            }

            String responseBody = stringResponse.getBody();
            logger.info("Coze API返回原始响应: {}", responseBody);

            // 尝试解析JSON
            try {
                CozeWorkflowResponse response = objectMapper.readValue(responseBody, CozeWorkflowResponse.class);
                
                if (response.isSuccess()) {
                    logger.info("Coze工作流调用成功, response={}", response);
                    return response;
                } else {
                    logger.warn("Coze工作流返回失败, code={}, msg={}", response.getCode(), response.getMsg());
                    return createErrorResponse("工作流执行失败: " + response.getMsg());
                }
            } catch (Exception e) {
                logger.error("解析Coze响应JSON失败, 原始响应: {}", responseBody, e);
                return createErrorResponse("解析响应失败: " + e.getMessage());
            }

        } catch (RestClientException e) {
            logger.error("调用Coze API时发生网络异常", e);
            return createErrorResponse("网络异常: " + e.getMessage());
        } catch (Exception e) {
            logger.error("调用Coze API时发生未知异常", e);
            return createErrorResponse("系统异常: " + e.getMessage());
        }
    }

    /**
     * 创建错误响应
     */
    private CozeWorkflowResponse createErrorResponse(String errorMsg) {
        CozeWorkflowResponse response = new CozeWorkflowResponse();
        response.setCode(-1);
        response.setMsg(errorMsg);
        return response;
    }
}