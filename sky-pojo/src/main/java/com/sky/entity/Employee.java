package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 员工实体，对应数据库 employee 表。
 *
 * <p>作用：Mapper 查询和写入的载体，也是 AutoFillAspect 自动填充公共字段的目标对象。
 * 字段与表列通过 MyBatis 的下划线转驼峰映射自动对应。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>password：保存 MD5 摘要，不是明文；</li>
 *   <li>status：1 启用 / 0 禁用，对应 StatusConstant；</li>
 *   <li>createTime / updateTime / createUser / updateUser：由 @AutoFill 切面统一填充。</li>
 * </ul>
 * </p>
 *
 * <p>注意：该实体包含密码，不能直接作为接口返回值；
 * 分页和详情统一转换成 EmployeeVO 后再返回。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@Builder // Lombok：生成链式 Builder 构建器
@NoArgsConstructor // Lombok：生成无参构造方法
@AllArgsConstructor // Lombok：生成全参构造方法
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String username;

    private String password;

    private String phone;

    private String sex;

    private String idNumber;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;
}
