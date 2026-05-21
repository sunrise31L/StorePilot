package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.ComboProduct;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ComboProductMapper {
    /**
     * 根据产品id查询对应的套餐id
     * @param productIds
     * @return
     */
    //select combo id from combo_product where product_id in (?,?,?,?)
    List<Long> getComboIdsByProductIds(List<Long> productIds);

    /**
     * 批量保存套餐和产品的关联关系
     * @param comboProducts
     */
    void insertBatch(List<ComboProduct> comboProducts);

    /**
     * 根据套餐id删除套餐和产品的关联关系
     * @param comboId
     */
    @Delete("delete from combo_product where combo_id = #{comboId}")
    void deleteByComboId(Long comboId);

    /**
     * 根据套餐id查询套餐和产品的关联关系
     * @param comboId
     * @return
     */
    @Select("select * from combo_product where combo_id = #{comboId}")
    List<ComboProduct> getByComboId(Long comboId);
}
