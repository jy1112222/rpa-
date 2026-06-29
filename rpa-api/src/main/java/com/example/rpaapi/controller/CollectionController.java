package com.example.rpaapi.controller;

import com.example.rpacommon.dto.collection.AddCollectionDTO;
import com.example.rpacommon.dto.collection.DataCollectionQueryDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.collection.CollectionDetailVO;
import com.example.rpacommon.vo.collection.DataCollectionPageVO;
import com.example.rpacore.service.RpaDataCollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class CollectionController {
    @Autowired
    private RpaDataCollectionService rpaDataCollectionService;
    @PostMapping("/data/collection/list")
    public Result<DataCollectionPageVO> list(@RequestBody(required = false) DataCollectionQueryDTO queryDTO) {
        return Result.success(rpaDataCollectionService.pageList(queryDTO));
    }
    /**
     * 获取数据采集详情
     * @param id 数据采集结果ID
     * @return 数据采集结果详情
     */
    @GetMapping("/data/collection/detail/{id}")
    public Result<CollectionDetailVO> getDetail(@PathVariable Long id) {
        CollectionDetailVO vo = rpaDataCollectionService.getDetail(id);
        return Result.success(vo);
    }
    /**
     * 删除数据采集结果
     * @param id 数据采集结果ID
     * @return 删除结果
     */
    @DeleteMapping("/data/collection/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return rpaDataCollectionService.removeById(id) ? Result.success("删除成功") : Result.error("删除失败");
    }
    /**
     * 新增数据采集
     * @param dto 新增数据采集参数
     * @return 新增结果
     */
    @PostMapping("/data/collection/add")
    public Result<Void> addCollection(@RequestBody AddCollectionDTO dto) {
        rpaDataCollectionService.addCollection(dto);
        return Result.success("新增成功");
    }

}
