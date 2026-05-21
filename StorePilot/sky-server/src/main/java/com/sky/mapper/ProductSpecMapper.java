package com.sky.mapper;

import com.sky.entity.ProductSpec;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductSpecMapper {
    /**
     * 批量插入规格数据
     * @param productSpecs
     */
    void insertBatch(List<ProductSpec> productSpecs);

    /**
     * 根据产品id删除对应的规格数据
     * @param productId
     */
    @Delete("delete from product_spec where product_id = #{productId}")
    void deleteByProductId(Long productId);

    /**
     * 根据产品id查询对应的规格数据
     * @param productId
     * @return
     */
    @Select("select * from product_spec where product_id = #{productId}")
    List<ProductSpec> getByProductId(Long productId);

    /**
     * 根据产品id集合批量删除关联的规格数据
     * @param productIds
     */
    void deleteByProductIds(List<Long> productIds);

}
