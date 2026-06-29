package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.processes.SaveProcessStepsDTO;
import com.example.rpacommon.dto.profile.StepsDTO;
import com.example.rpacommon.vo.processes.StepsVO;
import com.example.rpacore.entity.ProcessStep;

import java.util.List;

public interface ProcessStepService extends IService<ProcessStep> {
    List<StepsVO> getProcessSteps(StepsDTO stepsDTO);

    //保存流程步骤
    boolean saveProcessSteps(SaveProcessStepsDTO dto);
    //删除单个流程步骤
    boolean deleteStepById(Long stepId);
}
