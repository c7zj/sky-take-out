package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.SetmealVO;

import java.util.List;

/**
 * 套餐业务接口。
 *
 * <p>作用：定义套餐模块的业务能力，Controller 面向接口调用，
 * 具体实现见 SetmealServiceImpl。</p>
 *
 * <p>方法覆盖：
 * <ul>
 *   <li>save：新增套餐及其菜品；</li>
 *   <li>pageQuery：分页查询；</li>
 *   <li>deleteBatch：批量删除，启售中的套餐不能删；</li>
 *   <li>getById：编辑回显，包含分类名称和套餐菜品；</li>
 *   <li>update：修改套餐，菜品关系采用先删后插；</li>
 *   <li>startOrStop：批量启售 / 停售，启售前检查菜品状态；</li>
 *   <li>list：查询启售中的套餐。</li>
 * </ul>
 * </p>
 */
public interface SetmealService {

    /**
     * 新增套餐
     */
    void save(SetmealDTO setmealDTO);

    /**
     * 套餐分页查询
     */
    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    /**
     * 批量删除套餐
     */
    void deleteBatch(List<Long> ids);

    /**
     * 根据 id 查询套餐详情（含分类名称和套餐菜品）
     */
    SetmealVO getById(Long id);

    /**
     * 修改套餐
     */
    void update(SetmealDTO setmealDTO);

    /**
     * 批量启售 / 停售
     */
    void startOrStop(Integer status, List<Long> ids);

    /**
     * 查询启售中的套餐，可按分类过滤
     */
    List<Setmeal> list(Long categoryId);
}
