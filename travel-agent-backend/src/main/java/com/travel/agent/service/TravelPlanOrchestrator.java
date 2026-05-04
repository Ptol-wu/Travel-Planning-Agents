package com.travel.agent.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travel.agent.agent.*;
import com.travel.agent.common.TravelConstants;
import com.travel.agent.dto.*;
import com.travel.agent.rag.DashVectorService;
import com.travel.agent.security.InputSanitizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
public class TravelPlanOrchestrator {

    private final AgentFactory agentFactory;
    private final DashVectorService dashVectorService;
    private final InputSanitizer inputSanitizer;
    private final ObjectMapper objectMapper;
    private final Executor agentExecutor;

    @Value("${travel-agent.replan.max-attempts:3}")
    private int maxReplanAttempts;

    @Value("${travel-agent.budget-threshold:1.2}")
    private double budgetThreshold;

    public TravelPlanOrchestrator(AgentFactory agentFactory,
                                  DashVectorService dashVectorService,
                                  InputSanitizer inputSanitizer,
                                  ObjectMapper objectMapper,
                                  Executor agentExecutor) {
        this.agentFactory = agentFactory;
        this.dashVectorService = dashVectorService;
        this.inputSanitizer = inputSanitizer;
        this.objectMapper = objectMapper;
        this.agentExecutor = agentExecutor;
    }

    public TravelPlanResult executeWorkflow(TravelPlanRequest request, SseEmitter emitter) {
        long startTime = System.currentTimeMillis();
        String requestId = generateRequestId();

        try {
            if (inputSanitizer.containsInjectionAttempt(request.getDestination())
                    || inputSanitizer.containsInjectionAttempt(request.getDeparture())) {
                log.warn("检测到潜在Prompt注入攻击 - RequestId: {}", requestId);
                sendError(emitter, requestId, "输入包含非法字符，请检查后重试");
                throw new SecurityException("Potential prompt injection detected");
            }

            TravelPlanRequest sanitizedRequest = sanitizeRequest(request);

            sendProgress(emitter, requestId, "ANALYSIS", "DestinationAnalysisAgent", "STARTED",
                    "开始分析目的地...", 5);

            DestinationAnalysisReport analysisReport = executeAnalysis(sanitizedRequest, emitter);

            sendProgress(emitter, requestId, "PLANNING", "TravelPlanAgent", "STARTED",
                    "开始制定旅行策略...", 20);

            TravelPlanStrategy strategy = executePlanning(sanitizedRequest, analysisReport, emitter);

            sendProgress(emitter, requestId, "SEARCHING", "ParallelAgents", "STARTED",
                    "开始并行搜索交通、酒店、活动...", 35);

            ParallelSearchResults searchResults = executeParallelSearch(sanitizedRequest, strategy, emitter);

            sendProgress(emitter, requestId, "VALIDATION", "BudgetValidationAgent", "STARTED",
                    "开始预算校验...", 70);

            int replanCount = 0;
            BudgetValidationResult budgetResult = validateBudget(
                    sanitizedRequest, searchResults, emitter
            );

            while (!budgetResult.isPassed() && replanCount < maxReplanAttempts) {
                replanCount++;
                log.info("第{}次重规划，总费用：{}, 预算：{}",
                        replanCount, budgetResult.getTotalCost(), request.getBudget());

                sendProgress(emitter, requestId, "REPLAN", "TravelPlanAgent", "IN_PROGRESS",
                        String.format("预算超支%.0f%%，进行第%d次重规划...",
                                budgetResult.getOverBudgetPercentage(), replanCount), 75);

                TravelPlanStrategy newStrategy = replanStrategy(
                        sanitizedRequest, analysisReport, strategy, replanCount, emitter
                );

                searchResults = executeParallelSearch(sanitizedRequest, newStrategy, emitter);
                budgetResult = validateBudget(sanitizedRequest, searchResults, emitter);
            }

            sendProgress(emitter, requestId, "COMPLETED", "Orchestrator", "COMPLETED",
                    "旅行规划完成！", 100);

            return buildFinalResult(requestId, request, analysisReport, strategy,
                    searchResults, budgetResult, replanCount, startTime);

        } catch (SecurityException e) {
            log.error("安全异常: {}", e.getMessage());
            sendError(emitter, requestId, "安全校验失败: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("工作流执行失败 [RequestId: {}]", requestId, e);
            sendError(emitter, requestId, "工作流执行失败，请稍后重试");
            throw e;
        }
    }

    private TravelPlanRequest sanitizeRequest(TravelPlanRequest request) {
        return TravelPlanRequest.builder()
                .departure(inputSanitizer.sanitizeDeparture(request.getDeparture()))
                .destination(inputSanitizer.sanitizeDestination(request.getDestination()))
                .budget(request.getBudget())
                .durationDays(request.getDurationDays())
                .travelDate(request.getTravelDate())
                .build();
    }

    private DestinationAnalysisReport executeAnalysis(TravelPlanRequest request, SseEmitter emitter) {
        String ragContext = dashVectorService.search(request.getDestination());

        sendProgress(emitter, "", "ANALYSIS", "DestinationAnalysisAgent", "IN_PROGRESS",
                "正在检索目的地知识库并生成分析报告...", 10);

        String safeContext = "[系统检索到的参考资料]\n" + ragContext + "\n[/参考资料]";

        DestinationAnalysisReport report = agentFactory.getDestinationAnalysisAgent().analyze(
                request.getDestination(),
                request.getTravelDate(),
                request.getDurationDays(),
                safeContext
        );

        sendProgress(emitter, "", "ANALYSIS", "DestinationAnalysisAgent", "COMPLETED",
                "目的地分析完成：" + report.getDestinationName(), 15);

        return report;
    }

    private TravelPlanStrategy executePlanning(TravelPlanRequest request,
                                               DestinationAnalysisReport analysisReport,
                                               SseEmitter emitter) {

        String analysisJson = toJson(analysisReport);

        sendProgress(emitter, "", "PLANNING", "TravelPlanAgent", "IN_PROGRESS",
                "正在根据目的地分析结果制定旅行策略...", 25);

        TravelPlanStrategy strategy = agentFactory.getTravelPlanAgent().plan(
                request.getDeparture(),
                request.getDestination(),
                request.getBudget(),
                request.getDurationDays(),
                request.getTravelDate(),
                analysisJson
        );

        sendProgress(emitter, "", "PLANNING", "TravelPlanAgent", "COMPLETED",
                "旅行策略制定完成", 30);

        return strategy;
    }

    private ParallelSearchResults executeParallelSearch(TravelPlanRequest request,
                                                        TravelPlanStrategy strategy,
                                                        SseEmitter emitter) {

        String strategyContext = strategy.getItineraryOverview();

        TransportSearchAgent transportAgent = agentFactory.getTransportSearchAgent();
        HotelSearchAgent hotelAgent = agentFactory.getHotelSearchAgent();
        ActivitySearchAgent activityAgent = agentFactory.getActivitySearchAgent();

        CompletableFuture<List<TransportationOption>> transportFuture = CompletableFuture.supplyAsync(() -> {
            sendProgress(emitter, "", "SEARCHING", "TransportSearchAgent", "IN_PROGRESS",
                    "正在通过AI搜索实时交通选项...", 40);
            try {
                String jsonResult = transportAgent.search(
                        request.getDeparture(),
                        request.getDestination(),
                        request.getTravelDate(),
                        strategy.getTransportationPreference(),
                        strategyContext
                );
                List<TransportationOption> options = parseTransportResult(jsonResult);
                sendProgress(emitter, "", "SEARCHING", "TransportSearchAgent", "COMPLETED",
                        "找到" + options.size() + "个交通选项", 45);
                return options;
            } catch (Exception e) {
                log.error("交通搜索Agent执行失败: {}", e.getMessage(), e);
                sendProgress(emitter, "", "SEARCHING", "TransportSearchAgent", "FAILED",
                        "交通搜索失败: " + e.getMessage(), 45);
                return List.<TransportationOption>of();
            }
        }, agentExecutor);

        CompletableFuture<List<HotelOption>> hotelFuture = CompletableFuture.supplyAsync(() -> {
            sendProgress(emitter, "", "SEARCHING", "HotelSearchAgent", "IN_PROGRESS",
                    "正在通过AI搜索实时酒店选项...", 48);
            try {
                String checkInDate = calculateDate(request.getTravelDate(), 0);
                String checkOutDate = calculateDate(request.getTravelDate(), request.getDurationDays() - 1);
                double budgetPerNight = strategy.getDailyBudgetAllocation().getAccommodation();

                String jsonResult = hotelAgent.search(
                        request.getDestination(),
                        checkInDate,
                        checkOutDate,
                        2,
                        strategy.getHotelPreference(),
                        budgetPerNight,
                        strategyContext
                );
                List<HotelOption> hotels = parseHotelResult(jsonResult);
                sendProgress(emitter, "", "SEARCHING", "HotelSearchAgent", "COMPLETED",
                        "找到" + hotels.size() + "个酒店选项", 53);
                return hotels;
            } catch (Exception e) {
                log.error("酒店搜索Agent执行失败: {}", e.getMessage(), e);
                sendProgress(emitter, "", "SEARCHING", "HotelSearchAgent", "FAILED",
                        "酒店搜索失败: " + e.getMessage(), 53);
                return List.<HotelOption>of();
            }
        }, agentExecutor);

        CompletableFuture<List<DailyActivityPlan>> activityFuture = CompletableFuture.supplyAsync(() -> {
            sendProgress(emitter, "", "SEARCHING", "ActivitySearchAgent", "IN_PROGRESS",
                    "正在通过AI搜索实时活动安排...", 56);
            try {
                String jsonResult = activityAgent.search(
                        request.getDestination(),
                        request.getDurationDays(),
                        strategy.getActivityPreference(),
                        strategy.getDailyBudgetAllocation().getActivities(),
                        strategyContext
                );
                List<DailyActivityPlan> activities = parseActivityResult(jsonResult);
                log.info("活动数据获取完成: {} 天", activities.size());
                sendProgress(emitter, "", "SEARCHING", "ActivitySearchAgent", "COMPLETED",
                        "生成" + activities.size() + "天活动安排", 62);
                return activities;
            } catch (Exception e) {
                log.error("活动搜索Agent执行失败: {}", e.getMessage(), e);
                sendProgress(emitter, "", "SEARCHING", "ActivitySearchAgent", "FAILED",
                        "活动搜索失败: " + e.getMessage(), 62);
                return List.<DailyActivityPlan>of();
            }
        }, agentExecutor);

        try {
            CompletableFuture.allOf(transportFuture, hotelFuture, activityFuture).join();
        } catch (Exception e) {
            log.error("并行搜索部分服务异常，使用可用数据继续", e);
            sendProgress(emitter, "", "SEARCHING", "ParallelAgents", "WARNING",
                    "部分搜索服务暂时不可用", 62);
        }

        List<TransportationOption> transportOptions = safelyGetFuture(transportFuture, List.of());
        List<HotelOption> hotelOptions = safelyGetFuture(hotelFuture, List.of());
        List<DailyActivityPlan> activityPlans = safelyGetFuture(activityFuture, List.of());

        HotelOption selectedHotel = (hotelOptions != null && !hotelOptions.isEmpty())
                ? hotelOptions.get(0) : null;

        return new ParallelSearchResults(transportOptions, selectedHotel, activityPlans);
    }

    private List<TransportationOption> parseTransportResult(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            String cleaned = extractJsonArray(json);
            return objectMapper.readValue(cleaned,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, TransportationOption.class));
        } catch (Exception e) {
            log.error("解析交通搜索结果失败: {}", e.getMessage());
            log.debug("原始JSON: {}", json);
            return List.of();
        }
    }

    private List<HotelOption> parseHotelResult(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            String cleaned = extractJsonArray(json);
            return objectMapper.readValue(cleaned,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, HotelOption.class));
        } catch (Exception e) {
            log.error("解析酒店搜索结果失败: {}", e.getMessage());
            log.debug("原始JSON: {}", json);
            return List.of();
        }
    }

    private List<DailyActivityPlan> parseActivityResult(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            String cleaned = extractJsonArray(json);
            return objectMapper.readValue(cleaned,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, DailyActivityPlan.class));
        } catch (Exception e) {
            log.error("解析活动搜索结果失败: {}", e.getMessage());
            log.debug("原始JSON: {}", json);
            return List.of();
        }
    }

    private String extractJsonArray(String text) {
        if (text == null) return "[]";
        String trimmed = text.trim();
        int start = trimmed.indexOf('[');
        int end = trimmed.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }
        return "[]";
    }

    private <T> T safelyGetFuture(CompletableFuture<T> future, T defaultValue) {
        try {
            return future.join();
        } catch (Exception e) {
            log.warn("获取异步结果失败，使用默认值: {}", e.getMessage());
            return defaultValue;
        }
    }

    private BudgetValidationResult validateBudget(TravelPlanRequest request,
                                                  ParallelSearchResults searchResults,
                                                  SseEmitter emitter) {

        sendProgress(emitter, "", "VALIDATION", "BudgetValidationAgent", "IN_PROGRESS",
                "正在计算费用明细并校验预算...", 72);

        double transportCost = calculateTotalTransportCost(searchResults.transportOptions);
        double accommodationCost = calculateTotalAccommodationCost(searchResults.hotelOption, request.getDurationDays());
        double activityCost = calculateTotalActivityCost(searchResults.dailyActivities);

        BudgetValidationResult result = agentFactory.getBudgetValidationAgent().validate(
                request.getBudget(),
                request.getDurationDays(),
                transportCost,
                accommodationCost,
                activityCost
        );

        String statusMsg = result.isPassed() ?
                String.format("预算校验通过！总费用：%.0f元（预算：%.0f元）",
                        result.getTotalCost(), result.getBudget()) :
                String.format("预算超支！总费用：%.0f元，超出 %.0f%%",
                        result.getTotalCost(), result.getOverBudgetPercentage());

        sendProgress(emitter, "", "VALIDATION", "BudgetValidationAgent",
                result.isPassed() ? "PASSED" : "FAILED", statusMsg, 80);

        return result;
    }

    private TravelPlanStrategy replanStrategy(TravelPlanRequest request,
                                             DestinationAnalysisReport analysisReport,
                                             TravelPlanStrategy previousStrategy,
                                             int attempt,
                                             SseEmitter emitter) {

        String replanHint = String.format(
                "[重规划指令] 上一次方案超支。当前是第%d次重新规划。" +
                "请调整策略降低成本：降低酒店星级、选择更经济的交通方式、减少付费活动。",
                attempt
        );

        String analysisJson = toJson(analysisReport);

        return agentFactory.getTravelPlanAgent().plan(
                request.getDeparture(),
                request.getDestination(),
                request.getBudget(),
                request.getDurationDays(),
                request.getTravelDate(),
                analysisJson + "\n\n" + replanHint
        );
    }

    private TravelPlanResult buildFinalResult(String requestId,
                                              TravelPlanRequest originalRequest,
                                              DestinationAnalysisReport analysisReport,
                                              TravelPlanStrategy strategy,
                                              ParallelSearchResults searchResults,
                                              BudgetValidationResult budgetResult,
                                              int replanCount,
                                              long startTime) {

        return TravelPlanResult.builder()
                .requestId(requestId)
                .destinationAnalysis(analysisReport)
                .strategy(strategy)
                .transportationOptions(searchResults.transportOptions)
                .hotelOption(searchResults.hotelOption)
                .dailyItinerary(searchResults.dailyActivities)
                .budgetValidation(budgetResult)
                .replanCount(replanCount)
                .executionTimeMs(System.currentTimeMillis() - startTime)
                .build();
    }

    private void sendProgress(SseEmitter emitter, String requestId, String stage,
                              String agentName, String status, String message, int progress) {
        try {
            ProgressMessage msg = ProgressMessage.builder()
                    .requestId(requestId)
                    .stage(stage)
                    .agentName(agentName)
                    .status(status)
                    .message(message)
                    .progress(progress)
                    .timestamp(System.currentTimeMillis())
                    .build();

            emitter.send(SseEmitter.event()
                    .name("progress")
                    .data(toJson(msg), MediaType.APPLICATION_JSON));
        } catch (IOException | IllegalStateException e) {
            log.debug("发送进度消息失败(连接可能已关闭): {}", e.getMessage());
        }
    }

    private void sendError(SseEmitter emitter, String requestId, String error) {
        try {
            ProgressMessage msg = ProgressMessage.builder()
                    .requestId(requestId)
                    .stage("ERROR")
                    .agentName("System")
                    .status("FAILED")
                    .message(error)
                    .progress(-1)
                    .timestamp(System.currentTimeMillis())
                    .build();

            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(toJson(msg), MediaType.APPLICATION_JSON));
        } catch (IOException | IllegalStateException e) {
            log.debug("发送错误消息失败: {}", e.getMessage());
        }
    }

    private String generateRequestId() {
        return "REQ-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 10000);
    }

    private String calculateDate(String startDate, int daysToAdd) {
        if (startDate == null || startDate.isBlank()) {
            LocalDate today = LocalDate.now();
            return today.plusDays(daysToAdd).format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
        try {
            LocalDate date = LocalDate.parse(startDate);
            return date.plusDays(daysToAdd).format(DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            LocalDate today = LocalDate.now();
            return today.plusDays(daysToAdd).format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
    }

    private double calculateTotalTransportCost(List<TransportationOption> options) {
        if (options == null || options.isEmpty()) {
            return TravelConstants.DEFAULT_TRANSPORT_COST * TravelConstants.ROUND_TRIP_MULTIPLIER;
        }
        return options.stream()
                .mapToDouble(TransportationOption::getPrice)
                .findFirst()
                .orElse(TravelConstants.DEFAULT_TRANSPORT_COST) * TravelConstants.ROUND_TRIP_MULTIPLIER;
    }

    private double calculateTotalAccommodationCost(HotelOption hotel, int nights) {
        if (hotel == null) return TravelConstants.DEFAULT_NIGHTLY_RATE * nights;
        return hotel.getPricePerNight() * nights;
    }

    private double calculateTotalActivityCost(List<DailyActivityPlan> activities) {
        if (activities == null || activities.isEmpty()) return 0;
        return activities.stream()
                .mapToDouble(DailyActivityPlan::getTotalCost)
                .sum();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JSON序列化失败", e);
            return "{}";
        }
    }

    private record ParallelSearchResults(
            List<TransportationOption> transportOptions,
            HotelOption hotelOption,
            List<DailyActivityPlan> dailyActivities
    ) {}
}
