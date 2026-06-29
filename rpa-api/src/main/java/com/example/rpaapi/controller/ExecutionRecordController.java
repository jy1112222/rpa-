package com.example.rpaapi.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.rpacommon.dto.executionRecord.ExecutionRecordListDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.executionRecord.ExecutionRecordVO;
import com.example.rpacommon.vo.executionRecord.RecordVO;
import com.example.rpacore.service.ExecutionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class ExecutionRecordController {
    @Autowired
    private ExecutionRecordService executionRecordService;

    /**
     * 分页查询
     */
    @PostMapping("/executions/list")
    public Result<IPage<ExecutionRecordVO>> getExecutionRecordList(@RequestBody(required = false) ExecutionRecordListDTO queryDTO){
        IPage<ExecutionRecordVO> pages = executionRecordService.page(queryDTO);
        return Result.success(pages);
    }
    /**
     * 查看记录详情
     */
    @GetMapping("/executions/detail")
    public Result<ExecutionRecordVO> getExecutionRecordDetail(@RequestParam String executionId){
        ExecutionRecordVO recordVO = executionRecordService.getRecordById(executionId);
        return Result.success(recordVO);
    }

    /**
     * 查看记录步骤
     * @param executionId
     * @return
     */
    @GetMapping("executions/detail/steps")
    public Result<RecordVO> getExecutionRecordDetailSteps(@RequestParam String executionId){
        RecordVO recordVO = executionRecordService.getRecordStepById(executionId);
        return Result.success(recordVO);
    }
}
