package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.ProductOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.ComboOverViewVO;

import java.time.LocalDateTime;

public interface WorkSpaceService {
    /**
     * 根据时间段统计营业数据
     * @param begin
     * @param end
     * @return
     */
    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    /**
     * 查询订单管理数据
     * @return
     */
    OrderOverViewVO getOrderOverView();

    /**
     * 查询商品总览
     * @return
     */
    ProductOverViewVO getProductOverView();

    /**
     * 查询组合总览
     * @return
     */
    ComboOverViewVO getComboOverView();
}
