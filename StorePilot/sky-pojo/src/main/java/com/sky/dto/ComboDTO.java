package com.sky.dto;

import com.sky.entity.ComboProduct;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ComboDTO implements Serializable {

    private Long id;

    //分类id
    private Long categoryId;

    //组合名称
    private String name;

    //组合价格
    private BigDecimal price;

    //状态 0:停用 1:启用
    private Integer status;

    //描述信息
    private String description;

    //图片
    private String image;

    //组合商品关系
    private List<ComboProduct> comboProducts = new ArrayList<>();

}
