package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 套餐数据访问接口（MyBatis Mapper）。
 *
 * <p>所在层次：Mapper。简单 SQL 用注解，分页、动态更新、批量删除和
 * 按分类查询放在 resources/mapper/SetmealMapper.xml 中。</p>
 *
 * <p>查询约定：
 * <ul>
 *   <li>pageQuery：分页查询，left join category 得到 categoryName；</li>
 *   <li>getById：查询套餐基本信息，不包含套餐菜品；</li>
 *   <li>list：查询启售中的套餐，供用户端 / 后续模块使用；</li>
 *   <li>countByCategoryId：分类删除前检查是否关联套餐。</li>
 * </ul>
 * </p>
 *
 * <p>写入约定：
 * <ul>
 *   <li>insert / update 标注 @AutoFill，由切面填充公共字段；</li>
 *   <li>insert 回填自增主键；</li>
 *   <li>setmeal_dish 关系由 SetmealDishMapper 维护。</li>
 * </ul>
 * </p>
 */
@Mapper // MyBatis：为接口生成代理实现类
public interface SetmealMapper {

    /**
     * 新增套餐，主键回填到 setmeal.id
     */
    @AutoFill(OperationType.INSERT) // 自定义注解：insert 前自动填充创建/更新时间与操作人
    @Options(useGeneratedKeys = true, keyProperty = "id") // MyBatis：设置自增主键回填等选项
    @Insert("insert into setmeal (category_id, name, price, status, description, image, " +
            "create_time, update_time, create_user, update_user) values " +
            "(#{categoryId}, #{name}, #{price}, #{status}, #{description}, #{image}, " +
            "#{createTime}, #{updateTime}, #{createUser}, #{updateUser})") // MyBatis：注解方式编写插入 SQL
    int insert(Setmeal setmeal);

    /**
     * 套餐分页查询，SQL 见 SetmealMapper.xml
     */
    Page<SetmealVO> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    /**
     * 根据 id 查询套餐基本信息
     */
    @Select("select id, category_id, name, price, status, description, image, " +
            "create_time, update_time, create_user, update_user from setmeal where id = #{id}") // MyBatis：注解方式编写查询 SQL
    Setmeal getById(Long id);

    /**
     * 动态更新套餐，SQL 见 SetmealMapper.xml
     */
    @AutoFill(OperationType.UPDATE) // 自定义注解：update 前自动填充更新时间与操作人
    int update(Setmeal setmeal);

    /**
     * 根据 id 批量删除套餐，SQL 见 SetmealMapper.xml
     */
    int deleteByIds(@Param("ids") List<Long> ids); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 统计指定套餐中启售中的数量，删除前校验用
     */
    int countOnSaleByIds(@Param("ids") List<Long> ids); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称

    /**
     * 统计某分类下的套餐数量，分类删除前校验用
     */
    @Select("select count(*) from setmeal where category_id = #{categoryId}") // MyBatis：注解方式编写查询 SQL
    int countByCategoryId(Long categoryId);

    /**
     * 查询启售中的套餐，可按分类过滤，SQL 见 SetmealMapper.xml
     */
    List<Setmeal> list(@Param("categoryId") Long categoryId); // MyBatis：给 SQL 中的 #{参数名} 绑定参数名称
}
