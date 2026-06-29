package com.example.rpacommon.dto.processes;

import lombok.Data;

@Data
public class ProcessListDTO {
    private String processName;
    private String processCode;
    private Integer  status;
    private Integer pageNum;
    private Integer pageSize;
}
