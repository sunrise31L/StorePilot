package com.sky.service;

import com.sky.dto.ComboDTO;
import com.sky.dto.ComboPageQueryDTO;
import com.sky.entity.Combo;
import com.sky.result.PageResult;
import com.sky.vo.ProductItemVO;
import com.sky.vo.ComboVO;

import java.util.List;

public interface ComboService {

    /**
     * 新增组合，同时需要保存组合和商品的关联关系
     * @param comboDTO
     */
    void saveWithProduct(ComboDTO comboDTO);

    /**
     * 组合分页查询
     * @param comboPageQueryDTO
     * @return
     */
    PageResult pageQuery(ComboPageQueryDTO comboPageQueryDTO);

    /**
     *  组合批量删除
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据id查询组合和关联的商品数据
     * @param id
     * @return
     */
    ComboVO getByIdWithProduct(Long id);

    /**
     * 修改组合
     * @param comboDTO
     */
    void update(ComboDTO comboDTO);

    /**
     * 组合上架、下架
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 条件查询
     * @param combo
     * @return
     */
    List<Combo> list(Combo combo);

    /**
     * 根据id查询商品选项
     * @param id
     * @return
     */
    List<ProductItemVO> getProductItemById(Long id);
}
