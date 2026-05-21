package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.ProductDTO;
import com.sky.dto.ProductPageQueryDTO;
import com.sky.entity.Product;
import com.sky.entity.ProductSpec;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.ProductSpecMapper;
import com.sky.mapper.ProductMapper;
import com.sky.mapper.ComboProductMapper;
import com.sky.mapper.ComboMapper;
import com.sky.result.PageResult;
import com.sky.service.ProductService;
import com.sky.vo.ProductVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private ProductSpecMapper productSpecMapper;
    @Autowired
    private ComboProductMapper comboProductMapper;
    @Autowired
    private ComboMapper comboMapper;

    /**
     * 新增商品和对应的规格
     * @param productDTO
     * @return
     */
    @Transactional //事务注解，保证事务的原子性
    public void saveWithSpecs(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO,product);
        //从商品表插入1条数据
        productMapper.insert(product);
        //获取insert语句上成的主键值
        Long productId = product.getId();

        List<ProductSpec> specs = productDTO.getSpecs();
        if(specs != null && specs.size() > 0){
            specs.forEach(productSpec -> {
                productSpec.setProductId(productId);
            });
            //从规格表插入n条数据
            productSpecMapper.insertBatch(specs);
        }
    }

    /**
     * 商品分页查询
     * @param productPageQueryDTO
     * @return
     */
    public PageResult pageQuery(ProductPageQueryDTO productPageQueryDTO) {
        // 开始分页查询
        PageHelper.startPage(productPageQueryDTO.getPage(),productPageQueryDTO.getPageSize());
        Page<ProductVO> page = productMapper.pageQuery(productPageQueryDTO);
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 商品批量删除
     * @param ids
     */
    public void deleteBatch(List<Long> ids) {
        //判断当前商品是否能够删除
        //是否存在上架中的商品？
        for (Long id : ids) {
            Product product = productMapper.getById(id);
            if(product.getStatus() == StatusConstant.ENABLE){
                //上架中不能删除
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        //是否被组合关联了？
        List<Long> comboIds = comboProductMapper.getComboIdsByProductIds(ids);
        if(comboIds != null && comboIds.size() > 0){
            //当前商品被组合关联，不能删除
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_COMBO);
        }
        //删除商品表中的商品数据
/*        for (Long id : ids) {
            productMapper.deleteById(id);
            //删除商品关联的规格数据，不查了直接删
            productSpecMapper.deleteByProductId(id);
        }*/

        //根据商品id集合批量删除商品数据
        //sql: delete from product where id in (?,?,?)
         productMapper.deleteByIds(ids);
        //根据商品id集合批量删除关联的规格数据
        //sql: delete from product_spec where product_id in (?,?,?)
        productSpecMapper.deleteByProductIds(ids);
    }

    /**
     * 根据id查询商品和对应的规格数据
     * @param id
     * @return
     */
    public ProductVO getByIdWithSpecs(Long id){
        //根据id查询商品数据
        Product product = productMapper.getById(id);
        //根据商品id查询规格数据
        List<ProductSpec> productSpecs = productSpecMapper.getByProductId(id);
        //将查询到的数据封装到VO
        ProductVO productVO = new ProductVO();
        BeanUtils.copyProperties(product,productVO);
        productVO.setSpecs(productSpecs);
        return productVO;
    }

    /**
     * 根据id修改商品基本信息和对应的规格信息
     * @param productDTO
     */
    public void updateWithSpecs(ProductDTO productDTO) {
        Product product = new Product();
        BeanUtils.copyProperties(productDTO,product);
        //修改商品表基本信息
        productMapper.update(product);
        //删除原有的规格数据
        productSpecMapper.deleteByProductId(productDTO.getId());
        //重新插入规格数据
        List<ProductSpec> specs = productDTO.getSpecs();
        if(specs != null && specs.size() > 0){
            specs.forEach(productSpec -> {
                productSpec.setProductId(productDTO.getId());
            });
            //向规格表插入n条数据
            productSpecMapper.insertBatch(specs);
        }
    }

    /**
     * 根据分类id查询商品
     * @param categoryId
     * @return
     */
    public List<Product> list(Long categoryId) {
        Product product = Product.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return productMapper.list(product);
    }

    /**
     * 上架、下架商品
     * @param status
     * @param id
     */
    public void startOrStop(Integer status, Long id) {
        Product product = Product.builder()
                .status(status)
                .id(id)
                .build();
        productMapper.update(product);
    }

    /**
     * 条件查询商品和规格
     * @param product
     * @return
     */
    public List<ProductVO> listWithSpecs(Product product) {
        List<Product> productList = productMapper.list(product);

        List<ProductVO> productVOList = new ArrayList<>();

        for (Product d : productList) {
            ProductVO productVO = new ProductVO();
            BeanUtils.copyProperties(d,productVO);

            //根据商品id查询对应的规格
            List<ProductSpec> specs = productSpecMapper.getByProductId(d.getId());

            productVO.setSpecs(specs);
            productVOList.add(productVO);
        }
        return productVOList;
    }
}
