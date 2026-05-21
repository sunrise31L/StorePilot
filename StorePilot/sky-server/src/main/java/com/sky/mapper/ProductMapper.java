package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.ProductPageQueryDTO;
import com.sky.entity.Product;
import com.sky.enumeration.OperationType;
import com.sky.vo.ProductVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProductMapper {

    /**
     * 根据分类id查询产品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from product where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 插入产品数据
     * @param product
     */
    @AutoFill(value = OperationType.INSERT)
    void insert(Product product);

    /**
     * 产品分页查询
     * @param productPageQueryDTO
     * @return
     */
    Page<ProductVO> pageQuery(ProductPageQueryDTO productPageQueryDTO);

    /**
     * 根据主键查询产品
     * @param id
     * @return
     */
    @Select("select * from product where id = #{id}")
    Product getById(Long id);

    /**
     * 根据主键删除产品数据
     * @param id
     */
/*    @Delete("delete from product where id = #{id}")
    void deleteById(Long id);*/

    /**
     * 根据产品id集合批量删除产品数据
     * @param ids
     */
    void deleteByIds(List<Long> ids);

    /**
     * 根据id动态修改产品数据
     * @param product
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Product product);

    /**
     * 动态条件查询产品
     * @param product
     * @return
     */
    List<Product> list(Product product);

    /**
     * 根据组合id查询产品
     * @param id
     * @return
     */
    @Select("select p.* " +
            "from product p " +
            "left join combo_product bp " +
            "on p.id = bp.product_id " +
            "where bp.combo_id = #{comboId}")
    List<Product> getByComboId(Long id);

    /**
     * 根据条件统计产品数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
