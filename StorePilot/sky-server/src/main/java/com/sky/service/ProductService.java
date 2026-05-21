package com.sky.service;

import com.sky.dto.ProductDTO;
import com.sky.dto.ProductPageQueryDTO;
import com.sky.entity.Product;
import com.sky.result.PageResult;
import com.sky.vo.ProductVO;

import java.util.List;

public interface ProductService {

    /**
     * 新增商品和对应的规格
     * @param productDTO
     */
    public void saveWithSpecs(ProductDTO productDTO);

    /**
     * 商品分页查询
     * @param productPageQueryDTO
     * @return
     */
    PageResult pageQuery(ProductPageQueryDTO productPageQueryDTO);

    /**
     * 商品批量删除
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据id查询商品和对应的规格数据
     * @param id
     * @return
     */
    ProductVO getByIdWithSpecs(Long id);

    /**
     * 根据id修改商品基本信息和对应的规格信息
     * @param productDTO
     */
    void updateWithSpecs(ProductDTO productDTO);

    /**
     * 根据分类id查询商品
     * @param categoryId
     * @return
     */
    List<Product> list(Long categoryId);

    /**
     * 上架、下架商品
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 条件查询商品和规格
     * @param product
     * @return
     */
    List<ProductVO> listWithSpecs(Product product);
}
