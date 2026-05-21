package com.sky.controller.admin;

import com.sky.dto.ProductDTO;
import com.sky.dto.ProductPageQueryDTO;
import com.sky.entity.Product;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * 商品管理
 */
@RestController
@RequestMapping("/admin/product")
@Tag(name = "商品相关接口")
@Slf4j
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 清理缓存数据
     * @param pattern
     */
    private void cleanCache(String pattern){
        Set keys = redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }

    /**
     * 新增商品
     * @param productDTO
     * @return
     */
    @PostMapping
    @Operation(summary = "新增商品")
    public Result save(@RequestBody ProductDTO productDTO){
        log.info("新增商品：{}",productDTO);
        productService.saveWithSpecs(productDTO);
        //清理缓存数据
        String key = "product_" + productDTO.getCategoryId();
        cleanCache(key);
        return Result.success();
    }

    /**
     * 商品分页查询
     * @param productPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @Operation(summary = "商品分页查询")
    public Result<PageResult> page(ProductPageQueryDTO productPageQueryDTO) {
        log.info("商品分页查询，参数为：{}", productPageQueryDTO);
        PageResult pageResult = productService.pageQuery(productPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 商品批量删除
     * @param ids
     * @return
     */
    @DeleteMapping
    @Operation(summary = "商品批量删除")
    public Result delete(@RequestParam List<Long> ids){
        log.info("商品批量删除：{}",ids);
        productService.deleteBatch(ids);
        //将所有的商品缓存数据清理掉，所有以product_开头的key
        cleanCache("product_*");
        return Result.success();
    }

    /**
     * 根据id查询商品
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询商品")
    public Result<ProductVO> getById(@PathVariable Long id){
        log.info("根据id查询商品:{}",id);
        ProductVO productVO = productService.getByIdWithSpecs(id);
        return Result.success(productVO);
    }

    /**
     * 修改商品
     * @param productDTO
     * @return
     */
    @PutMapping
    @Operation(summary = "修改商品")
    public Result update(@RequestBody ProductDTO productDTO){
        log.info("修改商品:{}",productDTO);
        productService.updateWithSpecs(productDTO);
        //将所有的商品缓存数据清理掉，所有以product_开头的key
        cleanCache("product_*");
        return Result.success();
    }

    /**
     * 根据分类id查询商品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "根据分类id查询商品")
    public Result<List<Product>> list(Long categoryId){
        List<Product> list = productService.list(categoryId);
        return Result.success(list);
    }

    /**
     * 上架、下架商品
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @Operation(summary = "上架、下架商品")
    public Result startOrStop(@PathVariable Integer status,Long id){
        log.info("上架、下架商品：{}，{}",status,id);
        productService.startOrStop(status,id);
        //将所有的商品缓存数据清理掉，所有以product_开头的key
        cleanCache("product_*");
        return Result.success();
    }
}
