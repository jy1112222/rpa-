package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.collection.AddCollectionDTO;
import com.example.rpacommon.dto.collection.DataCollectionQueryDTO;
import com.example.rpacommon.vo.collection.CollectionDetailVO;
import com.example.rpacommon.vo.collection.DataCollectionPageVO;
import com.example.rpacore.entity.RpaDataCollection;

public interface RpaDataCollectionService extends IService<RpaDataCollection> {
    DataCollectionPageVO pageList(DataCollectionQueryDTO queryDTO);
    //获取数据详情
    CollectionDetailVO getDetail(Long id);

    //新增
    void addCollection(AddCollectionDTO dto);
}
