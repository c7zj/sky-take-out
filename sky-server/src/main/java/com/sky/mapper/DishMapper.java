package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品数据访问接口（MyBatis Mapper）。
 *
 * <p>所在层次：Mapper。简单 SQL 用注解编写，分页、动态更新、批量删除和
 * 按分类查询放在 resources/mapper/DishMapper.xml 中。</p>
 *
 * <p>查询约定：
 * <ul>
 *   <li>pageQuery：分页查询，left join category 得到 categoryName；</li>
 *   <li>getById：查询菜品基本信息，不包含口味；</li>
 *   <li>list：查询启售中的菜品，供套餐添加菜品时选择；</li>
 *   <li>countByCategoryId：分类删除前检查是否关联菜品。</li>
 * </ul>
 * </p>
 *
 * <p>写入约定：
 * <ul>
 *   <li>insert / update 标注 @AutoFill，由切面填充公共字段；</li>
 *   <li>insert 回填自增主键；</li>
 *   <li>批量删除和批量启停由 Service 组合调用。</li>
 * </ul>
 * </p>
 */
@Mapper // MyBatis：为接口生成代理实现类
public interface DishMapper {

    /**
     * 新增菜品，主键回填到 dish.id
     */
    @AutoFill(OperationType.INSERT) // 自定义注解：insert 前自动填充创建/更新时间与操作人
    @Options(useGeneratedKeys = true, keyProperty = "id") // MyBatis：设置自增主键回填等选项
    @Insert("insert into dish (name, category_id, price, image, description, status, " +
            "create_time, update_time, create_user, update_user) values " +
            "(#{name}, #{categoryId}, #{price}, #{image}, #{description}, #{status}, " +
            "#{createTime}, #{updateTime}, #{createUser}, #{updateUser})") // MyBatis：注解方式编写插入 SQL
    int insert(Dish dish);

    /**
     * 菜品分页查询，SQL 见 DishMapper.xml
     */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 根据 id 查询菜品基本信息
     */
    @Select("select id, name, category_id, price, image, description, status, " +
            "create_time, update_time, create_user, update_user from dish where id = #{id}") // MyBatis：注解方式编写查询 SQL
    Dish getById(Long id);

    /**
     * 动态更新菜品，SQL 见 DishMapper.xml
     */
    @AutoFill(OperationType.UPDATE) // 自定义注解：update 前自动填充更新时间与操作人
    int update(Dish dish);

    /**
     * 根据 id 批量删除菜品，SQL 见 DishMapper.xml
     */
    int deleteByIds(@Param("ids") List<Long> ids); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 统计指定菜品中启售中的数量，删除前校验用
     */
    int countOnSaleByIds(@Param("ids") List<Long> ids); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 统计某分类下的菜品数量，分类删除前校验用
     */
    @Select("select count(*) from dish where category_id = #{categoryId}") // MyBatis：注解方式编写查询 SQL
    int countByCategoryId(Long categoryId);

    /**
     * 查询启售中的菜品，可按分类过滤，SQL 见 DishMapper.xml
     */
    List<Dish> list(@Param("categoryId") Long categoryId); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称
}
