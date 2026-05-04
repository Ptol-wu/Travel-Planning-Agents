package com.travel.agent.controller;

import com.travel.agent.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travel.agent.dto.ProgressMessage;
import com.travel.agent.dto.TravelPlanHistoryResponse;
import com.travel.agent.dto.TravelPlanRequest;
import com.travel.agent.dto.TravelPlanResult;
import com.travel.agent.entity.TravelPlanHistory;
import com.travel.agent.service.TravelPlanHistoryService;
import com.travel.agent.service.TravelPlanOrchestrator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/travel")
@RequiredArgsConstructor
public class TravelPlanController {

    private final TravelPlanOrchestrator orchestrator;
    private final TravelPlanHistoryService historyService;
    private final ObjectMapper objectMapper;

    @Qualifier("sseExecutor")
    private final java.util.concurrent.Executor sseExecutor;

    @PostMapping("/plan")
    public Result<TravelPlanResult> createTravelPlan(@Valid @RequestBody TravelPlanRequest request, HttpServletRequest httpRequest) {
        log.info("收到旅行规划请求: {}", request);

        Long userId = (Long) httpRequest.getAttribute("currentUserId");
        TravelPlanHistory history = historyService.createHistoryRecord(
                userId, request.getDeparture(), request.getDestination(),
                request.getBudget(), request.getDurationDays(), request.getTravelDate()
        );

        try {
            TravelPlanResult result = orchestrator.executeWorkflow(request, null);
            historyService.updatePlanCompleted(history.getId(), result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("旅行规划失败", e);
            historyService.updatePlanFailed(history.getId(), e.getMessage());
            throw e;
        }
    }

    @GetMapping(value = "/plan/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter createTravelPlanStream(
            @RequestParam String departure,
            @RequestParam String destination,
            @RequestParam double budget,
            @RequestParam int durationDays,
            @RequestParam(required = false) String travelDate,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("currentUserId");
        String resolvedDate = (travelDate != null && !travelDate.isBlank())
                ? travelDate
                : LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        TravelPlanRequest request = TravelPlanRequest.builder()
                .departure(departure)
                .destination(destination)
                .budget(budget)
                .durationDays(durationDays)
                .travelDate(resolvedDate)
                .build();

        log.info("收到流式旅行规划请求: {}", request);

        TravelPlanHistory history = historyService.createHistoryRecord(
                userId, request.getDeparture(), request.getDestination(),
                request.getBudget(), request.getDurationDays(), request.getTravelDate()
        );

        SseEmitter emitter = new SseEmitter(300000L);
        configureEmitter(emitter);

        // 使用CompletableFuture异步执行，避免阻塞SSE连接
        CompletableFuture.runAsync(() -> {
            try {
                TravelPlanResult result = orchestrator.executeWorkflow(request, emitter);
                historyService.updatePlanCompleted(history.getId(), result);
                String resultJson = toJson(result);
                log.info("=== COMPLETE事件数据 === dailyItinerary大小: {}, 总费用: {}",
                        result.getDailyItinerary() != null ? result.getDailyItinerary().size() : "null",
                        result.getBudgetValidation() != null ? result.getBudgetValidation().getTotalCost() : "N/A");
                if (result.getDailyItinerary() != null && !result.getDailyItinerary().isEmpty()) {
                    var firstDay = result.getDailyItinerary().get(0);
                    log.info("第一天详情: day={}, theme={}, 活动数={}, totalCost={}",
                            firstDay.getDay(), firstDay.getTheme(),
                            firstDay.getActivities() != null ? firstDay.getActivities().size() : 0,
                            firstDay.getTotalCost());
                }
                emitter.send(SseEmitter.event()
                        .name("complete")
                        .data(resultJson, MediaType.APPLICATION_JSON));

                emitter.complete();
            } catch (Exception e) {
                log.error("流式旅行规划失败", e);
                historyService.updatePlanFailed(history.getId(), e.getMessage());
                sendErrorEvent(emitter, e);
                emitter.completeWithError(e);
            }
        }, sseExecutor);

        return emitter;
    }

    @GetMapping("/health")
    public Result<String> healthCheck() {
        return Result.success("Travel Planning Agent System is running!");
    }

    @GetMapping("/destinations")
    public Result<java.util.List<String>> getAvailableDestinations() {
        java.util.List<String> destinations = java.util.List.of(
                "北京", "上海", "杭州", "成都", "西安"
        );
        return Result.success(destinations);
    }

    @GetMapping("/history")
    public Result<List<TravelPlanHistoryResponse>> getPlanHistory(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("currentUserId");
        List<TravelPlanHistory> histories = historyService.getUserHistories(userId);
        List<TravelPlanHistoryResponse> responseList = histories.stream()
                .map(this::toHistoryResponse)
                .toList();
        return Result.success(responseList);
    }

    @GetMapping("/history/{id}")
    public Result<TravelPlanResult> getPlanDetail(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("currentUserId");
        TravelPlanHistory history = historyService.getHistoryDetail(id, userId);
        TravelPlanResult result = historyService.parseResultData(history.getResultData());
        if (result == null) {
            throw new com.travel.agent.exception.NotFoundException("该规划详情数据不存在");
        }
        return Result.success(result);
    }

    private TravelPlanHistoryResponse toHistoryResponse(TravelPlanHistory history) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String createdAtStr = history.getCreatedAt() != null
                ? history.getCreatedAt().atZone(ZoneId.systemDefault()).format(formatter)
                : "";
        return TravelPlanHistoryResponse.builder()
                .id(history.getId().intValue())
                .destination(history.getDestination())
                .departure(history.getDeparture())
                .travelDate(history.getTravelDate())
                .durationDays(history.getDurationDays())
                .budget(history.getBudget())
                .totalCost(history.getTotalCost() != null ? history.getTotalCost() : 0)
                .status(history.getStatus().name())
                .executionTimeMs(history.getExecutionTimeMs() != null ? history.getExecutionTimeMs() : 0)
                .createdAt(createdAtStr)
                .build();
    }

    private void configureEmitter(SseEmitter emitter) {
        emitter.onCompletion(() -> log.info("SSE连接完成"));
        emitter.onTimeout(() -> log.warn("SSE连接超时"));
        emitter.onError(e -> log.debug("SSE连接错误: {}", e.getMessage()));
    }

    private void sendErrorEvent(SseEmitter emitter, Exception e) {
        try {
            ProgressMessage errorMsg = ProgressMessage.builder()
                    .stage("ERROR")
                    .agentName("System")
                    .status("FAILED")
                    .message(e.getMessage())
                    .progress(-1)
                    .timestamp(System.currentTimeMillis())
                    .build();
            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(toJson(errorMsg), MediaType.APPLICATION_JSON));
        } catch (Exception ex) {
            log.error("发送错误事件失败", ex);
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JSON序列化失败", e);
            return "{}";
        }
    }
}
