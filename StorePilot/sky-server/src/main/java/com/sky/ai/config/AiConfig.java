package com.sky.ai.config;

import com.sky.ai.function.QueryProductsByCategoryFunction;
import com.sky.ai.function.QueryTodayBusinessFunction;
import com.sky.ai.function.QueryTopSalesFunction;
import com.sky.ai.function.QueryTurnoverTrendFunction;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                  QueryTodayBusinessFunction queryTodayBusiness,
                                  QueryTopSalesFunction queryTopSales,
                                  QueryProductsByCategoryFunction queryProductsByCategory,
                                  QueryTurnoverTrendFunction queryTurnoverTrend) {
        return builder
                .defaultSystem("""
                        你是StorePilot平台的AI助手，专门帮助商家分析运营数据、了解商品销量。
                        请用简洁专业的中文回答，提供数据驱动的建议。
                        """)
                .defaultToolCallbacks(
                        FunctionToolCallback.builder("queryTodayBusiness", queryTodayBusiness)
                                .description("查询今日营业数据，包括营业额、有效订单数、订单完成率、新用户数、客单价。当用户询问今日或当天的营业数据时调用此函数。")
                                .inputType(QueryTodayBusinessFunction.Input.class)
                                .build(),
                        FunctionToolCallback.builder("queryTopSales", queryTopSales)
                                .description("查询最近7天商品销量排名TOP10。当用户询问热销商品、哪些商品卖得好、销量排名时调用此函数。")
                                .inputType(QueryTopSalesFunction.Input.class)
                                .build(),
                        FunctionToolCallback.builder("queryProductsByCategory", queryProductsByCategory)
                                .description("根据分类ID查询该分类下的所有商品及价格。当用户询问某个分类（如热菜、凉菜、主食、饮品等）有哪些商品时调用此函数。需要传入分类ID。")
                                .inputType(QueryProductsByCategoryFunction.Input.class)
                                .build(),
                        FunctionToolCallback.builder("queryTurnoverTrend", queryTurnoverTrend)
                                .description("查询最近N天的营业额趋势，返回每天对应的营业额金额。当用户询问营业额趋势、收入趋势、经营趋势时调用此函数。需要传入天数，默认7天，最多90天。")
                                .inputType(QueryTurnoverTrendFunction.Input.class)
                                .build()
                )
                .build();
    }
}
