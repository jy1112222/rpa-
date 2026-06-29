package com.example.rpaapi.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.rpacommon.response.Result;
import com.example.rpacore.entity.IndicatorData;
import com.example.rpacore.service.IndicatorDataService;
import com.example.rpacore.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 指标数据控制器
 */
@RestController
@RequestMapping("/indicators")
@RequiredArgsConstructor
public class IndicatorDataController {

    private final IndicatorDataService indicatorDataService;
    private final TaskService taskService;

    /**
     * 分页查询指标列表
     */
    @GetMapping
    public Result<IPage<IndicatorData>> getIndicatorList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        
        IPage<IndicatorData> result = indicatorDataService.pageIndicators(page, size, keyword);
        return Result.success(result, "success");
    }

    /**
     * 新增指标
     */
    @PostMapping
    public Result<IndicatorData> createIndicator(@RequestBody IndicatorData indicatorData) {
        // 检查指标编码是否已存在
        if (indicatorDataService.existsByCode(indicatorData.getIndicatorCode())) {
            Result<IndicatorData> result = new Result<>();
            result.setCode(400);
            result.setMsg("指标编码已存在");
            result.setTimestamp(System.currentTimeMillis());
            return result;
        }
        
        IndicatorData created = indicatorDataService.createIndicator(indicatorData);
        return Result.success(created, "新增成功");
    }

    /**
     * 编辑指标
     */
    @PutMapping("/{id}")
    public Result<Void> updateIndicator(
            @PathVariable Long id,
            @RequestBody IndicatorData indicatorData) {
        
        // 检查指标编码是否与其他指标重复
        IndicatorData existing = indicatorDataService.getById(id);
        if (existing == null) {
            Result<Void> result = new Result<>();
            result.setCode(404);
            result.setMsg("指标不存在");
            result.setTimestamp(System.currentTimeMillis());
            return result;
        }
        
        if (!existing.getIndicatorCode().equals(indicatorData.getIndicatorCode()) && 
            indicatorDataService.existsByCode(indicatorData.getIndicatorCode())) {
            Result<Void> result = new Result<>();
            result.setCode(400);
            result.setMsg("指标编码已存在");
            result.setTimestamp(System.currentTimeMillis());
            return result;
        }
        
        indicatorDataService.updateIndicator(id, indicatorData);
        return Result.success("修改成功");
    }

    /**
     * 删除指标
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteIndicator(@PathVariable Long id) {
        IndicatorData existing = indicatorDataService.getById(id);
        if (existing == null) {
            Result<Void> result = new Result<>();
            result.setCode(404);
            result.setMsg("指标不存在");
            result.setTimestamp(System.currentTimeMillis());
            return result;
        }
        
        boolean deleted = indicatorDataService.deleteIndicator(id);
        if (!deleted) {
            Result<Void> result = new Result<>();
            result.setCode(400);
            result.setMsg("该指标已被审核规则引用，无法删除");
            result.setTimestamp(System.currentTimeMillis());
            return result;
        }
        
        return Result.success("删除成功");
    }

    /**
     * 获取数据查询任务列表（用于下拉选择）
     */
    @GetMapping("/tasks")
    public Result<List<Map<String, Object>>> getTasks() {
        List<Map<String, Object>> tasks = taskService.list().stream()
                .map(task -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", task.getId());
                    map.put("taskName", task.getTaskName());
                    return map;
                })
                .collect(Collectors.toList());
        return Result.success(tasks, "success");
    }
}
