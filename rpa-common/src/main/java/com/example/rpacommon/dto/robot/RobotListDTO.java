package com.example.rpacommon.dto.robot;

import lombok.Data;

@Data
public class RobotListDTO {
    private String robotName;
    private String robotCode;
    private Integer status;
    private Integer pageNum;
    private Integer pageSize;
}
