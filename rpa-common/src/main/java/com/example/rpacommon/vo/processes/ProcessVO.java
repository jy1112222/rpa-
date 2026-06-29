package com.example.rpacommon.vo.processes;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProcessVO {
    private Long id;
    private String processName;
    private String processCode;
    private String description;
    private Integer stepCount;//步骤数
    private Integer status;
    private LocalDateTime createTime;

}
