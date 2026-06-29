package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.rpacore.entity.RpaDataCollection;
import com.example.rpacore.mapper.RpaDataCollectionMapper;
import com.example.rpacore.service.IndicatorCalculateService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 指标计算服务实现类
 */
@Service
public class IndicatorCalculateServiceImpl implements IndicatorCalculateService {

    private static final Logger logger = LoggerFactory.getLogger(IndicatorCalculateServiceImpl.class);
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private RpaDataCollectionMapper rpaDataCollectionMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public BigDecimal calculate(Long taskId, Integer indicatorType) {
        logger.info("开始计算指标, taskId={}, indicatorType={}", taskId, indicatorType);
        
        // 从rpa_data_collection表查询数据
        LambdaQueryWrapper<RpaDataCollection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RpaDataCollection::getTaskId, taskId);
        RpaDataCollection dataCollection = rpaDataCollectionMapper.selectOne(queryWrapper);
        if (dataCollection == null || dataCollection.getRawData() == null) {
            logger.warn("未找到任务数据, taskId={}", taskId);
            return BigDecimal.ZERO;
        }
        
        String rawData = dataCollection.getRawData();
        logger.debug("获取到的rawData长度={}", rawData.length());
        
        try {
            JsonNode rootNode = objectMapper.readTree(rawData);
            JsonNode invoicesNode = rootNode.get("invoices");
            
            if (invoicesNode == null || !invoicesNode.isArray()) {
                logger.warn("invoices数组不存在或为空");
                return BigDecimal.ZERO;
            }
            
            List<InvoiceData> validInvoices = parseInvoices(invoicesNode);
            logger.info("解析到有效发票数量={}", validInvoices.size());
            
            if (validInvoices.isEmpty()) {
                return BigDecimal.ZERO;
            }
            
            switch (indicatorType) {
                case 1:
                    return calculateTotalSales(validInvoices);
                case 2:
                    return calculateFluctuationCoefficient(validInvoices);
                default:
                    logger.warn("未知的指标类型: {}", indicatorType);
                    return BigDecimal.ZERO;
            }
        } catch (Exception e) {
            logger.error("计算指标时发生异常", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 解析发票数据，过滤有效发票（销项且正常状态）
     */
    private List<InvoiceData> parseInvoices(JsonNode invoicesNode) {
        List<InvoiceData> invoices = new ArrayList<>();
        for (JsonNode invoiceNode : invoicesNode) {
            String sign = invoiceNode.has("sign") ? invoiceNode.get("sign").asText() : "";
            String state = invoiceNode.has("state") ? invoiceNode.get("state").asText() : "";
            
            // 只处理销项且状态正常的发票
            if ("销项".equals(sign) && "正常".equals(state)) {
                String invoiceTime = invoiceNode.has("invoiceTime") ? invoiceNode.get("invoiceTime").asText() : "";
                String jshjText = invoiceNode.has("jshjText") ? invoiceNode.get("jshjText").asText() : "0";
                
                try {
                    LocalDateTime dateTime = LocalDateTime.parse(invoiceTime, DATE_TIME_FORMATTER);
                    BigDecimal amount = parseAmount(jshjText);
                    invoices.add(new InvoiceData(dateTime, amount));
                } catch (Exception e) {
                    logger.debug("解析发票记录失败, invoiceTime={}, jshjText={}", invoiceTime, jshjText);
                }
            }
        }
        return invoices;
    }

    /**
     * 解析金额字符串，去除逗号分隔符
     */
    private BigDecimal parseAmount(String amountStr) {
        if (amountStr == null || amountStr.isEmpty()) {
            return BigDecimal.ZERO;
        }
        String cleaned = amountStr.replace(",", "").replace("，", "");
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * 计算销项总额
     */
    private BigDecimal calculateTotalSales(List<InvoiceData> invoices) {
        return invoices.stream()
                .map(InvoiceData::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 计算波动系数（标准差/均值）
     */
    private BigDecimal calculateFluctuationCoefficient(List<InvoiceData> invoices) {
        if (invoices.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        // 计算均值
        BigDecimal total = invoices.stream()
                .map(InvoiceData::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal mean = total.divide(BigDecimal.valueOf(invoices.size()), 6, RoundingMode.HALF_UP);
        
        if (mean.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        // 计算标准差
        BigDecimal sumSquaredDiff = invoices.stream()
                .map(invoice -> {
                    BigDecimal diff = invoice.getAmount().subtract(mean);
                    return diff.multiply(diff);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal variance = sumSquaredDiff.divide(BigDecimal.valueOf(invoices.size()), 6, RoundingMode.HALF_UP);
        double stdDev = Math.sqrt(variance.doubleValue());
        
        // 计算波动系数 = 标准差 / 均值
        BigDecimal stdDevBD = BigDecimal.valueOf(stdDev);
        return stdDevBD.divide(mean, 6, RoundingMode.HALF_UP);
    }

    /**
     * 发票数据内部类
     */
    private static class InvoiceData {
        private final LocalDateTime dateTime;
        private final BigDecimal amount;

        public InvoiceData(LocalDateTime dateTime, BigDecimal amount) {
            this.dateTime = dateTime;
            this.amount = amount;
        }

        public LocalDateTime getDateTime() {
            return dateTime;
        }

        public BigDecimal getAmount() {
            return amount;
        }
    }
}
