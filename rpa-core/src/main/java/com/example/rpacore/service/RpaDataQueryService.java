package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.query.QueryQueryDTO;
import com.example.rpacommon.vo.query.QueryDetailVO;
import com.example.rpacommon.vo.query.QueryPageVO;
import com.example.rpacore.entity.RpaDataQuery;

public interface RpaDataQueryService extends IService<RpaDataQuery> {
    QueryPageVO pageList(QueryQueryDTO queryDTO);

    QueryDetailVO getDetail(Long id);
}
