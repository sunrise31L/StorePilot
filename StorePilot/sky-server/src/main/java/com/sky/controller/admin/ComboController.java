package com.sky.controller.admin;

import com.sky.dto.ComboDTO;
import com.sky.dto.ComboPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.ComboService;
import com.sky.vo.ComboVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 组合管理
 */
@RestController
@RequestMapping("/admin/combo")
@Tag(name = "组合相关接口")
@Slf4j
public class ComboController {

    @Autowired
    private ComboService comboService;

    /**
     * 新增组合
     * @param comboDTO
     * @return
     */
    @PostMapping
    @Operation(summary = "新增组合")
    @CacheEvict(cacheNames = "comboCache",key = "#comboDTO.categoryId")
    public Result save(@RequestBody ComboDTO comboDTO){
        log.info("新增组合：{}",comboDTO);
        comboService.saveWithProduct(comboDTO);
        return Result.success();
    }

    /**
     * 组合分页查询
     * @param comboPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    @Operation(summary = "组合分页查询")
    public Result<PageResult> page(ComboPageQueryDTO comboPageQueryDTO){
        log.info("组合分页查询，参数为：{}",comboPageQueryDTO);
        PageResult pageResult = comboService.pageQuery(comboPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 组合批量删除
     * @param ids
     * @return
     */
    @DeleteMapping
    @Operation(summary = "批量修改组合")
    @CacheEvict(cacheNames = "comboCache",allEntries = true)
    public Result delete(@RequestParam List<Long> ids){
        log.info("组合批量删除：{}",ids);
        comboService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 根据id查询组合，用于修改页面回显数据
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询组合")
    public Result<ComboVO> getById(@PathVariable Long id){
        log.info("根据id查询组合：{}",id);
        ComboVO comboVO = comboService.getByIdWithProduct(id);
        return Result.success(comboVO);
    }

    /**
     * 修改组合
     * @param comboDTO
     * @return
     */
    @PutMapping
    @Operation(summary = "修改组合")
    @CacheEvict(cacheNames = "comboCache",allEntries = true)
    public Result update(@RequestBody ComboDTO comboDTO){
        log.info("修改组合：{}",comboDTO);
        comboService.update(comboDTO);
        return Result.success();
    }

    /**
     * 组合上架、下架
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @Operation(summary = "组合上架、下架")
    @CacheEvict(cacheNames = "comboCache",allEntries = true)
    public Result startOrStop(@PathVariable Integer status,Long id){
        log.info("商品上架、下架：{},{}",status,id);
        comboService.startOrStop(status,id);
        return Result.success();
    }
}
