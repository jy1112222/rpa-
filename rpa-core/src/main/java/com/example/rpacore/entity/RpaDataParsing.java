package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据解析表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("rpa_data_parsing")
public class RpaDataParsing {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("collection_id")
    private Long collectionId;

    @TableField("task_id")
    private Long taskId;

    @TableField("tax_no")
    private String taxNo;

    @TableField("enterprise_name")
    private String enterpriseName;

    @TableField("parsed_data")
    private String parsedData;

    @TableField("parsing_time")
    private LocalDateTime parsingTime;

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
