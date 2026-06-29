package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.resources.InsertResourceDTO;
import com.example.rpacommon.dto.resources.ResourcesListDTO;
import com.example.rpacommon.vo.login.ResourceTreeNode;
import com.example.rpacommon.vo.resources.ResourceListTreeVO;
import com.example.rpacommon.vo.resources.ResourceVO;
import com.example.rpacommon.vo.role.SimpleResourceTreeNode;
import com.example.rpacore.entity.SysResource;
import com.example.rpacore.mapper.SysResourceMapper;
import com.example.rpacore.service.SysResourcesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysResourcesServiceImpl extends ServiceImpl<SysResourceMapper, SysResource> implements SysResourcesService {

    @Autowired
    private SysResourceMapper baseMapper;
    /**
     *获取资源树--扁平状态
     * @param resourcesListDTO
     * @return
     */
    @Override
    public List<ResourceVO> getResourceList(ResourcesListDTO resourcesListDTO) {
        if(resourcesListDTO ==  null){
            resourcesListDTO = new ResourcesListDTO();
        }
        //1.构建查询条件
        LambdaQueryWrapper<SysResource> queryWrapper = new LambdaQueryWrapper<>();
        if(resourcesListDTO.getResourceName() != null){
            queryWrapper.like(SysResource::getResourceName,resourcesListDTO.getResourceName());
        }
        if(resourcesListDTO.getResourceType() != null){
            queryWrapper.eq(SysResource::getResourceType,resourcesListDTO.getResourceType());
        }

//        // 判断是否有模糊查询条件，
//        boolean hasFilter = StringUtils.hasText(resourcesListDTO.getResourceName())
//                || resourcesListDTO.getResourceType() != null;
//
        //2.查询数据
        List<SysResource> sysResources = this.list(queryWrapper);
        List<ResourceVO> resourceVOS = sysResources.stream()
                .map(sysResource -> {
            ResourceVO resourceVO = new ResourceVO();
            resourceVO.setId(sysResource.getId());
            resourceVO.setResourceCode(sysResource.getResourceCode());
            resourceVO.setResourceName(sysResource.getResourceName());
            resourceVO.setResourceType(sysResource.getResourceType());
            resourceVO.setParentId(sysResource.getParentId());
            resourceVO.setPath(sysResource.getPath());
            resourceVO.setIcon(sysResource.getIcon());
            resourceVO.setSortOrder(sysResource.getSortOrder());
            resourceVO.setStatus(sysResource.getStatus());
            return resourceVO;
        }).toList();
        return resourceVOS;
    }

    /**
     * 获取资源树--树形结构
     * @param resourcesListDTO
     * @return
     */
    @Override
    public List<ResourceListTreeVO> getResourceTreeList(ResourcesListDTO resourcesListDTO) {
        if (resourcesListDTO == null) {
            resourcesListDTO = new ResourcesListDTO();
        }

        // 构建查询条件
        LambdaQueryWrapper<SysResource> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(resourcesListDTO.getResourceName())) {
            queryWrapper.like(SysResource::getResourceName, resourcesListDTO.getResourceName());
        }
        if (resourcesListDTO.getResourceType() != null) {
            queryWrapper.eq(SysResource::getResourceType, resourcesListDTO.getResourceType());
        }
        queryWrapper.orderByAsc(SysResource::getSortOrder);

        // 查询匹配的资源
        List<SysResource> matchedResources = this.list(queryWrapper);
        if (matchedResources.isEmpty()) {
            return Collections.emptyList();
        }

        // 判断是否有模糊查询条件
        boolean hasFilter = StringUtils.hasText(resourcesListDTO.getResourceName())
                || resourcesListDTO.getResourceType() != null;

        if (hasFilter) {
            // 有查询条件时，需要收集所有相关资源ID（匹配资源 + 祖先 + 后代）
            Set<Long> allResourceIds = new HashSet<>();
            for (SysResource resource : matchedResources) {
                // 添加自身
                allResourceIds.add(resource.getId());
                // 向上收集祖先节点
                Long parentId = resource.getParentId();
                while (parentId != null && parentId != 0) {
                    allResourceIds.add(parentId);
                    // 查询父节点（这里需要再次查询数据库，但资源层级通常不深，可接受）
                    SysResource parent = baseMapper.selectById(parentId);
                    if (parent == null) break;
                    parentId = parent.getParentId();
                }
            }

            collectDescendants(matchedResources, allResourceIds);

            // 批量查询所有需要展示的资源
            List<SysResource> allResources = baseMapper.selectBatchIds(allResourceIds);

            // 构建树形结构（只包含这些节点）
            return buildTree(allResources);
        } else {
            // 无查询条件时，返回完整树形结构
            List<SysResource> allResources = this.list(new LambdaQueryWrapper<SysResource>().orderByAsc(SysResource::getSortOrder));
            return buildTree(allResources);
        }
    }

    /**
     * 递归收集所有后代节点ID
     */
    private void collectDescendants(List<SysResource> resources, Set<Long> idSet) {
        // 为了效率，先根据当前资源ID查询其所有直接子节点（一次性查询所有子节点，避免逐个查询）
        List<Long> currentIds = resources.stream().map(SysResource::getId).collect(Collectors.toList());
        if (currentIds.isEmpty()) return;

        // 查询所有父级ID在当前列表中的资源（即当前资源的子节点）
        List<SysResource> children = baseMapper.selectList(
                new LambdaQueryWrapper<SysResource>().in(SysResource::getParentId, currentIds)
        );
        if (!children.isEmpty()) {
            // 添加子节点ID
            children.forEach(child -> idSet.add(child.getId()));
            // 递归收集子节点的子节点
            collectDescendants(children, idSet);
        }
    }

    /**
     * 构建树形结构（通用方法）
     */
    private List<ResourceListTreeVO> buildTree(List<SysResource> allResources) {
        // 先转换为 Map<id, 节点>，便于快速查找
        Map<Long, ResourceListTreeVO> nodeMap = allResources.stream()
                .collect(Collectors.toMap(
                        SysResource::getId,
                        this::convertToTreeNode,
                        (existing, replacement) -> existing
                ));

        List<ResourceListTreeVO> roots = new ArrayList<>();
        for (SysResource res : allResources) {
            ResourceListTreeVO node = nodeMap.get(res.getId());
            if (res.getParentId() == 0L) {
                roots.add(node);
            } else {
                ResourceListTreeVO parent = nodeMap.get(res.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(node);
                } else {
                    // 父节点不在集合中（理论上不会，因为我们收集了祖先），作为根节点处理
                    roots.add(node);
                }
            }
        }

        // 排序
        roots.forEach(this::sortChildren);
        return roots;
    }

    /**
     * 递归排序子节点
     */
    private void sortChildren(ResourceListTreeVO node) {
        if (node.getChildren() != null) {
            node.getChildren().sort(Comparator.comparingInt(ResourceListTreeVO::getSortOrder));
            node.getChildren().forEach(this::sortChildren);
        }
    }

    /**
     * 将资源转换为树节点（用于构建树）
     */
    private ResourceListTreeVO convertToTreeNode(SysResource resource) {
        ResourceListTreeVO node = new ResourceListTreeVO();
        node.setId(resource.getId());
        node.setResourceCode(resource.getResourceCode());
        node.setResourceName(resource.getResourceName());
        node.setResourceType(resource.getResourceType());
        node.setParentId(resource.getParentId());
        node.setPath(resource.getPath());
        node.setIcon(resource.getIcon());
        node.setSortOrder(resource.getSortOrder());
        node.setStatus(resource.getStatus());
        return node;
    }

    /**
     * 将资源转换为扁平节点（用于无查询条件时的备用，但这里已用 buildTree，所以可移除）
     */
    private ResourceListTreeVO convertToFlatNode(SysResource resource) {
        ResourceListTreeVO node = new ResourceListTreeVO();
        node.setId(resource.getId());
        node.setResourceCode(resource.getResourceCode());
        node.setResourceName(resource.getResourceName());
        node.setResourceType(resource.getResourceType());
        node.setParentId(resource.getParentId());
        node.setPath(resource.getPath());
        node.setIcon(resource.getIcon());
        node.setSortOrder(resource.getSortOrder());
        node.setStatus(resource.getStatus());
        node.setChildren(null);
        return node;
    }
    private ResourceListTreeVO convertToTreeNode(SysResource resource, List<SysResource> sysResources) {
        ResourceListTreeVO node = new ResourceListTreeVO();
        // 复制属性
        node.setId(resource.getId());
        node.setResourceCode(resource.getResourceCode());
        node.setResourceName(resource.getResourceName());
        node.setResourceType(resource.getResourceType());
        node.setParentId(resource.getParentId());
        node.setPath(resource.getPath());
        node.setIcon(resource.getIcon());
        node.setSortOrder(resource.getSortOrder());
        node.setStatus(resource.getStatus());

        // 查找子节点
        List<ResourceListTreeVO> children = sysResources.stream()
                .filter(r -> r.getParentId().equals(resource.getId()))
                .sorted(Comparator.comparingInt(SysResource::getSortOrder))
                .map(r -> convertToTreeNode(r, sysResources))
                .collect(Collectors.toList());

        node.setChildren(children.isEmpty() ? null : children);
        return node;
    }
    /**
     * 新增资源
     * @param insertResourceDTO
     * @return
     */
    @Override
    public Long insertResource(InsertResourceDTO insertResourceDTO) {
        //1.检查资源编码是否存在
        SysResource sysResource = this.baseMapper.selectOne(
                new QueryWrapper<SysResource>().eq("resource_code", insertResourceDTO.getResourceCode())
        );
        if (sysResource != null) {
            throw new RuntimeException("该资源编码已存在");
        }
        //实现插入
        sysResource = new SysResource();
        sysResource.setResourceCode(insertResourceDTO.getResourceCode());
        sysResource.setResourceName(insertResourceDTO.getResourceName());
        sysResource.setResourceType(insertResourceDTO.getResourceType());
        sysResource.setPath(insertResourceDTO.getPath());
        sysResource.setIcon(insertResourceDTO.getIcon());
        sysResource.setSortOrder(insertResourceDTO.getSortOrder());
        sysResource.setParentId(insertResourceDTO.getParentId());
        sysResource.setStatus(insertResourceDTO.getStatus());
        baseMapper.insert(sysResource);

        return sysResource.getId();
    }

    /**
     * 修改资源
     * @param id
     * @param insertResourceDTO
     * @return
     */
    @Override
    public int updateResource(Long id, InsertResourceDTO insertResourceDTO) {
        SysResource sysResource = new SysResource();
        sysResource.setId(id);
        sysResource.setSortOrder(insertResourceDTO.getSortOrder());
        sysResource.setParentId(insertResourceDTO.getParentId());
        sysResource.setStatus(insertResourceDTO.getStatus());
        sysResource.setResourceCode(insertResourceDTO.getResourceCode());
        sysResource.setResourceName(insertResourceDTO.getResourceName());
        sysResource.setIcon(insertResourceDTO.getIcon());
        sysResource.setPath(insertResourceDTO.getPath());
        sysResource.setResourceType(insertResourceDTO.getResourceType());
        int update = baseMapper.updateById(sysResource);
        return update;
    }

    /**
     * 删除资源
     *
     * @param id
     * @return
     */
    @Override
    public int deleteResource(Long id) {
       // SysResource sysResource = new SysResource();
        //1.批量删除子资源
        QueryWrapper<SysResource> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id",id);
        List<SysResource> sysResource = baseMapper.selectList(wrapper);
        if(sysResource == null || sysResource.size() == 0){
            int rows = baseMapper.delete(wrapper);
        }
        //2.再删除父资源
        int delete = baseMapper.deleteById(id);
        return delete;
    }

    /**
     * 获取资源
     * @param dto
     * @return
     */
    @Override
    public List<SimpleResourceTreeNode> getSimpleResourceTree(ResourcesListDTO dto) {
        // 先调用原来的方法获取完整树（包含所有字段）
        List<ResourceListTreeVO> fullTree = getResourceTreeList(dto);

        // 将完整树转换为精简树（只保留 id、resourceName 和 children）
        return fullTree.stream()
                .map(this::convertToSimple)
                .collect(Collectors.toList());
    }

    private SimpleResourceTreeNode convertToSimple(ResourceListTreeVO node) {
        SimpleResourceTreeNode simple = new SimpleResourceTreeNode();
        simple.setKey(node.getId());
        simple.setTitle(node.getResourceName());
        simple.setParentId(node.getParentId());
        if (node.getChildren() != null) {
            List<SimpleResourceTreeNode> simpleChildren = node.getChildren().stream()
                    .map(this::convertToSimple)
                    .collect(Collectors.toList());
            simple.setChildren(simpleChildren);
        }
        return simple;
    }
}
