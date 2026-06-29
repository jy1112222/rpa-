package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据采集表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("rpa_data_collection")
public class RpaDataCollection {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("tax_no")
    private String taxNo;

    @TableField("enterprise_name")
    private String enterpriseName;

    @TableField("raw_data")
    private String rawData;

    @TableField("data_source")
    private String dataSource;

    @TableField("collection_time")
    private LocalDateTime collectionTime;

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