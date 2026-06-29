package com.example.rpacore.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacore.entity.IndicatorData;

/**
 * 指标数据Service接口
 */
public interface IndicatorDataService extends IService<IndicatorData> {

    /**
     * 分页查询指标数据列表
     * @param page 页码
     * @param size 每页数量
     * @param keyword 搜索关键词（匹配指标名称或编码）
     * @return 分页数据
     */
    IPage<IndicatorData> pageIndicators(int page, int size, String keyword);

    /**
     * 根据ID查询指标数据
     * @param id 指标ID
     * @return 指标数据实体
     */
    IndicatorData getById(Long id);

    /**
     * 新增指标数据
     * @param indicatorData 指标数据实体
     * @return 创建的指标数据实体
     */
    IndicatorData createIndicator(IndicatorData indicatorData);

    /**
     * 更新指标数据
     * @param id 指标ID
     * @param indicatorData 指标数据实体
     */
    void updateIndicator(Long id, IndicatorData indicatorData);

    /**
     * 删除指标数据
     * @param id 指标ID
     * @return 是否删除成功（如果被引用则返回false）
     */
    boolean deleteIndicator(Long id);

    /**
     * 检查指标编码是否已存在
     * @param indicatorCode 指标编码
     * @return 是否存在
     */
    boolean existsByCode(String indicatorCode);

    /**
     * 检查指标编码是否已存在（排除指定ID）
     * @param indicatorCode 指标编码
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean existsByCode(String indicatorCode, Long excludeId);
}