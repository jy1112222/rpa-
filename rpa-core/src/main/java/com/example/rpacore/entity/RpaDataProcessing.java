package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据加工表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("rpa_data_processing")
public class RpaDataProcessing {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("parsing_id")
    private Long parsingId;

    @TableField("task_id")
    private Long taskId;

    @TableField("tax_no")
    private String taxNo;

    @TableField("enterprise_name")
    private String enterpriseName;

    @TableField("processed_data")
    private String processedData;

    @TableField("validation_result")
    private String validationResult;

    @TableField("processing_time")
    private LocalDateTime processingTime;

    private String status;

    @TableField("error_message")
    private String errorMessage;

    @TableLogic
    private Integer deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
