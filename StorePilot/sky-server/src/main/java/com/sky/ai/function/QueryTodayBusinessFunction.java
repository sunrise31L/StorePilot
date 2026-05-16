package com.sky.ai.function;

import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.function.Function;

/**
 * 查询今日营业数据
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class QueryTodayBusinessFunction implements Function<QueryTodayBusinessFunction.Input, QueryTodayBusinessFunction.Output> {

    private final WorkSpaceService workSpaceService;

    public record Input(String question) {}
    public record Output(String summary) {}

    @Override
    public Output apply(Input input) {
        log.info("Function Calling: 查询今日营业数据");
        LocalDateTime begin = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        BusinessDataVO data = workSpaceService.getBusinessData(begin, end);
        return new Output(String.format(
                "今日营业数据：营业额 %.2f 元，有效订单 %d 单，订单完成率 %.2f%%，新用户 %d 人，客单价 %.2f 元",
                data.getTurnover(), data.getValidOrderCount(),
                data.getOrderCompletionRate() * 100,
                data.getNewUsers(), data.getUnitPrice()));
    }
}
