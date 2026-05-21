package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Product;
import com.sky.result.Result;
import com.sky.service.ProductService;
import com.sky.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userProductController")
@RequestMapping("/user/product")
@Slf4j
@Tag(name = "C端-商品浏览接口")
public class ProductController {
    @Autowired
    private ProductService productService;
    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    /**
     * 根据分类id查询商品
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "根据分类id查询商品")
    public Result<List<ProductVO>> list(Long categoryId) {

        //构造redis中的key，规则：product_分类id
        String key = "product_" + categoryId;
        //查询redis中是否存在商品数据
        List<ProductVO> list = (List<ProductVO>) redisTemplate.opsForValue().get(key);
        if(list != null && list.size() > 0){
            //如果存在直接返回，无需查询数据库
            return Result.success(list);
        }

        Product product = new Product();
        product.setCategoryId(categoryId);
        product.setStatus(StatusConstant.ENABLE);//查询上架中的商品
        //如果不存在，则查询数据库，将查询到的数据放入redis中
        list = productService.listWithSpecs(product);
        redisTemplate.opsForValue().set(key,list);
        return Result.success(list);
    }

}
