package com.example.rpaapi.controller;

import com.example.rpacommon.dto.query.QueryQueryDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.query.QueryDetailVO;
import com.example.rpacommon.vo.query.QueryPageVO;
import com.example.rpacore.service.RpaDataQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/data/query")
public class QueryController {
    @Autowired
    private RpaDataQueryService dataQueryService;

    @PostMapping("/list")
    public Result<QueryPageVO> list(@RequestBody(required = false)QueryQueryDTO queryDTO) {
        QueryPageVO result = dataQueryService.pageList(queryDTO);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<QueryDetailVO> getDetail(@PathVariable Long id) {
        QueryDetailVO vo = dataQueryService.getDetail(id);
        return Result.success(vo);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return dataQueryService.removeById(id)? Result.success("删除成功"): Result.error("删除失败");
    }
}
