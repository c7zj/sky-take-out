package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品口味数据访问接口（MyBatis Mapper）。
 *
 * <p>所在层次：Mapper。口味表没有公共审计字段，操作比较简单：</p>
 * <ul>
 *   <li>insertBatch：批量插入口味，SQL 见 DishFlavorMapper.xml；</li>
 *   <li>listByDishId：查询某个菜品的全部口味，用于编辑回显；</li>
 *   <li>deleteByDishId：编辑菜品前删除旧口味；</li>
 *   <li>deleteByDishIds：删除菜品时一并清理口味。</li>
 * </ul>
 *
 * <p>注意：value 是 JSON 数组字符串，Mapper 不解析，只做存取。</p>
 */
@Mapper // MyBatis：为接口生成代理实现类
public interface DishFlavorMapper {

    /**
     * 批量插入菜品口味
     */
    int insertBatch(@Param("flavors") List<DishFlavor> flavors); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 查询某个菜品的全部口味
     */
    @Select("select id, dish_id, name, value from dish_flavor where dish_id = #{dishId} order by id asc") // MyBatis：注解方式编写查询 SQL
    List<DishFlavor> listByDishId(Long dishId);

    /**
     * 删除某个菜品的全部口味
     */
    @Delete("delete from dish_flavor where dish_id = #{dishId}") // MyBatis：注解方式编写删除 SQL
    int deleteByDishId(Long dishId);

    /**
     * 批量删除多个菜品的口味，SQL 见 DishFlavorMapper.xml
     */
    int deleteByDishIds(@Param("ids") List<Long> ids); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称
}
