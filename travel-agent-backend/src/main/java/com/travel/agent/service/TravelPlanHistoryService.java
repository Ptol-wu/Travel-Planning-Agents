package com.travel.agent.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travel.agent.dto.TravelPlanResult;
import com.travel.agent.entity.TravelPlanHistory;
import com.travel.agent.repository.TravelPlanHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TravelPlanHistoryService {

    private final TravelPlanHistoryRepository historyRepository;
    private final ObjectMapper objectMapper;

    public TravelPlanHistory createHistoryRecord(Long userId, String departure, String destination,
                                                   double budget, int durationDays, String travelDate) {
        TravelPlanHistory history = TravelPlanHistory.builder()
                .userId(userId)
                .departure(departure)
                .destination(destination)
                .travelDate(travelDate)
                .durationDays(durationDays)
                .budget(budget)
                .status(TravelPlanHistory.PlanStatus.PROCESSING)
                .build();
        return historyRepository.save(history);
    }

    @Transactional
    public void updatePlanCompleted(Long historyId, TravelPlanResult result) {
        historyRepository.findById(historyId).ifPresent(history -> {
            history.setStatus(TravelPlanHistory.PlanStatus.COMPLETED);
            history.setTotalCost(result.getBudgetValidation() != null ? result.getBudgetValidation().getTotalCost() : 0);
            history.setExecutionTimeMs(result.getExecutionTimeMs());
            try {
                history.setResultData(objectMapper.writeValueAsString(result));
            } catch (Exception e) {
                log.error("序列化规划结果失败, historyId={}", historyId, e);
            }
            historyRepository.save(history);
            log.info("规划历史记录已更新为完成状态, id={}, destination={}", historyId, history.getDestination());
        });
    }

    @Transactional
    public void updatePlanFailed(Long historyId, String errorMessage) {
        historyRepository.findById(historyId).ifPresent(history -> {
            history.setStatus(TravelPlanHistory.PlanStatus.FAILED);
            try {
                history.setResultData(objectMapper.writeValueAsString(java.util.Map.of("error", errorMessage)));
            } catch (Exception ignored) {
            }
            historyRepository.save(history);
            log.info("规划历史记录已更新为失败状态, id={}", historyId);
        });
    }

    public List<TravelPlanHistory> getUserHistories(Long userId) {
        return historyRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public TravelPlanHistory getHistoryDetail(Long id, Long userId) {
        return historyRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new com.travel.agent.exception.NotFoundException("历史记录不存在"));
    }

    public TravelPlanResult parseResultData(String resultData) {
        if (resultData == null || resultData.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(resultData, TravelPlanResult.class);
        } catch (Exception e) {
            log.error("解析规划结果数据失败", e);
            return null;
        }
    }
}
