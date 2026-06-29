package com.example.rpaapi.controller;

import com.example.rpacommon.dto.processes.InsertProcessesDTO;
import com.example.rpacommon.dto.processes.ProcessListDTO;
import com.example.rpacommon.dto.processes.SaveProcessStepsDTO;
import com.example.rpacommon.dto.profile.StepsDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.processes.ProcessCodeAndNameVO;
import com.example.rpacommon.vo.processes.ProcessesListVO;
import com.example.rpacommon.vo.processes.StepsVO;
import com.example.rpacore.service.ProcessService;
import com.example.rpacore.service.ProcessStepService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProcessesController {
    @Autowired
    private ProcessService processService;
    @Autowired
    private ProcessStepService processStepService;
    /**
     * 获取流程列表
     */
    @PostMapping("/processes/list")
    public Result<ProcessesListVO> getProcessList(@RequestBody(required = false) ProcessListDTO processListDTO) {
        ProcessesListVO processesListVO1 = processService.getProcessList(processListDTO);
        return Result.success(processesListVO1);
    }
    /**
     * 添加流程
     */
    @PostMapping("/processes/create")
    public Result<String> insertProcess(@RequestBody InsertProcessesDTO insertProcessesDTO) {
        String processCode = processService.insertProcess(insertProcessesDTO);
        return Result.success(processCode);
    }
    /**
     * 编辑流程
     */
    @PutMapping("/processes/update/{id}")
    public Result updateProcess(@PathVariable Long id, @RequestBody InsertProcessesDTO updateProcessesDTO) {
        int update = processService.updateProcess(id,updateProcessesDTO);
        return update > 0?Result.success("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除流程
     */
    @DeleteMapping("/processes/delete/{id}")
    public Result deleteProcess(@PathVariable Long id) {
        boolean delete = processService.removeProcessById(id);
        return delete?Result.success("删除成功") : Result.error("删除失败");
    }
    /**
     * 获取单个流程的步骤数
     */
    @PostMapping("/processes/steps")
    public Result<List<StepsVO>> getProcessSteps(@RequestBody StepsDTO stepsDTO) {
       return Result.success(processStepService.getProcessSteps(stepsDTO));
    }
    /**
     * 添加流程步骤
     */
    @PostMapping("/processes/step/save")
    public Result saveProcessSteps(@RequestBody SaveProcessStepsDTO dto) {
        boolean result =processStepService.saveProcessSteps(dto);
        return result ? Result.success("保存成功") :Result.error("添加流程步骤失败");
    }

    /**
      * 删除流程步骤
      */
    @DeleteMapping("/processes/step/delete/{stepId}")
    public boolean deleteProcessSteps(@PathVariable("stepId") Long stepId) {
        return processStepService.deleteStepById(stepId);
    }
    /**
     * 获取流程编码和名称
     */
    @GetMapping("/processes/code")
    public Result<List<ProcessCodeAndNameVO>> getProcessCode() {
        return Result.success(processService.getProcessCode());
    }
}
