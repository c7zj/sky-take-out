package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.exception.BaseException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 分类业务实现。
 *
 * <p>所在层次：Service。负责分类模块的业务规则，数据访问委托 CategoryMapper。</p>
 *
 * <p>核心流程：
 * <ol>
 *   <li>新增：名称 / 类型 / 排序校验 -> 同类型下名称查重 -> 默认启用 -> 插入；</li>
 *   <li>分页：规范化 page / pageSize -> PageHelper -> 返回 PageResult；</li>
 *   <li>删除：分类存在性校验 -> 关联菜品 / 套餐校验 -> 删除；</li>
 *   <li>编辑：id / 名称 / 排序校验 -> 名称查重 -> 只更新 name、type、sort；</li>
 *   <li>启用禁用：状态和分类存在性校验 -> 只更新 status；</li>
 *   <li>按类型查询：只返回启用中的分类，供菜品 / 套餐下拉框使用。</li>
 * </ol>
 * </p>
 *
 * <p>关键设计：
 * <ul>
 *   <li>新增时 type 必填，编辑时前端不传 type，沿用数据库中的原类型；</li>
 *   <li>名称在同一类型下唯一，数据库唯一索引仍是最终兜底；</li>
 *   <li>status 只能通过启用 / 禁用接口修改，编辑接口不接收 status；</li>
 *   <li>公共字段由 AutoFillAspect 填充，业务代码不手写。</li>
 * </ul>
 * </p>
 */
@Service // 声明为 Spring 业务层 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class CategoryServiceImpl implements CategoryService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private static final int CATEGORY_TYPE_DISH = 1;
    private static final int CATEGORY_TYPE_SETMEAL = 2;
    private static final int MAX_NAME_LENGTH = 32;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private CategoryMapper categoryMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private DishMapper dishMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private SetmealMapper setmealMapper;

    @Override // 重写父类 / 接口中的方法
    public void save(CategoryDTO categoryDTO) {
        String name = validateAndNormalizeName(categoryDTO);
        validateType(categoryDTO.getType());

        int sort = categoryDTO.getSort() == null ? 0 : categoryDTO.getSort();
        validateSort(sort);

        // 同一类型下名称不能重复，数据库唯一索引是最终兜底
        if (categoryMapper.countByNameAndType(name, categoryDTO.getType()) > 0) {
            throw new BaseException(MessageConstant.CATEGORY_NAME_EXISTS);
        }

        Category category = Category.builder()
                .type(categoryDTO.getType())
                .name(name)
                .sort(sort)
                .status(StatusConstant.ENABLE)
                .build();
        categoryMapper.insert(category);
        log.info("新增分类成功：id={}, type={}, name={}",
                category.getId(), category.getType(), category.getName());
    }

    @Override // 重写父类 / 接口中的方法
    public PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        int page = categoryPageQueryDTO.getPage() == null || categoryPageQueryDTO.getPage() < 1
                ? DEFAULT_PAGE : categoryPageQueryDTO.getPage();
        int pageSize = categoryPageQueryDTO.getPageSize() == null || categoryPageQueryDTO.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE : Math.min(categoryPageQueryDTO.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(page, pageSize);
        Page<Category> pageResult = categoryMapper.pageQuery(categoryPageQueryDTO);
        return new PageResult(pageResult.getTotal(), pageResult.getResult());
    }

    @Override // 重写父类 / 接口中的方法
    public void deleteById(Long id) {
        if (id == null) {
            throw new BaseException(MessageConstant.CATEGORY_ID_REQUIRED);
        }
        if (categoryMapper.getById(id) == null) {
            throw new BaseException(MessageConstant.CATEGORY_NOT_FOUND);
        }

        // 分类下还有菜品或套餐时不能删除
        if (dishMapper.countByCategoryId(id) > 0) {
            throw new BaseException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }
        if (setmealMapper.countByCategoryId(id) > 0) {
            throw new BaseException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }
        categoryMapper.deleteById(id);
        log.info("删除分类成功：id={}", id);
    }

    @Override // 重写父类 / 接口中的方法
    public void update(CategoryDTO categoryDTO) {
        if (categoryDTO == null || categoryDTO.getId() == null) {
            throw new BaseException(MessageConstant.CATEGORY_ID_REQUIRED);
        }

        Category existing = categoryMapper.getById(categoryDTO.getId());
        if (existing == null) {
            throw new BaseException(MessageConstant.CATEGORY_NOT_FOUND);
        }

        String name = validateAndNormalizeName(categoryDTO);
        // 前端编辑表单只提交 id、name、sort，不提交 type；
        // 因此 type 为空时沿用数据库中的原类型，避免把分类改成错误类型。
        Integer type = categoryDTO.getType() == null ? existing.getType() : categoryDTO.getType();
        validateType(type);
        if (categoryDTO.getSort() != null) {
            validateSort(categoryDTO.getSort());
        }

        if (categoryMapper.countByNameAndTypeExcludeId(name, type, categoryDTO.getId()) > 0) {
            throw new BaseException(MessageConstant.CATEGORY_NAME_EXISTS);
        }

        Category category = new Category();
        category.setId(categoryDTO.getId());
        category.setName(name);
        category.setType(type);
        category.setSort(categoryDTO.getSort());
        categoryMapper.update(category);
        log.info("修改分类成功：id={}, name={}", categoryDTO.getId(), name);
    }

    @Override // 重写父类 / 接口中的方法
    public void startOrStop(Integer status, Long id) {
        if (!StatusConstant.ENABLE.equals(status) && !StatusConstant.DISABLE.equals(status)) {
            throw new BaseException(MessageConstant.INVALID_STATUS);
        }
        if (id == null) {
            throw new BaseException(MessageConstant.CATEGORY_ID_REQUIRED);
        }
        if (categoryMapper.getById(id) == null) {
            throw new BaseException(MessageConstant.CATEGORY_NOT_FOUND);
        }

        Category category = Category.builder()
                .id(id)
                .status(status)
                .build();
        categoryMapper.update(category);
        log.info("分类状态变更：id={}, status={}", id, status);
    }

    @Override // 重写父类 / 接口中的方法
    public List<Category> list(Integer type) {
        if (type != null) {
            validateType(type);
        }
        return categoryMapper.list(type);
    }

    /**
     * 校验分类名称并返回去除首尾空格后的值
     */
    private String validateAndNormalizeName(CategoryDTO categoryDTO) {
        if (categoryDTO == null || !StringUtils.hasText(categoryDTO.getName())) {
            throw new BaseException(MessageConstant.INVALID_CATEGORY_NAME);
        }
        String name = categoryDTO.getName().trim();
        if (name.length() > MAX_NAME_LENGTH) {
            throw new BaseException(MessageConstant.INVALID_CATEGORY_NAME);
        }
        return name;
    }

    /**
     * 分类类型只能是 1 菜品分类或 2 套餐分类
     */
    private void validateType(Integer type) {
        if (!Integer.valueOf(CATEGORY_TYPE_DISH).equals(type)
                && !Integer.valueOf(CATEGORY_TYPE_SETMEAL).equals(type)) {
            throw new BaseException(MessageConstant.INVALID_CATEGORY_TYPE);
        }
    }

    /**
     * 排序值不能为负；调用方保证传入非 null
     */
    private void validateSort(Integer sort) {
        if (sort == null || sort < 0) {
            throw new BaseException(MessageConstant.INVALID_SORT);
        }
    }
}
