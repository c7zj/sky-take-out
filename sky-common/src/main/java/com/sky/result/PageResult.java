package com.sky.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页查询结果封装。
 *
 * <p>作用：统一分页接口的响应结构，前端固定读取 total 和 records 两个字段。
 * Service 使用 PageHelper 查询后，把总记录数和当前页列表组装成该对象。</p>
 *
 * <p>约定：
 * <ul>
 *   <li>页码从 1 开始，pageSize 由调用方控制上限；</li>
 *   <li>records 目前是原始 List，元素类型由具体业务决定（如 EmployeeVO）；</li>
 *   <li>records 中不要出现 password 等敏感字段。</li>
 * </ul>
 * </p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@AllArgsConstructor // Lombok：生成全参构造方法
@NoArgsConstructor // Lombok：生成无参构造方法
public class PageResult implements Serializable {

    /** 总记录数 */
    private long total;

    /** 当前页数据集合 */
    private List records;
}
