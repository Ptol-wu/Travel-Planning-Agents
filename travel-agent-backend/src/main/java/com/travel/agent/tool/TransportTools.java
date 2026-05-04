package com.travel.agent.tool;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.WebSearchOrganicResult;
import dev.langchain4j.web.search.WebSearchRequest;
import dev.langchain4j.web.search.WebSearchResults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Slf4j
@Component
public class TransportTools {

    @Autowired(required = false)
    private WebSearchEngine webSearchEngine;

    @Tool("一次性批量搜索从出发地到目的地的所有交通选项（航班、高铁、火车），返回综合搜索结果。只需调用一次即可获取全部交通信息。")
    public String batchSearchTransport(String fromCity, String toCity, String travelDate) {
        log.info("批量搜索交通: {} → {}, 日期: {}", fromCity, toCity, travelDate);

        if (webSearchEngine == null) {
            return "搜索服务不可用，请根据常识推荐交通方案";
        }

        StringBuilder result = new StringBuilder();

        String flightQuery = fromCity + "到" + toCity + " 航班 " + travelDate + " 价格 时刻表";
        String trainQuery = fromCity + "到" + toCity + " 高铁 火车 " + travelDate + " 票价 时刻表";

        result.append("=== 航班信息 ===\n");
        result.append(doSearch(flightQuery));
        result.append("\n=== 高铁/火车信息 ===\n");
        result.append(doSearch(trainQuery));

        log.info("批量搜索交通完成，共2次搜索");
        return result.toString();
    }

    @Tool("判断给定日期是否为工作日或节假日，影响交通价格")
    public String checkDateType(String dateStr) {
        try {
            LocalDate date = LocalDate.parse(dateStr);
            DayOfWeek dayOfWeek = date.getDayOfWeek();
            boolean isWeekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
            return String.format("%s是%s，%s", dateStr,
                    isWeekend ? "周末" : "工作日",
                    isWeekend ? "交通价格可能较高" : "交通价格相对正常");
        } catch (Exception e) {
            return "日期格式无效，请使用yyyy-MM-dd格式";
        }
    }

    @Tool("获取常见的交通类型及其特点")
    public String getTransportTypes() {
        return "飞机：速度快，适合长距离；高铁：舒适准时，适合中距离；普通列车：经济实惠，适合不赶时间；汽车：灵活，适合短距离";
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
