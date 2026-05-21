package com.sky.ai.function;

import com.sky.entity.Product;
import com.sky.service.ProductService;
import com.sky.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class QueryProductsByCategoryFunction implements Function<QueryProductsByCategoryFunction.Input, QueryProductsByCategoryFunction.Output> {

    private final ProductService productService;

    public record Input(String categoryId) {}
    public record Output(String products) {}

    @Override
    public Output apply(Input input) {
        log.info("Function Calling: 按分类查询商品 categoryId={}", input.categoryId);
        try {
            Long id = Long.valueOf(input.categoryId);
            Product query = new Product();
            query.setCategoryId(id);
            List<ProductVO> list = productService.listWithSpecs(query);
            String result = list.stream()
                    .map(d -> d.getName() + "（" + d.getPrice().toPlainString() + "元）")
                    .collect(Collectors.joining("，"));
            return new Output(result.isEmpty() ? "该分类暂无商品" : result);
        } catch (NumberFormatException e) {
            return new Output("分类ID格式错误，请输入数字");
        }
    }
}
