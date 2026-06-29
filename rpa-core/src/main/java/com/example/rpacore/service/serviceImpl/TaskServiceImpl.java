package com.example.rpacore.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.rpacommon.dto.task.InsertTaskDTO;
import com.example.rpacommon.dto.task.TaskListDTO;
import com.example.rpacommon.dto.task.UpdateTaskDTO;
import com.example.rpacommon.vo.Task.TaskByCodeVO;
import com.example.rpacommon.vo.Task.TaskDetailsVO;
import com.example.rpacommon.vo.Task.TaskVO;
import com.example.rpacore.entity.*;
import com.example.rpacore.mapper.*;
import com.example.rpacore.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authorization.method.AuthorizeReturnObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.script.Bindings;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskServiceImpl.class);

    @Autowired
    private ExecutionRecordMapper executionRecordMapper;
    @Autowired
    private ExecutionStepMapper executionStepMapper;
    @Autowired
    private ProcessStepMapper processStepMapper;
    @Autowired
    private RobotMapper robotMapper;
    @Autowired
    private ProcessMapper processMapper;
    // 用于解析脚本返回的JSON
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private ApplicationContext applicationContext;  // 用于获取代理对象

    /**
     * 获取分页查询--模糊查询
     * @param queryDTO
     * @return
     */
    @Override
    public IPage<TaskVO> pageTasks(TaskListDTO queryDTO) {
        if(queryDTO == null){
            queryDTO = new TaskListDTO();
        }
        // 1. 构建查询条件
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(queryDTO.getTaskCodeOrName())) {
            String keyword = queryDTO.getTaskCodeOrName();
            wrapper.and(w -> w.like(Task::getTaskCode, keyword)
                    .or()
                    .like(Task::getTaskName, keyword));
        }
        if (queryDTO.getTaskStatus() != null) {
            wrapper.eq(Task::getStatus, queryDTO.getTaskStatus());
        }
        if (queryDTO.getStartTimeStart() != null) {
            wrapper.ge(Task::getStartTime, queryDTO.getStartTimeStart());
            System.out.println("开始时间"+queryDTO.getStartTimeStart());
        }
        if (queryDTO.getStartTimeEnd() != null) {
            wrapper.le(Task::getStartTime, queryDTO.getStartTimeEnd());
            System.out.println("结束时间"+queryDTO.getStartTimeEnd());
        }
        wrapper.orderByDesc(Task::getCreateTime); // 默认按创建时间倒序

        // 分页查询
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        Page<Task> page = new Page<>(pageNum, pageSize);
        IPage<Task> taskPage = baseMapper.selectPage(page, wrapper);

        // 转换为 TaskVO
        IPage<TaskVO> voPage = taskPage.convert(task -> {
            TaskVO vo = new TaskVO();
            BeanUtils.copyProperties(task, vo);
            vo.setTaskStatus(task.getStatus());
            vo.setTaxNo(task.getTaxNo());
//            // 设置状态中文（示例映射）
//            vo.setTaskStatus(getStatusDesc(task.getStatus()));
            return vo;
        });
        return voPage;
    }

    /**
     * 添加任务
     * @param taskDTO
     * @return
     */
    @Override
    public String insertTask(InsertTaskDTO taskDTO) {
        Task task = new Task();
        BeanUtils.copyProperties(taskDTO, task);
        // 生成任务编码（使用雪花算法）
        String taskCode = IdWorker.getIdStr(); // 返回字符串类型
        task.setTaskCode("TASK_"+taskCode);

        baseMapper.insert(task);
        return task.getTaskCode();
    }

    /**
     *  更新任务
     * @param updateTaskDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateTask(UpdateTaskDTO updateTaskDTO) {
        // 1. 根据 taskCode 查询任务是否存在
        Task existingTask = baseMapper.selectOne(
                new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, updateTaskDTO.getTaskCode())
        );
        if (existingTask == null) {
            throw new RuntimeException("任务不存在");
        }

        // 2. 复制非空字段到实体
        if (StringUtils.hasText(updateTaskDTO.getTaskName())) {
            existingTask.setTaskName(updateTaskDTO.getTaskName());
        }
        if (StringUtils.hasText(updateTaskDTO.getProcessCode())) {
            existingTask.setProcessCode(updateTaskDTO.getProcessCode());
        }
        if (StringUtils.hasText(updateTaskDTO.getRobotCode())) {
            existingTask.setRobotCode(updateTaskDTO.getRobotCode());
        }
        if (StringUtils.hasText(updateTaskDTO.getTaxNo())) {
            existingTask.setTaxNo(updateTaskDTO.getTaxNo());
        }
        if (StringUtils.hasText(updateTaskDTO.getEnterpriseName())) {
            existingTask.setEnterpriseName(updateTaskDTO.getEnterpriseName());
        }
        if (updateTaskDTO.getPriority() != null) {
            existingTask.setPriority(updateTaskDTO.getPriority());
        }
        if (updateTaskDTO.getDescription() != null) {
            existingTask.setDescription(updateTaskDTO.getDescription());
        }
        // 3. 执行更新（使用 updateById 根据主键更新）
        int rows = baseMapper.updateById(existingTask);
        if (rows == 0) {
            throw new RuntimeException("更新失败");
        }
    }
    /**
     * 根据任务编码查询任务详情
     * @param taskCode
     * @return
     */
    @Override
    public TaskDetailsVO getById(String taskCode) {
        // 1. 查询任务信息
        Task task = baseMapper.selectOne(new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, taskCode));
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 2. 查询该任务的所有执行记录（按创建时间倒序，取最新一条）
        List<ExecutionRecord> records = executionRecordMapper.selectList(
                new LambdaQueryWrapper<ExecutionRecord>()
                        .eq(ExecutionRecord::getTaskCode, taskCode)
                        .orderByDesc(ExecutionRecord::getCreateTime)
        );
        ExecutionRecord latestRecord = records.isEmpty() ? null : records.get(0);

        // 3. 如果有执行记录，再查询对应的执行步骤（可选）
        List<ExecutionStep> steps = new ArrayList<>();
        if (latestRecord != null) {
            steps = executionStepMapper.selectList(
                    new LambdaQueryWrapper<ExecutionStep>()
                            .eq(ExecutionStep::getExecutionId, latestRecord.getExecutionId())
                            .orderByAsc(ExecutionStep::getExecuteTime)
            );
        }

        // 4. 构建返回对象
        TaskDetailsVO taskDetailsVO = new TaskDetailsVO();
        taskDetailsVO.setTaskCode(task.getTaskCode());
        taskDetailsVO.setTaskName(task.getTaskName());
        taskDetailsVO.setProcessCode(task.getProcessCode());
        taskDetailsVO.setTaxNo(task.getTaxNo());
        taskDetailsVO.setEnterpriseName(task.getEnterpriseName());
        taskDetailsVO.setRobotCode(task.getRobotCode());
        taskDetailsVO.setTaskStatus(task.getStatus());
//        if(latestRecord.getStartTime() != null){
//            taskDetailsVO.setStartTime(latestRecord.getStartTime());
//        }
//        if (latestRecord.getEndTime() != null) {
//            taskDetailsVO.setEndTime(latestRecord.getEndTime());
//        }
        taskDetailsVO.setCreateTime(task.getCreateTime());
        taskDetailsVO.setRemark(task.getDescription());

        // 5. 设置执行记录相关字段（使用最新记录）
        if (latestRecord != null) {
            taskDetailsVO.setDuration(latestRecord.getDuration());
           // taskDetailsVO.setTaskStatus(latestRecord.getStatus());
            // 只有存在执行记录时才设置这些字段
            if (latestRecord.getStartTime() != null) {
                taskDetailsVO.setStartTime(latestRecord.getStartTime());
            }
            if (latestRecord.getEndTime() != null) {
                taskDetailsVO.setEndTime(latestRecord.getEndTime());
            }
            taskDetailsVO.setDuration(latestRecord.getDuration());
            // 如果有错误信息，通常在执行步骤表中，取第一个失败的步骤错误信息
            if (steps != null && !steps.isEmpty()) {
                // 优先取状态为失败的步骤的错误信息
                ExecutionStep failedStep = steps.stream()
                        .filter(step -> step.getStatus() != null && step.getStatus() == 0)
                        .findFirst()
                        .orElse(null);
                if (failedStep != null && failedStep.getErrorMessage() != null) {
                    taskDetailsVO.setErrorMessage(failedStep.getErrorMessage());
                } else {
                    taskDetailsVO.setErrorMessage("");
                }
            } else {
                taskDetailsVO.setErrorMessage("");
            }
        } else {
            taskDetailsVO.setDuration(null);
            taskDetailsVO.setErrorMessage("");
        }

        return taskDetailsVO;
    }
    /**
     * 删除任务
     * @param taskCode
     */
    @Override
    public void removeById(String taskCode) {
        //1.判断该任务是否在执行中，若正在执行则不能够删除
        Task task = baseMapper.selectOne(new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, taskCode));
        if (task.getStatus() == 1) {
            throw new RuntimeException("任务正在执行中，不能够删除");
        }
        baseMapper.delete(new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, taskCode));

    }

    @Override
    @Transactional
    public String executeTask(String taskCode) {
        // 1. 查询任务
        Task task = baseMapper.selectOne(new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, taskCode));
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() == 1) {
            throw new RuntimeException("当前任务正在执行中，请勿重复执行");
        }

        // 2. 立即更新任务状态为“执行中”（独立事务，立即提交）
        updateTaskStatusToExecuting(task.getId());

        // 3. 异步执行后续步骤（通过代理对象调用，确保 @Async 生效）
        TaskService proxy = applicationContext.getBean(TaskService.class);
        proxy.executeTaskAsync(taskCode);

        return "任务已提交执行";
    }

    // 独立事务方法：立即提交状态变更
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateTaskStatusToExecuting(Long taskId) {
        Task task = baseMapper.selectById(taskId);
        if (task != null) {
            task.setStatus(1);
            baseMapper.updateById(task);
        }
        // 事务在此方法结束时立即提交
    }

    // 在 TaskServiceImpl 中添加独立事务方法创建执行记录
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ExecutionRecord createExecutionRecord(String taskCode, Task task) {
        String executionId = IdWorker.getIdStr();
        ExecutionRecord record = new ExecutionRecord();
        record.setExecutionId(executionId);
        record.setTaskCode(taskCode);
        record.setProcessCode(task.getProcessCode());
        record.setRobotCode(task.getRobotCode());
        record.setStartTime(LocalDateTime.now());
        record.setStatus(2); // 执行中
        executionRecordMapper.insert(record);
        return record;
    }

    // 异步执行主体
    @Async("taskExecutor")
    @Override
    public void executeTaskAsync(String taskCode) {
        ExecutionRecord record = null;
        try {
            // 1. 查询任务
            Task task = baseMapper.selectOne(new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, taskCode));
            if (task == null) throw new RuntimeException("任务不存在");
            // 2. 创建执行记录（独立事务，立即提交）
            record = createExecutionRecord(taskCode, task);
            // 3. 执行真正的任务逻辑（传入 record 对象）
            doExecuteTask(taskCode, record);
        } catch (Exception e) {
            log.error("异步任务执行失败: taskCode={}", taskCode, e);
            // 更新执行记录状态为失败
            if (record != null) {
                record.setStatus(0);
                record.setEndTime(LocalDateTime.now());
                record.setDuration(formatDuration(record.getStartTime(), record.getEndTime()));
                record.setDescription(e.getMessage()); // 可选
                executionRecordMapper.updateById(record);
            }
            // 更新任务状态为失败
            Task task = baseMapper.selectOne(new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, taskCode));
            if (task != null) {
                task.setStatus(3);
                baseMapper.updateById(task);
            }
        }
    }
    @Transactional(rollbackFor = Exception.class)
    public void doExecuteTask(String taskCode, ExecutionRecord record) {
        // 1. 查询任务
        Task task = baseMapper.selectOne(new LambdaQueryWrapper<Task>().eq(Task::getTaskCode, taskCode));
        if (task == null) throw new RuntimeException("任务不存在");

        // 2. 查询流程步骤
        List<ProcessStep> processSteps = processStepMapper.selectList(
                new LambdaQueryWrapper<ProcessStep>().eq(ProcessStep::getProcessCode, task.getProcessCode()));
        if (processSteps.isEmpty()) throw new RuntimeException("流程未配置步骤数据，无法执行");

        // 3. 检查机器人状态
        Robot robot = robotMapper.selectOne(new LambdaQueryWrapper<Robot>().eq(Robot::getRobotCode, task.getRobotCode()));
        if (robot == null) throw new RuntimeException("该机器人不存在");
        if (robot.getStatus() == 2) throw new RuntimeException("机器人已故障，无法执行");
        if (robot.getStatus() == 0) throw new RuntimeException("机器人已离线，无法执行");

        // 4. 更新任务状态为执行中（如果尚未更新）
        if (task.getStatus() != 1) {
            task.setStatus(1);
            baseMapper.updateById(task);
        }

        // 5. 初始化上下文
        Map<String, Object> context = new HashMap<>();
        context.put("taskId", String.valueOf(task.getId()));
        context.put("taskCode", task.getTaskCode());
        context.put("taskName", task.getTaskName());
        context.put("taxNo", task.getTaxNo());
        context.put("enterpriseName", task.getEnterpriseName());
        context.put("processCode", task.getProcessCode());
        context.put("robotCode", task.getRobotCode());
        context.put("jdbcTemplate", jdbcTemplate);
        context.put("baseUrl", "http://study.zmyfrank.com:18010/spider/#/");
        context.put("playwrightTimeoutMs", 30000);

        Playwright playwright = null;
        Browser browser = null;
        com.microsoft.playwright.Page page = null;
        try {
            playwright = Playwright.create();
            browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            page = browser.newPage();
            context.put("page", page);

            // 分离步骤
            List<ProcessStep> groovySteps = new ArrayList<>();
            List<ProcessStep> nodeJsSteps = new ArrayList<>();
            for (ProcessStep step : processSteps) {
                if ("java爬虫代码".equals(step.getStepType())) groovySteps.add(step);
                else if ("javaScript爬虫代码".equals(step.getStepType())) nodeJsSteps.add(step);
                else throw new RuntimeException("不支持的步骤类型: " + step.getStepType());
            }

            boolean allSuccess = true;

            // 执行 Groovy 步骤
            for (ProcessStep step : groovySteps) {
                ExecutionStep execStep = new ExecutionStep();
                execStep.setExecutionId(record.getExecutionId());
                execStep.setStepName(step.getStepName());
                execStep.setStepType(step.getStepType());
                execStep.setExecuteTime(LocalDateTime.now());

                try {
                    String output = executeStep(step, context);
                    execStep.setStatus(1);
                    execStep.setOutput(output);
                    if (output != null && output.trim().startsWith("{") && output.trim().endsWith("}")) {
                        try {
                            Map<String, Object> resultMap = objectMapper.readValue(output, Map.class);
                            context.putAll(resultMap);
                        } catch (Exception e) {
                            log.warn("步骤返回不是有效的JSON，无法合并到上下文: {}", output);
                        }
                    }
                    executionStepMapper.insert(execStep);
                } catch (Exception e) {
                    execStep.setStatus(0);
                    execStep.setErrorMessage(e.getMessage());
                    executionStepMapper.insert(execStep);
                    allSuccess = false;
                    break;
                }
            }

            // 执行 Node.js 步骤
            if (allSuccess) {
                for (ProcessStep step : nodeJsSteps) {
                    ExecutionStep execStep = new ExecutionStep();
                    execStep.setExecutionId(record.getExecutionId());
                    execStep.setStepName(step.getStepName());
                    execStep.setStepType(step.getStepType());
                    execStep.setExecuteTime(LocalDateTime.now());

                    try {
                        String output = executeStep(step, context);
                        execStep.setStatus(1);
                        execStep.setOutput(output);
                        if (output != null && output.trim().startsWith("{") && output.trim().endsWith("}")) {
                            try {
                                Map<String, Object> resultMap = objectMapper.readValue(output, Map.class);
                                context.putAll(resultMap);
                            } catch (Exception e) {
                                log.warn("步骤返回不是有效的JSON，无法合并到上下文: {}", output);
                            }
                        }
                        executionStepMapper.insert(execStep);
                    } catch (Exception e) {
                        execStep.setStatus(0);
                        execStep.setErrorMessage(e.getMessage());
                        executionStepMapper.insert(execStep);
                        allSuccess = false;
                        break;
                    }
                }
            }

            // 更新执行记录最终状态
            record.setEndTime(LocalDateTime.now());
            record.setDuration(formatDuration(record.getStartTime(), record.getEndTime()));
            if (allSuccess) {
                record.setStatus(1);
                task.setStatus(2);
            } else {
                record.setStatus(0);
                task.setStatus(3);
            }
            executionRecordMapper.updateById(record);
            baseMapper.updateById(task);

        } finally {
            if (page != null) { try { page.close(); } catch (Exception ignored) {} }
            if (browser != null) { try { browser.close(); } catch (Exception ignored) {} }
            if (playwright != null) { try { playwright.close(); } catch (Exception ignored) {} }
        }
    }

    /**
     * 执行单个步骤
     * @param step
     * @param context
     * @return
     */
    public String executeStep(ProcessStep step, Map<String, Object> context) throws Exception {
        //先获取代码类型和代码内容
        String stepType = step.getStepType();
        String code = step.getCodeContent();
        //若该步骤里面没有代码内容
        if(!StringUtils.hasText(code)){
            throw new RuntimeException("步骤["+step.getStepName()+"]没有配置代码内容");
        }
        if(stepType.equals("java爬虫代码")){
            //执行Groovy脚本
            return executeGroovy(code,context);
        }else if(stepType.equals("javaScript爬虫代码")){
            //执行Node.js脚本
            return executeNodeJs(code,context);
        }
        else {
            throw new IllegalArgumentException("不支持的步骤类型: " + stepType);
        }
    }
    /**
     * 执行 Groovy 脚本（使用 JSR-223 引擎）
     */
    public String executeGroovy(String code, Map<String, Object> context) throws Exception {
        ScriptEngineManager manager = new ScriptEngineManager(Thread.currentThread().getContextClassLoader());
        ScriptEngine engine = manager.getEngineByName("groovy");
        //ScriptEngineManager manager1 = new ScriptEngineManager(Thread.currentThread().getContextClassLoader());

        if (engine == null) {
            throw new RuntimeException("未找到 Groovy 引擎，请确认已引入 groovy-jsr223 依赖");
        }

        // ========== 关键步骤：设置类加载器 ==========
        // 将当前线程的上下文类加载器设置为脚本引擎的类加载器
        // 这样脚本就可以访问应用程序 classpath 中的所有类（包括 groovy.json.JsonOutput、com.microsoft.playwright 等）
        //engine.getContext().setClassLoader(Thread.currentThread().getContextClassLoader());

        // 将上下文变量注入脚本的 Bindings
        Bindings bindings = engine.createBindings();
        for (Map.Entry<String, Object> entry : context.entrySet()) {
            bindings.put(entry.getKey(), entry.getValue());
        }
        engine.setBindings(bindings, ScriptContext.ENGINE_SCOPE);

        // 执行脚本
        Object result = engine.eval(code);
        return result != null ? result.toString() : "";
    }
    /**
     * 执行 Node.js 脚本（通过外部进程）
     */
    private String executeNodeJs(String code, Map<String, Object> context) throws IOException, InterruptedException {
        //先创建以js结尾的外部文件，并将代码内容放入文件中
        Path tempFile = Files.createTempFile("script-", ".js");
        Files.write(tempFile, code.getBytes(StandardCharsets.UTF_8));
        try {
            //命令为 node，参数是临时文件的路径。这会启动一个外部进程执行 node script-xxx.js。
            ProcessBuilder pb = new ProcessBuilder("node", tempFile.toString());
            // 将上下文中的字符串类型变量作为环境变量传递
            for (Map.Entry<String, Object> entry : context.entrySet()) {
                if (entry.getValue() != null) {
                    pb.environment().put(entry.getKey().toUpperCase(), entry.getValue().toString());
                }
            }
            pb.redirectErrorStream(true);
            //启动进程并等待其完成（30s内完成）
            Process process = pb.start();
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("Node.js 脚本执行超时");
            }
            //获取进程的退出码（0 通常表示成功，非 0 表示错误
            int exitCode = process.exitValue();
            String output;
            //从进程的输入流中读取所有输出内容并拼接字符串
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                output = sb.toString();
            }
            if (exitCode != 0) {
                throw new RuntimeException("Node.js 脚本执行失败，退出码: " + exitCode + ", 输出: " + output);
            }
            return output;
        } finally {
            //删除临时文件
            Files.deleteIfExists(tempFile);
        }
    }
    /**
     * 执行时长计算和处理
     */

    private String formatDuration(LocalDateTime start, LocalDateTime end) {
        Duration duration = Duration.between(start, end);
        long seconds = duration.getSeconds();
        if (seconds < 60) {
            return seconds + "秒";
        } else {
            long minutes = seconds / 60;
            long secs = seconds % 60;
            return minutes + "分" + secs + "秒";
        }
    }


    /**
     * 根据任务编码获取任务详情用于编辑功能
     */
    @Override
    public TaskByCodeVO getTaskByCode1(String taskCode) {
        TaskByCodeVO taskByCodeVO = new TaskByCodeVO();
        //1.先根据code查询到该任务
        Task task = baseMapper.selectOne(new QueryWrapper<Task>().eq("task_code", taskCode));
        taskByCodeVO.setTaskCode(task.getTaskCode());
        taskByCodeVO.setTaskName(task.getTaskName());
        taskByCodeVO.setProcessCode(task.getProcessCode());
        taskByCodeVO.setTaxNo(task.getTaxNo());
        taskByCodeVO.setEnterpriseName(task.getEnterpriseName());
        taskByCodeVO.setRemark(task.getDescription());
        taskByCodeVO.setPriority(task.getPriority());
        //2.通过绑定的流程编码查询流程名称
        taskByCodeVO.setProcessName(processMapper.selectOne(new QueryWrapper<Processes>().eq("process_code", task.getProcessCode())).getProcessName());
        //3.通过绑定的机器人编码查询机器人名称
        taskByCodeVO.setRobotCode(task.getRobotCode());
        taskByCodeVO.setRobotName(robotMapper.selectOne(new QueryWrapper<Robot>().eq("robot_code", task.getRobotCode())).getRobotName());

        return taskByCodeVO;
    }

    @Override
    public String getCodeById(Long id) {
        Task task = baseMapper.selectOne(new LambdaQueryWrapper<Task>().eq(Task::getId,id));
        String code = task.getTaskCode();
        return code;
    }
}
