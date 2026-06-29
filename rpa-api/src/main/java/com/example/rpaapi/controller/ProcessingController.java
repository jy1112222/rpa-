package com.example.rpaapi.controller;

import com.example.rpacommon.dto.processing.ProcessingQueryDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.processing.ProcessingDetailVO;
import com.example.rpacommon.vo.processing.ProcessingPageVO;
import com.example.rpacore.service.RpaDataProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/data/processing")
public class ProcessingController {
    @Autowired
    private RpaDataProcessingService dataProcessingService;
    @PostMapping("/list")
    public Result<ProcessingPageVO> list(@RequestBody(required = false) ProcessingQueryDTO queryDTO) {
        ProcessingPageVO result = dataProcessingService.pageList(queryDTO);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<ProcessingDetailVO> getDetail(@PathVariable Long id) {
        ProcessingDetailVO vo = dataProcessingService.getDetail(id);
        return Result.success(vo);
    }
    /**
     * 删除
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return dataProcessingService.removeById(id) ? Result.success("删除成功") : Result.error("删除失败");
    }
}
