package com.example.rpacore.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据查询表实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("rpa_data_query")
public class RpaDataQuery {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("task_id")
    private Long taskId;

    @TableField("tax_no")
    private String taxNo;

    @TableField("enterprise_name")
    private String enterpriseName;

    @TableField("tax_area_id")
    private Long taxAreaId;

    @TableField("business_data")
    private String businessData;

    @TableField("data_status")
    private String dataStatus;

    @TableLogic
    private Integer deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
