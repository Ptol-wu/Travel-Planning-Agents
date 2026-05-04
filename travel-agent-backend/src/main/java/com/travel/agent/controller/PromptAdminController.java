package com.travel.agent.controller;

import com.travel.agent.common.Result;
import com.travel.agent.service.PromptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/travel/admin")
@RequiredArgsConstructor
public class PromptAdminController {

    private final PromptService promptService;

    @GetMapping("/prompts")
    public Result<Map<String, PromptService.PromptTemplate>> listAllPrompts() {
        log.info("获取所有Prompt模板列表");
        return Result.success(promptService.getAllPrompts());
    }

    @GetMapping("/prompts/{agentKey}")
    public Result<PromptService.PromptTemplate> getPrompt(@PathVariable String agentKey) {
        log.info("获取Prompt模板: {}", agentKey);
        PromptService.PromptTemplate template = promptService.getPromptPair(agentKey);
        if (template == null) {
            return Result.error(404, "未找到Prompt模板: " + agentKey);
        }
        return Result.success(template);
    }

    @PostMapping("/prompts/reload")
    public Result<Void> reloadPrompts() {
        log.warn("重新加载所有Prompt配置");
        promptService.reload();
        return Result.success(null);
    }
}
