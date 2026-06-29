package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.query.QueryQueryDTO;
import com.example.rpacommon.vo.query.QueryDetailVO;
import com.example.rpacommon.vo.query.QueryPageVO;
import com.example.rpacommon.vo.query.QueryRecordVO;
import com.example.rpacore.entity.RpaDataQuery;
import com.example.rpacore.mapper.RpaDataQueryMapper;
import com.example.rpacore.service.RpaDataQueryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RpaDataQueryServiceImpl extends ServiceImpl<RpaDataQueryMapper, RpaDataQuery> implements RpaDataQueryService {
    @Override
    public QueryPageVO pageList(QueryQueryDTO queryDTO) {
        if (queryDTO == null) {
            queryDTO = new QueryQueryDTO();
        }

        // 1. 构建查询条件
        LambdaQueryWrapper<RpaDataQuery> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            QueryQueryDTO finalQueryDTO = queryDTO;
            wrapper.and(w -> w.like(RpaDataQuery::getTaxNo, finalQueryDTO.getKeyword())
                    .or()
                    .like(RpaDataQuery::getEnterpriseName, finalQueryDTO.getKeyword()));
        }
        if (queryDTO.getTaskId() != null) {
            wrapper.eq(RpaDataQuery::getTaskId, queryDTO.getTaskId());
        }
        if (queryDTO.getTaxAreaId() != null) {
            wrapper.eq(RpaDataQuery::getTaxAreaId, queryDTO.getTaxAreaId());
        }
        if (StringUtils.hasText(queryDTO.getDataStatus())) {
            wrapper.eq(RpaDataQuery::getDataStatus, queryDTO.getDataStatus());
        }
        if (queryDTO.getCreateTimeStart() != null) {
            wrapper.ge(RpaDataQuery::getCreateTime, queryDTO.getCreateTimeStart());
        }
        if (queryDTO.getCreateTimeEnd() != null) {
            wrapper.le(RpaDataQuery::getCreateTime, queryDTO.getCreateTimeEnd());
        }
        wrapper.orderByDesc(RpaDataQuery::getCreateTime); // 按创建时间倒序

        // 2. 分页查询
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<RpaDataQuery> page = new Page<>(pageNum, pageSize);
        IPage<RpaDataQuery> pageResult = baseMapper.selectPage(page, wrapper);

        // 3. 转换记录列表
        List<QueryRecordVO> records = pageResult.getRecords().stream()
                .map(entity -> {
                    QueryRecordVO vo = new QueryRecordVO();
                    BeanUtils.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());

        // 4. 组装分页结果
        QueryPageVO result = new QueryPageVO();
        result.setTotal(pageResult.getTotal());
        result.setPages(pageResult.getPages());
        result.setSize((long) pageResult.getSize());
        result.setCurrent(pageResult.getCurrent());
        result.setRecords(records);
        return result;
    }

    @Override
    public QueryDetailVO getDetail(Long id) {
        RpaDataQuery entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("查询数据不存在");
        }
        QueryDetailVO vo = new QueryDetailVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
