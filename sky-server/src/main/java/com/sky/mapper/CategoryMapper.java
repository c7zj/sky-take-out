package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 分类数据访问接口（MyBatis Mapper）。
 *
 * <p>所在层次：Mapper。简单 SQL 用注解编写，分页、动态更新和按类型查询放在
 * resources/mapper/CategoryMapper.xml 中，两者通过方法名一一对应。</p>
 *
 * <p>查询约定：
 * <ul>
 *   <li>pageQuery：分类分页，支持名称模糊查询和类型过滤；</li>
 *   <li>list：只查询启用中的分类，供菜品 / 套餐表单下拉框使用；</li>
 *   <li>getById：查询分类基本信息，编辑和删除前做存在性校验。</li>
 * </ul>
 * </p>
 *
 * <p>写入约定：
 * <ul>
 *   <li>insert / update 标注 @AutoFill，由切面填充公共字段；</li>
 *   <li>insert 通过 @Options(useGeneratedKeys = true) 回填自增主键；</li>
 *   <li>update 使用动态 SQL，只更新非空字段。</li>
 * </ul>
 * </p>
 */
@Mapper
public interface CategoryMapper {

    /**
     * 新增分类，主键回填到 category.id
     */
    @AutoFill(OperationType.INSERT)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into category (type, name, sort, status, create_time, update_time, create_user, update_user) " +
            "values (#{type}, #{name}, #{sort}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    int insert(Category category);

    /**
     * 分页查询分类，SQL 见 CategoryMapper.xml
     */
    Page<Category> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据 id 查询分类基本信息
     */
    @Select("select id, type, name, sort, status, create_time, update_time, create_user, update_user " +
            "from category where id = #{id}")
    Category getById(Long id);

    /**
     * 动态更新分类，SQL 见 CategoryMapper.xml
     */
    @AutoFill(OperationType.UPDATE)
    int update(Category category);

    /**
     * 根据 id 删除分类
     */
    @Delete("delete from category where id = #{id}")
    int deleteById(Long id);

    /**
     * 按类型查询启用中的分类，SQL 见 CategoryMapper.xml
     */
    List<Category> list(@Param("type") Integer type);

    /**
     * 统计同一类型下同名分类数量，用于新增时的重名校验
     */
    @Select("select count(*) from category where type = #{type} and name = #{name}")
    int countByNameAndType(@Param("name") String name, @Param("type") Integer type);

    /**
     * 统计同一类型下同名分类数量，排除当前 id，用于编辑时的重名校验
     */
    @Select("select count(*) from category where type = #{type} and name = #{name} and id != #{id}")
    int countByNameAndTypeExcludeId(@Param("name") String name,
                                    @Param("type") Integer type,
                                    @Param("id") Long id);
}
