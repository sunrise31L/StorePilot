package com.sky.ai.function;

import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.function.Function;

/**
 * 查询营业额统计趋势
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class QueryTurnoverTrendFunction implements Function<QueryTurnoverTrendFunction.Input, QueryTurnoverTrendFunction.Output> {

    private final ReportService reportService;

    public record Input(String days) {}
    public record Output(String trend) {}

    @Override
    public Output apply(Input input) {
        log.info("Function Calling: 查询营业额趋势 days={}", input.days);
        int days;
        try {
            days = Integer.parseInt(input.days);
        } catch (NumberFormatException e) {
            days = 7;
        }
        if (days <= 0 || days > 90) days = 7;

        LocalDate end = LocalDate.now().minusDays(1);
        LocalDate begin = end.minusDays(days - 1);
        TurnoverReportVO report = reportService.getTurnover(begin, end);
        return new Output(String.format("最近%d天营业额数据：日期 [%s]，对应金额 [%s] 元",
                days, report.getDateList(), report.getTurnoverList()));
    }
}
