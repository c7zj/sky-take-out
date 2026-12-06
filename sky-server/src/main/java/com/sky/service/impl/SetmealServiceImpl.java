package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.BaseException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 套餐业务实现。
 *
 * <p>所在层次：Service。负责套餐模块的业务规则，数据访问委托 SetmealMapper、
 * SetmealDishMapper、CategoryMapper 和 DishMapper。</p>
 *
 * <p>核心流程：
 * <ol>
 *   <li>新增：校验名称 / 分类 / 价格 / 图片 / 菜品 -> 插入 setmeal -> 插入 setmeal_dish；</li>
 *   <li>分页：规范化 page / pageSize -> PageHelper -> 关联分类名称返回；</li>
 *   <li>删除：启售中的套餐不能删 -> 删除套餐菜品关系 -> 删除套餐；</li>
 *   <li>详情：查套餐 -> 补分类名称 -> 查套餐菜品；</li>
 *   <li>编辑：校验并更新套餐 -> 删除旧套餐菜品 -> 插入新套餐菜品；</li>
 *   <li>启停：启售前检查套餐不为空且所有菜品都在启售 -> 更新状态；</li>
 *   <li>查询：只返回启售中的套餐。</li>
 * </ol>
 * </p>
 *
 * <p>关键设计：
 * <ul>
 *   <li>套餐只能关联 type=2 的套餐分类；</li>
 *   <li>新增套餐默认停售，status=0；</li>
 *   <li>setmeal_dish 的 name / price 从 dish 表重新查询快照，不信任前端；</li>
 *   <li>套餐启售前检查套餐内所有菜品是否启售，避免卖出缺货套餐；</li>
 *   <li>涉及多表写入的方法加事务；公共字段由 AutoFillAspect 填充。</li>
 * </ul>
 * </p>
 */
@Service // 声明为 Spring 业务层 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class SetmealServiceImpl implements SetmealService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private static final int CATEGORY_TYPE_SETMEAL = 2;
    private static final int SETMEAL_NAME_MIN_LENGTH = 2;
    private static final int SETMEAL_NAME_MAX_LENGTH = 20;
    private static final int DESCRIPTION_MAX_LENGTH = 200;
    private static final BigDecimal MAX_PRICE = new BigDecimal("999999.99");

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private SetmealMapper setmealMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private SetmealDishMapper setmealDishMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private CategoryMapper categoryMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private DishMapper dishMapper;

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void save(SetmealDTO setmealDTO) {
        validateSetmeal(setmealDTO);

        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        // 前端新增时已经传 0，这里兜底，避免没有状态字段时插入 null
        if (setmeal.getStatus() == null) {
            setmeal.setStatus(StatusConstant.DISABLE);
        }

        setmealMapper.insert(setmeal);
        saveSetmealDishes(setmeal.getId(), setmealDTO.getSetmealDishes());
        log.info("新增套餐成功：id={}, name={}", setmeal.getId(), setmeal.getName());
    }

    @Override // 重写父类 / 接口中的方法
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        int page = setmealPageQueryDTO.getPage() == null || setmealPageQueryDTO.getPage() < 1
                ? DEFAULT_PAGE : setmealPageQueryDTO.getPage();
        int pageSize = setmealPageQueryDTO.getPageSize() == null || setmealPageQueryDTO.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE : Math.min(setmealPageQueryDTO.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(page, pageSize);
        Page<SetmealVO> pageResult = setmealMapper.pageQuery(setmealPageQueryDTO);
        return new PageResult(pageResult.getTotal(), pageResult.getResult());
    }

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BaseException(MessageConstant.SETMEAL_IDS_REQUIRED);
        }
        if (setmealMapper.countOnSaleByIds(ids) > 0) {
            throw new BaseException(MessageConstant.SETMEAL_ON_SALE);
        }

        // TODO 订单模块完成后补充：套餐被历史订单引用时是否允许删除
        setmealDishMapper.deleteBySetmealIds(ids);
        setmealMapper.deleteByIds(ids);
        log.info("批量删除套餐成功：ids={}", ids);
    }

    @Override // 重写父类 / 接口中的方法
    public SetmealVO getById(Long id) {
        if (id == null) {
            throw new BaseException(MessageConstant.SETMEAL_ID_REQUIRED);
        }
        Setmeal setmeal = setmealMapper.getById(id);
        if (setmeal == null) {
            throw new BaseException(MessageConstant.SETMEAL_NOT_FOUND);
        }

        SetmealVO setmealVO = new SetmealVO();
        BeanUtils.copyProperties(setmeal, setmealVO);
        Category category = categoryMapper.getById(setmeal.getCategoryId());
        if (category != null) {
            setmealVO.setCategoryName(category.getName());
        }
        setmealVO.setSetmealDishes(setmealDishMapper.listBySetmealId(id));
        return setmealVO;
    }

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void update(SetmealDTO setmealDTO) {
        if (setmealDTO == null || setmealDTO.getId() == null) {
            throw new BaseException(MessageConstant.SETMEAL_ID_REQUIRED);
        }
        if (setmealMapper.getById(setmealDTO.getId()) == null) {
            throw new BaseException(MessageConstant.SETMEAL_NOT_FOUND);
        }
        validateSetmeal(setmealDTO);

        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        setmealMapper.update(setmeal);

        // 套餐菜品采用先删后插，避免逐条比对
        setmealDishMapper.deleteBySetmealId(setmealDTO.getId());
        saveSetmealDishes(setmealDTO.getId(), setmealDTO.getSetmealDishes());
        log.info("修改套餐成功：id={}, name={}", setmealDTO.getId(), setmealDTO.getName());
    }

    @Override // 重写父类 / 接口中的方法
    @Transactional(rollbackFor = Exception.class) // 事务：方法内数据库操作要么全部成功，要么全部回滚
    public void startOrStop(Integer status, List<Long> ids) {
        if (!StatusConstant.ENABLE.equals(status) && !StatusConstant.DISABLE.equals(status)) {
            throw new BaseException(MessageConstant.INVALID_STATUS);
        }
        if (ids == null || ids.isEmpty()) {
            throw new BaseException(MessageConstant.SETMEAL_IDS_REQUIRED);
        }

        // 先统一校验，避免批量操作只成功一部分
        for (Long id : ids) {
            if (setmealMapper.getById(id) == null) {
                throw new BaseException(MessageConstant.SETMEAL_NOT_FOUND);
            }
            if (StatusConstant.ENABLE.equals(status)) {
                if (setmealDishMapper.countBySetmealId(id) == 0) {
                    throw new BaseException(MessageConstant.INVALID_SETMEAL_DISH);
                }
                if (setmealDishMapper.countStoppedDishesBySetmealId(id) > 0) {
                    throw new BaseException(MessageConstant.SETMEAL_ENABLE_FAILED);
                }
            }
        }

        for (Long id : ids) {
            Setmeal setmeal = Setmeal.builder()
                    .id(id)
                    .status(status)
                    .build();
            setmealMapper.update(setmeal);
        }
        log.info("套餐状态变更：ids={}, status={}", ids, status);
    }

    @Override // 重写父类 / 接口中的方法
    public List<Setmeal> list(Long categoryId) {
        return setmealMapper.list(categoryId);
    }

    /**
     * 新增 / 编辑共用的套餐字段校验。
     * <p>会从 dish 表重新查询菜品名称和价格，写入 setmealDish 快照。</p>
     */
    private void validateSetmeal(SetmealDTO setmealDTO) {
        if (setmealDTO == null || !StringUtils.hasText(setmealDTO.getName())) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_NAME);
        }
        String name = setmealDTO.getName().trim();
        if (name.length() < SETMEAL_NAME_MIN_LENGTH || name.length() > SETMEAL_NAME_MAX_LENGTH) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_NAME);
        }
        setmealDTO.setName(name);

        if (setmealDTO.getCategoryId() == null) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_CATEGORY);
        }
        Category category = categoryMapper.getById(setmealDTO.getCategoryId());
        if (category == null || !Integer.valueOf(CATEGORY_TYPE_SETMEAL).equals(category.getType())) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_CATEGORY);
        }

        BigDecimal price = setmealDTO.getPrice();
        if (price == null
                || price.compareTo(BigDecimal.ZERO) <= 0
                || price.scale() > 2
                || price.compareTo(MAX_PRICE) > 0) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_PRICE);
        }

        if (!StringUtils.hasText(setmealDTO.getImage()) || setmealDTO.getImage().length() > 255) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_IMAGE);
        }

        if (setmealDTO.getDescription() != null
                && setmealDTO.getDescription().length() > DESCRIPTION_MAX_LENGTH) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_DESCRIPTION);
        }

        if (setmealDTO.getStatus() != null
                && !StatusConstant.ENABLE.equals(setmealDTO.getStatus())
                && !StatusConstant.DISABLE.equals(setmealDTO.getStatus())) {
            throw new BaseException(MessageConstant.INVALID_STATUS);
        }

        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes == null || setmealDishes.isEmpty()) {
            throw new BaseException(MessageConstant.INVALID_SETMEAL_DISH);
        }

        Set<Long> dishIds = new HashSet<>();
        for (SetmealDish setmealDish : setmealDishes) {
            if (setmealDish == null || setmealDish.getDishId() == null) {
                throw new BaseException(MessageConstant.INVALID_SETMEAL_DISH);
            }
            if (setmealDish.getCopies() == null || setmealDish.getCopies() <= 0) {
                throw new BaseException(MessageConstant.INVALID_COPIES);
            }
            if (!dishIds.add(setmealDish.getDishId())) {
                throw new BaseException(MessageConstant.INVALID_SETMEAL_DISH);
            }

            Dish dish = dishMapper.getById(setmealDish.getDishId());
            if (dish == null) {
                throw new BaseException(MessageConstant.SETMEAL_DISH_NOT_FOUND);
            }
            // 名称和价格使用菜品当前值做快照，不信任前端传值
            setmealDish.setName(dish.getName());
            setmealDish.setPrice(dish.getPrice());
        }
    }

    /**
     * 批量保存套餐菜品关系，忽略前端回传的旧 id / setmealId
     */
    private void saveSetmealDishes(Long setmealId, List<SetmealDish> setmealDishes) {
        if (setmealDishes == null || setmealDishes.isEmpty()) {
            return;
        }
        for (SetmealDish setmealDish : setmealDishes) {
            setmealDish.setId(null);
            setmealDish.setSetmealId(setmealId);
        }
        setmealDishMapper.insertBatch(setmealDishes);
    }
}
