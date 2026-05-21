package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.ComboDTO;
import com.sky.dto.ComboPageQueryDTO;
import com.sky.entity.Product;
import com.sky.entity.Combo;
import com.sky.entity.ComboProduct;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.ComboEnableFailedException;
import com.sky.mapper.ProductMapper;
import com.sky.mapper.ComboProductMapper;
import com.sky.mapper.ComboMapper;
import com.sky.result.PageResult;
import com.sky.service.ComboService;
import com.sky.vo.ProductItemVO;
import com.sky.vo.ComboVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 组合业务实现
 */
@Service
@Slf4j
public class ComboServiceImpl implements ComboService{

    @Autowired
    private ComboMapper comboMapper;
    @Autowired
    private ComboProductMapper comboProductMapper;
    @Autowired
    private ProductMapper productMapper;


    /**
     * 新增组合，同时需要保存组合和商品的关联关系
     * @param comboDTO
     */
    @Transactional
    public void saveWithProduct(ComboDTO comboDTO){
        Combo combo = new Combo();
        BeanUtils.copyProperties(comboDTO,combo);
        //向组合表插入数据
        comboMapper.insert(combo);
        //获取生成的组合id
        Long comboId = combo.getId();
        List<ComboProduct> comboProducts = comboDTO.getComboProducts();
        comboProducts.forEach(comboProduct -> {
            comboProduct.setComboId(comboId);
        });
        //保存组合和商品的关联关系
        comboProductMapper.insertBatch(comboProducts);
    }

    /**
     * 组合分页查询
     * @param comboPageQueryDTO
     * @return
     */
    public PageResult pageQuery(ComboPageQueryDTO comboPageQueryDTO) {
        PageHelper.startPage(comboPageQueryDTO.getPage(),comboPageQueryDTO.getPageSize());
        Page<ComboVO> page = comboMapper.pageQuery(comboPageQueryDTO);
        return new  PageResult(page.getTotal(),page.getResult());
    }

    /**
     *  组合批量删除
     * @param ids
     */
    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            Combo combo = comboMapper.getById(id);
            if(combo.getStatus() == StatusConstant.ENABLE){
                //上架不能删
                throw new DeletionNotAllowedException(MessageConstant.COMBO_ON_SALE);
            }
            ids.forEach(comboId -> {
                comboMapper.deleteById(comboId);
                comboProductMapper.deleteByComboId(comboId);
            });
        }
    }

    /**
     * 根据id查询组合和组合商品关系
     * @param id
     * @return
     */
    public ComboVO getByIdWithProduct(Long id) {
        //根据id查询组合数据
        Combo combo = comboMapper.getById(id);
        //根据组合id查询与组合关联的商品数据
        List<ComboProduct> comboProducts = comboProductMapper.getByComboId(id);
        //将查询到的数据封装到VO
        ComboVO comboVO = new ComboVO();
        BeanUtils.copyProperties(combo,comboVO);
        comboVO.setComboProducts(comboProducts);
        return comboVO;
    }

    /**
     * 修改组合
     * @param comboDTO
     */
    @Transactional
    public void update(ComboDTO comboDTO) {
        Combo combo = new Combo();
        BeanUtils.copyProperties(comboDTO,combo);
        //修改组合表，执行update
        comboMapper.update(combo);
        //删除组合和商品的关联关系，操作combo_product表，执行delete
        comboProductMapper.deleteByComboId(combo.getId());
        List<ComboProduct> comboProducts = comboDTO.getComboProducts();
        comboProducts.forEach(comboProduct -> {
            comboProduct.setComboId(combo.getId());
        });
        //重新插入组合和商品的关联关系，操作combo_product表，执行insert
        comboProductMapper.insertBatch(comboProducts);
    }

    /**
     * 组合上架、下架
     * @param status
     * @param id
     */
    public void startOrStop(Integer status, Long id) {
        //上架组合时，判断组合内是否有下架商品，有下架商品提示"组合内包含未上架商品，无法上架"
        if(status == StatusConstant.ENABLE){
            List<Product> productList = productMapper.getByComboId(id);
            if(productList != null && productList.size() > 0){
                productList.forEach(product -> {
                    if(StatusConstant.DISABLE.equals(product.getStatus())){
                        throw new ComboEnableFailedException(MessageConstant.COMBO_ENABLE_FAILED);
                    }
                });
            }
        }
        Combo combo = Combo.builder()
                .id(id)
                .status(status)
                .build();
        comboMapper.update(combo);
    }

    /**
     * 条件查询
     * @param combo
     * @return
     */
    public List<Combo> list(Combo combo) {
        List<Combo> list = comboMapper.list(combo);
        return list;
    }

    /**
     * 根据id查询商品选项
     * @param id
     * @return
     */
    public List<ProductItemVO> getProductItemById(Long id) {
        return comboMapper.getProductItemByComboId(id);
    }
}
