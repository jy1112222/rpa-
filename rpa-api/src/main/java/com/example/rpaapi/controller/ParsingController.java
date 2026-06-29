package com.example.rpaapi.controller;

import com.example.rpacommon.dto.parsing.ParsingQueryDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.parsing.ParsingDetailVO;
import com.example.rpacommon.vo.parsing.ParsingPageVO;
import com.example.rpacore.service.RpaDataParsingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/data/parsing")
public class ParsingController {
    @Autowired
    private RpaDataParsingService dataParsingService;
    /**
     * 分页查询解析列表
     */
    @PostMapping("/list")
    public Result<ParsingPageVO> list(@RequestBody(required = false) ParsingQueryDTO queryDTO) {
        ParsingPageVO result = dataParsingService.pageList(queryDTO);
        return Result.success(result);
    }
    /**
     * 获取解析结果详情
     * @param id 数据解析结果ID
     * @return 数据解析结果详情
     */
    @GetMapping("/detail/{id}")
    public Result<ParsingDetailVO> getDetail(@PathVariable Long id) {
        ParsingDetailVO vo = dataParsingService.getDetail(id);
        return Result.success(vo);
    }
    /**
     * 删除数据解析结果
     * @param id 数据解析结果ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(dataParsingService.removeById(id),"删除成功");
    }
}
