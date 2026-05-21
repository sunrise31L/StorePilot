package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.ComboPageQueryDTO;
import com.sky.entity.Combo;
import com.sky.enumeration.OperationType;
import com.sky.vo.ComboVO;
import com.sky.vo.ProductItemVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ComboMapper {

    /**
     * 根据分类id查询套餐的数量
     * @param id
     * @return
     */
    @Select("select count(id) from combo where category_id = #{categoryId}")
    Integer countByCategoryId(Long id);

    /**
     * 新增套餐
     * @param combo
     */
    @AutoFill(OperationType.INSERT)
    void insert(Combo combo);

    /**
     * 套餐分页查询
     * @param comboPageQueryDTO
     * @return
     */
    Page<ComboVO> pageQuery(ComboPageQueryDTO comboPageQueryDTO);

    /**
     * 根据id查询套餐
     * @param id
     * @return
     */
    @Select("select * from combo where id = #{id}")
    Combo getById(Long id);

    /**
     * 根据id删除套餐
     * @param comboId
     */
    @Delete("delete from combo where id = #{id}")
    void deleteById(Long comboId);

    /**
     * 根据id动态修改套餐数据
     * @param combo
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Combo combo);

    /**
     * 动态条件查询套餐
     * @param combo
     * @return
     */
    List<Combo> list(Combo combo);

    /**
     * 根据套餐id查询产品选项
     * @param comboId
     * @return
     */
    @Select("select bp.name, bp.copies, p.image, p.description " +
            "from combo_product bp left join product p on bp.product_id = p.id " +
            "where bp.combo_id = #{comboId}")
    List<ProductItemVO> getProductItemByComboId(Long comboId);

    /**
     * 根据条件统计套餐数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
