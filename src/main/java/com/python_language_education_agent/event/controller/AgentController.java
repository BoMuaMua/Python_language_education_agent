package com.python_language_education_agent.event.controller;

import com.python_language_education_agent.auth.context.UserContext;
import com.python_language_education_agent.common.BusinessException;
import com.python_language_education_agent.common.Result;
import com.python_language_education_agent.event.entity.vo.DispatchVo;
import com.python_language_education_agent.event.entity.vo.ParallelVo;
import com.python_language_education_agent.event.service.AgentRegistry;
import com.python_language_education_agent.event.service.ParallelAgentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能体控制器
 */
@RestController
@RequestMapping("/api/agents")
@Slf4j
public class AgentController {

    private final AgentRegistry agentRegistry;
    private final ParallelAgentService parallelAgentService;

    public AgentController(AgentRegistry agentRegistry, ParallelAgentService parallelAgentService) {
        this.agentRegistry = agentRegistry;
        this.parallelAgentService = parallelAgentService;
    }

    /**
     * GET /api/agents — 列出所有智能体（登录即可）
     */
    @GetMapping
    public Result<List<Map<String, Object>>> listAgents() {
        log.info("AgentController.listAgents 事件流: 进入");
        Result<List<Map<String, Object>>> result; // 事件流日志临时变量

        getCurrentUserId(); // 需登录

        List<AgentRegistry.AgentInfo> agents = agentRegistry.listAgents();
        List<Map<String, Object>> list = agents.stream().map(this::agentToMap).toList();

        result = Result.success(list);
        log.info("AgentController.listAgents 事件流: 返回, 结果: 共 " + list.size() + " 个智能体");
        return result;
    }

    /**
     * POST /api/agents/dispatch — 分发单个任务
     */
    @PostMapping("/dispatch")
    public Result<Map<String, Object>> dispatch(@RequestBody DispatchVo vo) {
        log.info("AgentController.dispatch 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量

        Integer userId = getCurrentUserId();

        Map<String, Object> dispatchResult = parallelAgentService.dispatchTask(userId, vo.getTaskType(), vo.getPayload());

        result = Result.success("任务分发成功", dispatchResult);
        log.info("AgentController.dispatch 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * POST /api/agents/parallel — 并行执行多任务
     */
    @PostMapping("/parallel")
    public Result<Map<String, Object>> parallel(@RequestBody ParallelVo vo) {
        log.info("AgentController.parallel 事件流: 进入, vo=" + vo);
        Result<Map<String, Object>> result; // 事件流日志临时变量

        Integer userId = getCurrentUserId();

        Map<String, Object> parallelResult = parallelAgentService.parallelExecute(userId, vo.getTaskTypes(), vo.getPayload());

        result = Result.success("并行执行完成", parallelResult);
        log.info("AgentController.parallel 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 获取当前登录用户 ID
     */
    private Integer getCurrentUserId() {
        log.info("AgentController.getCurrentUserId 事件流: 进入");
        Integer result; // 事件流日志临时变量
        UserContext.CurrentUser user = UserContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "未认证");
        }
        result = user.getUserId();
        log.info("AgentController.getCurrentUserId 事件流: 返回, 结果: " + result);
        return result;
    }

    /**
     * 智能体对象转 Map
     */
    private Map<String, Object> agentToMap(AgentRegistry.AgentInfo agent) {
        log.info("AgentController.agentToMap 事件流: 进入, agent=" + agent.getAgentId());
        Map<String, Object> result; // 事件流日志临时变量
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("agentId", agent.getAgentId());
        map.put("name", agent.getName());
        map.put("role", agent.getRole().name());
        map.put("capability", agent.getCapability());
        map.put("priority", agent.getPriority());
        result = map;
        log.info("AgentController.agentToMap 事件流: 返回, 结果: " + result);
        return result;
    }
}
