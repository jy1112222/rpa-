package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.processes.SaveProcessStepsDTO;
import com.example.rpacommon.dto.profile.StepsDTO;
import com.example.rpacommon.vo.processes.StepsVO;
import com.example.rpacore.entity.ProcessStep;
import com.example.rpacore.entity.Processes;
import com.example.rpacore.mapper.ProcessMapper;
import com.example.rpacore.mapper.ProcessStepMapper;
import com.example.rpacore.service.ProcessStepService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProcessStepServiceImpl extends ServiceImpl<ProcessStepMapper, ProcessStep> implements ProcessStepService {

    @Autowired
    private ProcessMapper processMapper;

    /**
     * 获取流程步骤
     * @param stepsDTO
     * @return
     */
    @Override
    public List<StepsVO> getProcessSteps(StepsDTO stepsDTO) {
        //1.通过流程编码获取流程步骤
        List<ProcessStep> stepsVOList = baseMapper.selectList(
                new LambdaQueryWrapper<ProcessStep>()
                        .eq(ProcessStep::getProcessCode, stepsDTO.getProcessCode()).eq(ProcessStep::getStepType,stepsDTO.getStepType())
        );
        return stepsVOList.stream().map(item -> {
            StepsVO stepsVO = new StepsVO();
            BeanUtils.copyProperties(item, stepsVO);
            return stepsVO;
        }).toList();
    }

    /**
     * 添加流程步骤
     * @param dto
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveProcessSteps(SaveProcessStepsDTO dto) {
        String processCode = dto.getProcessCode();
        // 1. 校验流程是否存在
        Processes process = processMapper.selectOne(
                new LambdaQueryWrapper<Processes>().eq(Processes::getProcessCode, processCode)
        );
        if (process == null) {
            throw new RuntimeException("流程编码不存在：" + processCode);
        }

        // 2. 删除该流程下的所有原有步骤
        baseMapper.delete(
                new LambdaQueryWrapper<ProcessStep>().eq(ProcessStep::getProcessCode, processCode)
        );
        // 3. 保存新的步骤列表（若 steps 为空，则仅清空步骤）
        List<SaveProcessStepsDTO.StepItem> steps = dto.getSteps();
        if (steps != null && !steps.isEmpty()) {
            List<ProcessStep> processSteps = steps.stream().map(item -> {
                ProcessStep step = new ProcessStep();
                step.setProcessCode(processCode);
                step.setStepOrder(item.getStepOrder());
                step.setStepName(item.getStepName());
                step.setStepType(item.getStepType());
                step.setCodeContent(item.getCodeContent());
                return step;
            }).collect(Collectors.toList());
            // 批量插入
            this.saveBatch(processSteps);
        }

        // 4. 更新流程表中的步骤数
        int newStepCount = (steps == null ? 0 : steps.size());
        process.setStepCount(newStepCount);
        // 只更新 step_count 字段
        processMapper.updateById(process);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteStepById(Long stepId) {
        // 1. 查询要删除的步骤信息（获取 processCode）
        ProcessStep step = baseMapper.selectById(stepId);
        if (step == null) {
            throw new RuntimeException("步骤不存在，stepId=" + stepId);
        }
        String processCode = step.getProcessCode();

        // 2. 删除该步骤
        int deletedRows = baseMapper.deleteById(stepId);
        if (deletedRows == 0) {
            throw new RuntimeException("删除步骤失败");
        }
        // 将大于被删除步骤 order 的所有步骤的 step_order -1
        baseMapper.update(null,
                new LambdaUpdateWrapper<ProcessStep>()
                        .eq(ProcessStep::getProcessCode, processCode)
                        .gt(ProcessStep::getStepOrder, step.getStepOrder())
                        .setSql("step_order = step_order - 1")
        );

        // 3. 重新统计该流程下的剩余步骤数量
        LambdaQueryWrapper<ProcessStep> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcessStep::getProcessCode, processCode);
        Long newStepCount = baseMapper.selectCount(wrapper);

        // 4. 更新流程表的 step_count 字段
        Processes process = new Processes();
        process.setStepCount(newStepCount.intValue());
        // 使用 LambdaUpdateWrapper 只更新该流程，避免覆盖其他字段
        boolean updateSuccess = processMapper.update(process,
                new LambdaUpdateWrapper<Processes>()
                        .eq(Processes::getProcessCode, processCode)
        ) > 0;

        if (!updateSuccess) {
            throw new RuntimeException("更新流程步骤数失败");
        }

        return true;
    }

}
