package com.travel.agent.tool;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.WebSearchOrganicResult;
import dev.langchain4j.web.search.WebSearchRequest;
import dev.langchain4j.web.search.WebSearchResults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ActivityTools {

    @Autowired(required = false)
    private WebSearchEngine webSearchEngine;

    @Tool("一次性批量搜索目的地的景点、美食和活动信息，返回综合搜索结果。只需调用一次即可获取全部景点和活动信息。")
    public String batchSearchActivities(String destination, int durationDays, double dailyBudget) {
        log.info("批量搜索活动: {}, {}天, 日预算:{}", destination, durationDays, dailyBudget);

        if (webSearchEngine == null) {
            return "搜索服务不可用，请根据常识推荐活动方案";
        }

        StringBuilder result = new StringBuilder();

        String attractionQuery = destination + " 必去景点 门票价格 开放时间 2025";
        String foodQuery = destination + " 美食推荐 特色餐厅 人均消费";

        result.append("=== 景点信息 ===\n");
        result.append(doSearch(attractionQuery));
        result.append("\n=== 美食信息 ===\n");
        result.append(doSearch(foodQuery));

        log.info("批量搜索活动完成，共2次搜索");
        return result.toString();
    }

    @Tool("根据目的地和月份判断旅游季节，推荐合适的活动类型")
    public String getSeasonalActivities(String destination, String month) {
        int m;
        try {
            m = Integer.parseInt(month);
        } catch (NumberFormatException e) {
            return "月份格式无效，请输入1-12的数字";
        }
        String season = switch (m) {
            case 3, 4, 5 -> "春季";
            case 6, 7, 8 -> "夏季";
            case 9, 10, 11 -> "秋季";
            default -> "冬季";
        };
        return String.format("%s在%s适合的活动类型请以实时搜索结果为准", destination, season);
    }

    @Tool("计算旅行总天数内的每日日期")
    public String calculateTripDates(String startDate, int totalDays) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            StringBuilder sb = new StringBuilder();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (int i = 0; i < totalDays; i++) {
                LocalDate d = start.plusDays(i);
                sb.append(String.format("第%d天: %s (%s)\n", i + 1, d.format(fmt),
                        switch (d.getDayOfWeek()) {
                            case MONDAY -> "周一";
                            case TUESDAY -> "周二";
                            case WEDNESDAY -> "周三";
                            case THURSDAY -> "周四";
                            case FRIDAY -> "周五";
                            case SATURDAY -> "周六";
                            case SUNDAY -> "周日";
                        }));
            }
            return sb.toString();
        } catch (Exception e) {
            return "日期格式无效，请使用yyyy-MM-dd格式";
        }
    }

    private String doSearch(String query) {
        try {
            WebSearchResults searchResult = webSearchEngine.search(
                    WebSearchRequest.from(query)
            );
            return searchResult.results().stream()
                    .map(r -> r.title() + ": " + r.snippet())
                    .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            log.warn("搜索失败: query={}, error={}", query, e.getMessage());
            return "搜索暂时不可用";
        }
    }
}
