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
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class HotelTools {

    @Autowired(required = false)
    private WebSearchEngine webSearchEngine;

    @Tool("一次性批量搜索目的地的酒店信息（包含不同价位和星级），返回综合搜索结果。只需调用一次即可获取全部酒店信息。")
    public String batchSearchHotels(String destination, String checkInDate, String checkOutDate, double budgetPerNight) {
        log.info("批量搜索酒店: {}, 入住:{}, 退房:{}, 预算:{}/晚", destination, checkInDate, checkOutDate, budgetPerNight);

        if (webSearchEngine == null) {
            return "搜索服务不可用，请根据常识推荐酒店方案";
        }

        StringBuilder result = new StringBuilder();

        String hotelQuery = destination + " 酒店 推荐 " + checkInDate + " " + checkOutDate + " 评分 价格";
        String budgetQuery = destination + " 经济型酒店 " + checkInDate + " " + checkOutDate + " 性价比";

        result.append("=== 综合酒店信息 ===\n");
        result.append(doSearch(hotelQuery));
        result.append("\n=== 经济型酒店信息 ===\n");
        result.append(doSearch(budgetQuery));

        log.info("批量搜索酒店完成，共2次搜索");
        return result.toString();
    }

    @Tool("计算入住和退房日期之间的天数")
    public String calculateStayNights(String checkInDate, String checkOutDate) {
        try {
            LocalDate checkIn = LocalDate.parse(checkInDate);
            LocalDate checkOut = LocalDate.parse(checkOutDate);
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            return String.format("入住%s至退房%s，共%d晚", checkInDate, checkOutDate, nights);
        } catch (Exception e) {
            return "日期格式无效，请使用yyyy-MM-dd格式";
        }
    }

    @Tool("根据星级和城市估算每晚酒店价格范围")
    public String estimateHotelPriceRange(String city, int starRating) {
        String range = switch (starRating) {
            case 5 -> "800-2000元";
            case 4 -> "400-800元";
            case 3 -> "200-400元";
            default -> "100-300元";
        };
        return String.format("%s%d星级酒店参考价格范围：%s/晚（实际价格请以实时搜索为准）", city, starRating, range);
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
