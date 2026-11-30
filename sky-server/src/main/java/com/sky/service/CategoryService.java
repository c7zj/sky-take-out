package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;

import java.util.List;

/**
 * 分类业务接口。
 *
 * <p>作用：定义分类模块的业务能力，Controller 面向接口调用，
 * 具体实现见 CategoryServiceImpl。</p>
 *
 * <p>方法覆盖：
 * <ul>
 *   <li>save：新增分类；</li>
 *   <li>pageQuery：分页查询；</li>
 *   <li>deleteById：删除分类；</li>
 *   <li>update：修改分类；</li>
 *   <li>startOrStop：启用 / 禁用分类；</li>
 *   <li>list：按类型查询启用中的分类。</li>
 * </ul>
 * </p>
 */
public interface CategoryService {

    /**
     * 新增分类
     */
    void save(CategoryDTO categoryDTO);

    /**
     * 分类分页查询
     */
    PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据 id 删除分类
     */
    void deleteById(Long id);

    /**
     * 修改分类
     */
    void update(CategoryDTO categoryDTO);

    /**
     * 启用 / 禁用分类
     */
    void startOrStop(Integer status, Long id);

    /**
     * 按类型查询启用中的分类，type 为空时查询全部
     */
    List<Category> list(Integer type);
}
