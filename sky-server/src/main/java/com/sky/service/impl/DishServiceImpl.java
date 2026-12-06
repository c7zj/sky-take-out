package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.BaseException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品业务实现。
 *
 * <p>所在层次：Service。负责菜品模块的业务规则，数据访问委托 DishMapper、
 * DishFlavorMapper 和 CategoryMapper。</p>
 *
 * <p>核心流程：
 * <ol>
 *   <li>新增：校验名称 / 分类 / 价格 / 图片 / 口味 -> 插入 dish -> 批量插入口味；</li>
 *   <li>分页：规范化 page / pageSize -> PageHelper -> 关联分类名称返回；</li>
 *   <li>删除：启售中或被套餐引用的菜品不能删 -> 删除口味 -> 批量删除菜品；</li>
 *   <li>详情：查菜品 -> 补分类名称 -> 查口味列表；</li>
 *   <li>编辑：校验并更新 dish -> 删除旧口味 -> 插入新口味；</li>
 *   <li>启停：校验状态和菜品存在性 -> 逐个更新 status；</li>
 *   <li>套餐选菜：只返回启售中的菜品。</li>
 * </ol>
 * </p>
 *
 * <p>关键设计：
 * <ul>
 *   <li>菜品只能关联 type=1 的菜品分类；</li>
 *   <li>新增菜品默认停售，status=0；</li>
 *   <li>口味 value 是 JSON 数组字符串，后端不解析，按字符串存取；</li>
 *   <li>涉及多表写入的方法加事务，避免菜品和口味不一致；</li>
 *   <li>公共字段由 AutoFillAspect 填充。</li>
 * </ul>
 * </p>
 */
@Service // 声明为 Spring 业务层 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class DishServiceImpl implements DishService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private static final int CATEGORY_TYPE_DISH = 1;
    private static final int DISH_NAME_MIN_LENGTH = 2;
    private static final int DISH_NAME_MAX_LENGTH = 20;
    private static final int DESCRIPTION_MAX_LENGTH = 200;
    private static final BigDecimal MAX_PRICE = new BigDecimal("999999.99");

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private DishMapper dishMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private DishFlavorMapper dishFlavorMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private CategoryMapper categoryMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private SetmealDishMapper setmealDishMapper;

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void save(DishDTO dishDTO) {
        validateDish(dishDTO);

        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        // 前端新增时已经传 0，这里兜底，避免没有状态字段时插入 null
        if (dish.getStatus() == null) {
            dish.setStatus(StatusConstant.DISABLE);
        }

        dishMapper.insert(dish);
        saveFlavors(dish.getId(), dishDTO.getFlavors());
        log.info("新增菜品成功：id={}, name={}", dish.getId(), dish.getName());
    }

    @Override // 重写父类 / 接口中的方法
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        int page = dishPageQueryDTO.getPage() == null || dishPageQueryDTO.getPage() < 1
                ? DEFAULT_PAGE : dishPageQueryDTO.getPage();
        int pageSize = dishPageQueryDTO.getPageSize() == null || dishPageQueryDTO.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE : Math.min(dishPageQueryDTO.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(page, pageSize);
        Page<DishVO> pageResult = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(pageResult.getTotal(), pageResult.getResult());
    }

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BaseException(MessageConstant.DISH_IDS_REQUIRED);
        }
        if (dishMapper.countOnSaleByIds(ids) > 0) {
            throw new BaseException(MessageConstant.DISH_ON_SALE);
        }

        // 菜品被套餐引用时不能删除
        if (setmealDishMapper.countByDishIds(ids) > 0) {
            throw new BaseException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        dishFlavorMapper.deleteByDishIds(ids);
        dishMapper.deleteByIds(ids);
        log.info("批量删除菜品成功：ids={}", ids);
    }

    @Override // 重写父类 / 接口中的方法
    public DishVO getById(Long id) {
        if (id == null) {
            throw new BaseException(MessageConstant.DISH_ID_REQUIRED);
        }
        Dish dish = dishMapper.getById(id);
        if (dish == null) {
            throw new BaseException(MessageConstant.DISH_NOT_FOUND);
        }

        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);

        Category category = categoryMapper.getById(dish.getCategoryId());
        if (category != null) {
            dishVO.setCategoryName(category.getName());
        }
        dishVO.setFlavors(dishFlavorMapper.listByDishId(id));
        return dishVO;
    }

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void update(DishDTO dishDTO) {
        if (dishDTO == null || dishDTO.getId() == null) {
            throw new BaseException(MessageConstant.DISH_ID_REQUIRED);
        }
        if (dishMapper.getById(dishDTO.getId()) == null) {
            throw new BaseException(MessageConstant.DISH_NOT_FOUND);
        }
        validateDish(dishDTO);

        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.update(dish);

        // 口味采用先删后插，避免逐条比对
        dishFlavorMapper.deleteByDishId(dishDTO.getId());
        saveFlavors(dishDTO.getId(), dishDTO.getFlavors());
        log.info("修改菜品成功：id={}, name={}", dishDTO.getId(), dishDTO.getName());
    }

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void startOrStop(Integer status, List<Long> ids) {
        if (!StatusConstant.ENABLE.equals(status) && !StatusConstant.DISABLE.equals(status)) {
            throw new BaseException(MessageConstant.INVALID_STATUS);
        }
        if (ids == null || ids.isEmpty()) {
            throw new BaseException(MessageConstant.DISH_IDS_REQUIRED);
        }
        // 先统一校验存在性，避免批量操作只成功一部分
        for (Long id : ids) {
            if (dishMapper.getById(id) == null) {
                throw new BaseException(MessageConstant.DISH_NOT_FOUND);
            }
        }
        for (Long id : ids) {
            Dish dish = Dish.builder()
                    .id(id)
                    .status(status)
                    .build();
            dishMapper.update(dish);
        }
        log.info("菜品状态变更：ids={}, status={}", ids, status);
    }

    @Override // 重写父类 / 接口中的方法
    public List<Dish> list(Long categoryId) {
        return dishMapper.list(categoryId);
    }

    /**
     * 新增 / 编辑共用的菜品字段校验
     */
    private void validateDish(DishDTO dishDTO) {
        if (dishDTO == null || !StringUtils.hasText(dishDTO.getName())) {
            throw new BaseException(MessageConstant.INVALID_DISH_NAME);
        }
        String name = dishDTO.getName().trim();
        if (name.length() < DISH_NAME_MIN_LENGTH || name.length() > DISH_NAME_MAX_LENGTH) {
            throw new BaseException(MessageConstant.INVALID_DISH_NAME);
        }
        dishDTO.setName(name);

        if (dishDTO.getCategoryId() == null) {
            throw new BaseException(MessageConstant.INVALID_DISH_CATEGORY);
        }
        Category category = categoryMapper.getById(dishDTO.getCategoryId());
        if (category == null || !Integer.valueOf(CATEGORY_TYPE_DISH).equals(category.getType())) {
            throw new BaseException(MessageConstant.INVALID_DISH_CATEGORY);
        }

        BigDecimal price = dishDTO.getPrice();
        if (price == null
                || price.compareTo(BigDecimal.ZERO) <= 0
                || price.scale() > 2
                || price.compareTo(MAX_PRICE) > 0) {
            throw new BaseException(MessageConstant.INVALID_DISH_PRICE);
        }

        if (!StringUtils.hasText(dishDTO.getImage()) || dishDTO.getImage().length() > 255) {
            throw new BaseException(MessageConstant.INVALID_DISH_IMAGE);
        }

        if (dishDTO.getDescription() != null
                && dishDTO.getDescription().length() > DESCRIPTION_MAX_LENGTH) {
            throw new BaseException(MessageConstant.INVALID_DISH_DESCRIPTION);
        }

        if (dishDTO.getStatus() != null
                && !StatusConstant.ENABLE.equals(dishDTO.getStatus())
                && !StatusConstant.DISABLE.equals(dishDTO.getStatus())) {
            throw new BaseException(MessageConstant.INVALID_STATUS);
        }

        if (dishDTO.getFlavors() != null) {
            for (DishFlavor flavor : dishDTO.getFlavors()) {
                if (flavor == null
                        || !StringUtils.hasText(flavor.getName())
                        || !StringUtils.hasText(flavor.getValue())
                        || flavor.getName().length() > 32
                        || flavor.getValue().length() > 255) {
                    throw new BaseException(MessageConstant.INVALID_DISH_FLAVOR);
                }
            }
        }
    }

    /**
     * 批量保存口味，忽略前端回传的旧 id / dishId
     */
    private void saveFlavors(Long dishId, List<DishFlavor> flavors) {
        if (flavors == null || flavors.isEmpty()) {
            return;
        }
        for (DishFlavor flavor : flavors) {
            flavor.setId(null);
            flavor.setDishId(dishId);
        }
        dishFlavorMapper.insertBatch(flavors);
    }
}
