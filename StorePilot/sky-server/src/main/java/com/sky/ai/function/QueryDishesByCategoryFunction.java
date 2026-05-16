package com.sky.ai.function;

import com.sky.entity.Dish;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class QueryDishesByCategoryFunction implements Function<QueryDishesByCategoryFunction.Input, QueryDishesByCategoryFunction.Output> {

    private final DishService dishService;

    public record Input(String categoryId) {}
    public record Output(String dishes) {}

    @Override
    public Output apply(Input input) {
        log.info("Function Calling: 按分类查询菜品 categoryId={}", input.categoryId);
        try {
            Long id = Long.valueOf(input.categoryId);
            Dish query = new Dish();
            query.setCategoryId(id);
            List<DishVO> list = dishService.listWithFlavor(query);
            String result = list.stream()
                    .map(d -> d.getName() + "（" + d.getPrice().toPlainString() + "元）")
                    .collect(Collectors.joining("，"));
            return new Output(result.isEmpty() ? "该分类暂无菜品" : result);
        } catch (NumberFormatException e) {
            return new Output("分类ID格式错误，请输入数字");
        }
    }
}
