package com.example.rpacommon.dto.task;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InsertTaskDTO {
    @NotNull(message="机器人编码不能为空")
    private String robotCode;
    private String taskName;
    @NotNull(message="流程编码不能为空")
    private String processCode;
    private String taxNo;
    private String enterpriseName;
    private Integer priority;
    private String remark;

}
