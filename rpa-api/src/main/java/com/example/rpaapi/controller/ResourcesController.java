package com.example.rpaapi.controller;

import com.example.rpacommon.dto.resources.InsertResourceDTO;
import com.example.rpacommon.dto.resources.ResourcesListDTO;
import com.example.rpacommon.response.Result;
import com.example.rpacommon.vo.resources.ResourceListTreeVO;
import com.example.rpacommon.vo.resources.ResourceVO;
import com.example.rpacore.service.SysResourcesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
public class ResourcesController {
    @Autowired
    private SysResourcesService resourcesService;

    /**
     * 获取资源列表
     * @return
     */
    @PostMapping("/resourceList")
    public Result<?> resources(@RequestBody(required = false) ResourcesListDTO resourcesListDTO) {
        if(resourcesListDTO == null){
            resourcesListDTO = new ResourcesListDTO();
        }
        // 1. 判断是否返回树形结构
        if (Boolean.TRUE.equals(resourcesListDTO.getTree()) || resourcesListDTO.getTree() == null) {
            List<ResourceListTreeVO> tree = resourcesService.getResourceTreeList(resourcesListDTO);
            // 显式指定泛型类型
            return Result.success(tree);
        } else {
            List<ResourceVO> list = resourcesService.getResourceList(resourcesListDTO);
            // 显式指定泛型类型
            return Result.success(list);
        }
    }
    /**
     * 新增资源
     * @param insertResourceDTO
     * @return
     */
    @PostMapping("/resources")
    public Result<Long> insertResource(@RequestBody InsertResourceDTO insertResourceDTO) {
        Long resourceId = resourcesService.insertResource(insertResourceDTO);
        return Result.success(resourceId,"资源创建成功");
    }
    /**
     * 修改资源
     * @param id
     * @param insertResourceDTO
     * @return
     */
    @PutMapping("/resources/{id}")
    public Result updateResource(@PathVariable Long id, @RequestBody InsertResourceDTO insertResourceDTO){
        int update = resourcesService.updateResource(id, insertResourceDTO);
        return update > 0 ? Result.success("更新成功") : Result.error("更新失败");
    }
    /**
     * 删除资源
     * @param id
     * @return
     */
    @DeleteMapping("/resources/{id}")
    public Result deleteResource(@PathVariable Long id){
        int removeById = resourcesService.deleteResource(id);
        return removeById > 0? Result.success("删除成功") : Result.error("删除失败");
    }


}
