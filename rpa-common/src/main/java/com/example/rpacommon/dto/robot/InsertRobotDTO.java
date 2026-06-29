package com.example.rpacommon.dto.robot;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InsertRobotDTO {
    @NotNull
    private String robotName;
    @NotNull
    private String robotCode;
    private String type;
    private String description;
    private Integer status;
}
