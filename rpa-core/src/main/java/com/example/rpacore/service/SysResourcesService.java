package com.example.rpacore.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.rpacommon.dto.resources.InsertResourceDTO;
import com.example.rpacommon.dto.resources.ResourcesListDTO;
import com.example.rpacommon.vo.resources.ResourceListTreeVO;
import com.example.rpacommon.vo.resources.ResourceVO;
import com.example.rpacommon.vo.role.SimpleResourceTreeNode;
import com.example.rpacore.entity.SysResource;
import org.apache.ibatis.annotations.Insert;

import java.util.List;

public interface SysResourcesService extends IService<SysResource> {
    //获取资源树--扁平结构
    List<ResourceVO> getResourceList(ResourcesListDTO resourcesListDTO);
    //获取资源树--树状结构
    List<ResourceListTreeVO> getResourceTreeList(ResourcesListDTO resourcesListDTO);
    //新增资源
    Long insertResource(InsertResourceDTO insertResourceDTO);
    //修改资源
    int updateResource(Long id, InsertResourceDTO insertResourceDTO);
    //删除资源（包括子资源）
    int deleteResource(Long id);
    // 新增的精简树方法
    List<SimpleResourceTreeNode> getSimpleResourceTree(ResourcesListDTO dto);
}
