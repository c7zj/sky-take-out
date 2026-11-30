package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

/**
 * 菜品业务接口。
 *
 * <p>作用：定义菜品模块的业务能力，Controller 面向接口调用，
 * 具体实现见 DishServiceImpl。</p>
 *
 * <p>方法覆盖：
 * <ul>
 *   <li>save：新增菜品及其口味；</li>
 *   <li>pageQuery：分页查询；</li>
 *   <li>deleteBatch：批量删除，启售中的菜品不能删；</li>
 *   <li>getById：编辑回显，包含分类名称和口味；</li>
 *   <li>update：修改菜品，口味采用先删后插；</li>
 *   <li>startOrStop：批量启售 / 停售；</li>
 *   <li>list：查询启售中的菜品，供套餐选择菜品。</li>
 * </ul>
 * </p>
 */
public interface DishService {

    /**
     * 新增菜品
     */
    void save(DishDTO dishDTO);

    /**
     * 菜品分页查询
     */
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 批量删除菜品
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据 id 查询菜品详情（含分类名称和口味）
     */
    DishVO getById(Long id);

    /**
     * 修改菜品
     */
    void update(DishDTO dishDTO);

    /**
     * 批量启售 / 停售
     */
    void startOrStop(Integer status, List<Long> ids);

    /**
     * 查询启售中的菜品，可按分类过滤
     */
    List<Dish> list(Long categoryId);
}
