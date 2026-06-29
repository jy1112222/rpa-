package com.example.rpacommon.vo.processes;

import lombok.Data;

@Data
public class StepsVO {
    private Long id;
    private Integer stepOrder;
    private String stepName;
    private String stepType;
    private String codeContent;//代码内容
}
