package com.example.rpacommon.dto.processes;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InsertProcessesDTO {
    @NotNull
    private String processName;
    @NotNull
    private String processCode;
    private String description;
    private Integer status;
}
