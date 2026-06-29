package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.collection.AddCollectionDTO;
import com.example.rpacommon.dto.collection.DataCollectionQueryDTO;
import com.example.rpacommon.vo.collection.CollectionDetailVO;
import com.example.rpacommon.vo.collection.CollectionRecordVO;
import com.example.rpacommon.vo.collection.CollectionStatisticsVO;
import com.example.rpacommon.vo.collection.DataCollectionPageVO;
import com.example.rpacore.entity.RpaDataCollection;
import com.example.rpacore.entity.Task;
import com.example.rpacore.mapper.RpaDataCollectionMapper;
import com.example.rpacore.mapper.TaskMapper;
import com.example.rpacore.service.RpaDataCollectionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RpaDataCollectionServiceImpl extends ServiceImpl<RpaDataCollectionMapper, RpaDataCollection> implements RpaDataCollectionService {

    @Autowired
    private TaskMapper taskMapper;
    /**
     * 获取数据采集结果列表
     * @param queryDTO 查询条件
     * @return 数据采集结果列表
     */
    @Override
    public DataCollectionPageVO pageList(DataCollectionQueryDTO queryDTO) {
        if (queryDTO == null) {
            queryDTO = new DataCollectionQueryDTO();
        }

        // 1. 构建查询条件（用于分页）
        LambdaQueryWrapper<RpaDataCollection> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getTaskId() != null) {
            wrapper.eq(RpaDataCollection::getTaskId, queryDTO.getTaskId());
        }
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            DataCollectionQueryDTO finalQueryDTO = queryDTO;
            wrapper.and(w -> w.like(RpaDataCollection::getTaxNo, finalQueryDTO.getKeyword())
                    .or()
                    .like(RpaDataCollection::getEnterpriseName, finalQueryDTO.getKeyword()));
        }
        if (StringUtils.hasText(queryDTO.getStatus())) {
            wrapper.eq(RpaDataCollection::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getCollectionTimeStart() != null) {
            wrapper.ge(RpaDataCollection::getCollectionTime, queryDTO.getCollectionTimeStart());
        }
        if (queryDTO.getCollectionTimeEnd() != null) {
            wrapper.le(RpaDataCollection::getCollectionTime, queryDTO.getCollectionTimeEnd());
        }
        wrapper.orderByDesc(RpaDataCollection::getCollectionTime); // 按采集时间倒序

        // 2. 分页查询
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<RpaDataCollection> page = new Page<>(pageNum, pageSize);
        IPage<RpaDataCollection> pageResult = baseMapper.selectPage(page, wrapper);

        // 3. 统计数据采集结果
        CollectionStatisticsVO statistics = new CollectionStatisticsVO();
        Long totalSuccess = baseMapper.selectCount(new LambdaQueryWrapper<RpaDataCollection>().eq(RpaDataCollection::getStatus, "collected"));
        statistics.setSuccess(totalSuccess);
        Long totalFailed = baseMapper.selectCount(new LambdaQueryWrapper<RpaDataCollection>().eq(RpaDataCollection::getStatus, "failed"));
        statistics.setFailed(totalFailed);
        Long totalCollecting = baseMapper.selectCount(new LambdaQueryWrapper<RpaDataCollection>().eq(RpaDataCollection::getStatus, "collecting"));
        statistics.setCollecting(totalCollecting);
        Long totalConnection = baseMapper.selectCount(null);
        statistics.setTotalCollection(totalConnection);


        // 5. 组装分页结果
        DataCollectionPageVO result = new DataCollectionPageVO();
        result.setTotal(pageResult.getTotal());
        result.setPages(pageResult.getPages());
        result.setSize((long) pageResult.getSize());
        result.setCurrent(pageResult.getCurrent());
        result.setStatistics(statistics);
        
        // 将 RpaDataCollection 实体列表转换为 CollectionRecordVO 列表
        List<CollectionRecordVO> recordVOS = pageResult.getRecords().stream()
                .map(collection -> {
                    CollectionRecordVO vo = new CollectionRecordVO();
                    BeanUtils.copyProperties(collection, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        result.setRecords(recordVOS);
        return result;
    }

    /**
     * 获取数据采集结果详情
     * @param id 数据采集结果ID
     * @return 数据采集结果详情
     */
    @Override
    public CollectionDetailVO getDetail(Long id) {
        RpaDataCollection entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("采集数据不存在");
        }
        CollectionDetailVO vo = new CollectionDetailVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * 添加数据采集结果
     * @param dto 数据采集结果信息
     */
    @Override
    public void addCollection(AddCollectionDTO dto) {
        RpaDataCollection entity = new RpaDataCollection();
        Task task = taskMapper.selectById(dto.getTaskId());
        BeanUtils.copyProperties(dto, entity);
        if(task == null){
            throw new RuntimeException("任务不存在,无法新增");
        }
        // 确保状态有默认值
        if (entity.getStatus() == null) {
            entity.setStatus("collected");
        }
        // 设置采集时间（若未传则使用当前时间）
        if (entity.getCollectionTime() == null) {
            entity.setCollectionTime(LocalDateTime.now());
        }
        baseMapper.insert(entity);
    }
}
