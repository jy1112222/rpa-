package com.example.rpacommon.dto.processes;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class SaveProcessStepsDTO {
    @NotNull(message = "流程编码不能为空")
    private String processCode;

    private List<StepItem> steps;  // 可以为空列表

    @Data
    public static class StepItem {
        @NotNull(message = "步骤顺序不能为空")
        private Integer stepOrder;
        private String stepName;
        private String stepType;
        private String codeContent;
    }
}