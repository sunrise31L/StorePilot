package com.sky.ai.function;

import com.sky.dto.GoodsSalesDTO;
import com.sky.service.ReportService;
import com.sky.vo.SalesTop10ReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.function.Function;

/**
 * 查询销量排名TOP10
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class QueryTopSalesFunction implements Function<QueryTopSalesFunction.Input, QueryTopSalesFunction.Output> {

    private final ReportService reportService;

    public record Input(String dateRange) {}
    public record Output(String topItems) {}

    @Override
    public Output apply(Input input) {
        log.info("Function Calling: 查询销量TOP10");
        LocalDate end = LocalDate.now().minusDays(1);
        LocalDate begin = end.minusDays(7);
        SalesTop10ReportVO top10 = reportService.getSalesTop10(begin, end);
        return new Output("最近7天销量TOP10：" + top10.getNameList() + "，对应销量：" + top10.getNumberList());
    }
}
