package com.example.rpacore.service;

import java.math.BigDecimal;

/**
 * 指标计算服务接口
 */
public interface IndicatorCalculateService {

    /**
     * 计算指标值
     * @param taskId 任务ID
     * @param indicatorType 指标类型：1-销项总额，2-波动系数
     * @return 计算结果
     */
    BigDecimal calculate(Long taskId, Integer indicatorType);
}
