package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 套餐-菜品关系数据访问接口（MyBatis Mapper）。
 *
 * <p>所在层次：Mapper。负责 setmeal_dish 关系表的读写：</p>
 * <ul>
 *   <li>insertBatch：批量插入套餐菜品；</li>
 *   <li>listBySetmealId：编辑回显时查询套餐菜品；</li>
 *   <li>deleteBySetmealId / deleteBySetmealIds：编辑或删除套餐时清理关系；</li>
 *   <li>countByDishIds：菜品删除前检查是否被套餐引用；</li>
 *   <li>countStoppedDishesBySetmealId：套餐启售前检查是否有停售菜品。</li>
 * </ul>
 *
 * <p>注意：关系表中的 name / price 是加入套餐时的快照，Service 写入前会从
 * dish 表重新查询，不直接使用前端传来的值。</p>
 */
@Mapper // MyBatis：为接口生成代理实现类
public interface SetmealDishMapper {

    /**
     * 批量插入套餐菜品关系
     */
    int insertBatch(@Param("setmealDishes") List<SetmealDish> setmealDishes); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 查询某个套餐的全部菜品
     */
    @Select("select id, setmeal_id, dish_id, name, price, copies " +
            "from setmeal_dish where setmeal_id = #{setmealId} order by id asc") // MyBatis：注解方式编写查询 SQL
    List<SetmealDish> listBySetmealId(Long setmealId);

    /**
     * 删除某个套餐的全部菜品关系
     */
    @Delete("delete from setmeal_dish where setmeal_id = #{setmealId}") // MyBatis：注解方式编写删除 SQL
    int deleteBySetmealId(Long setmealId);

    /**
     * 批量删除多个套餐的菜品关系，SQL 见 SetmealDishMapper.xml
     */
    int deleteBySetmealIds(@Param("ids") List<Long> ids); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 统计这些菜品中有多少被套餐引用，菜品删除前校验用
     */
    int countByDishIds(@Param("dishIds") List<Long> dishIds); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 统计套餐中停售菜品的数量，套餐启售前校验用
     */
    @Select("select count(*) from setmeal_dish sd " +
            "join dish d on sd.dish_id = d.id " +
            "where sd.setmeal_id = #{setmealId} and d.status = 0") // MyBatis：注解方式编写查询 SQL
    int countStoppedDishesBySetmealId(Long setmealId);

    /**
     * 统计套餐包含的菜品数量，防止空套餐启售
     */
    @Select("select count(*) from setmeal_dish where setmeal_id = #{setmealId}") // MyBatis：注解方式编写查询 SQL
    int countBySetmealId(Long setmealId);
}
