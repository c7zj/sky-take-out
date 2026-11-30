package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

/**
 * 员工数据访问接口（MyBatis Mapper）。
 *
 * <p>所在层次：Mapper。简单 SQL 用注解编写，分页查询和动态更新放在
 * resources/mapper/EmployeeMapper.xml 中，两者通过方法名一一对应。</p>
 *
 * <p>字段安全：
 * <ul>
 *   <li>getByUsername：查询全部字段，登录需要比对 password；</li>
 *   <li>getById / pageQuery：不查询 password，结果可直接用于接口返回；</li>
 *   <li>getByIdWithPassword：修改密码时校验原始密码，仅供内部使用。</li>
 * </ul>
 * </p>
 *
 * <p>公共字段：insert / update 标注 @AutoFill，由切面在 SQL 执行前填充
 * create_time / update_time / create_user / update_user；insert 通过
 * @Options(useGeneratedKeys = true) 把自增主键回填到 employee.id。</p>
 *
 * <p>注意：动态更新只更新非空字段，因此调用 update 时只需要设置要改的字段，
 * 未设置的字段（如 password）不会被覆盖。</p>
 */
@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);

    /**
     * 新增员工，主键回填到 employee.id
     */
    @AutoFill(OperationType.INSERT)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into employee (name, username, password, phone, sex, id_number, status, " +
            "create_time, update_time, create_user, update_user) values " +
            "(#{name}, #{username}, #{password}, #{phone}, #{sex}, #{idNumber}, #{status}, " +
            "#{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    int insert(Employee employee);

    /**
     * 分页查询员工，SQL 见 EmployeeMapper.xml
     */
    Page<Employee> pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 根据 id 查询员工（不返回密码）
     */
    @Select("select id, name, username, phone, sex, id_number, status, create_time, update_time " +
            "from employee where id = #{id}")
    Employee getById(Long id);

    /**
     * 根据 id 查询员工，包含密码摘要，仅供修改密码等内部校验使用。
     * <p>对外接口不要直接返回该对象。</p>
     */
    @Select("select * from employee where id = #{id}")
    Employee getByIdWithPassword(Long id);

    /**
     * 动态更新员工信息，SQL 见 EmployeeMapper.xml
     */
    @AutoFill(OperationType.UPDATE)
    int update(Employee employee);
}
