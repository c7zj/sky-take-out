package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端分类接口。
 *
 * <p>所在层次：Controller。只负责接收参数、记录日志、调用 Service、
 * 用 Result 包装返回值，不写业务判断。前端请求 /api/category/** 时，
 * 由 nginx 改写成 /admin/category/**。</p>
 *
 * <p>接口清单：
 * <ul>
 *   <li>POST /admin/category：新增分类；</li>
 *   <li>GET /admin/category/page：分页查询；</li>
 *   <li>DELETE /admin/category?id=：删除分类；</li>
 *   <li>PUT /admin/category：修改分类；</li>
 *   <li>POST /admin/category/status/{status}?id=：启用 / 禁用；</li>
 *   <li>GET /admin/category/list?type=：按类型查询启用中的分类。</li>
 * </ul>
 * </p>
 *
 * <p>注意：/admin/** 已由 JwtTokenAdminInterceptor 统一校验 token，
 * 分类接口不需要单独处理登录态。</p>
 */
@RestController // @Controller + @ResponseBody：方法返回值自动序列化为 JSON
@RequestMapping("/admin/category") // 请求路径映射：类级别定义统一前缀
@Api(tags = "分类相关接口") // Swagger 文档分组（标注在 Controller 上）
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class CategoryController {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private CategoryService categoryService;

    /**
     * 新增分类
     */
    @PostMapping // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("新增分类") // Swagger 文档中的接口说明
    public Result<Void> save(@RequestBody CategoryDTO categoryDTO) { // 请求体 JSON 转为方法参数对象
        log.info("新增分类：{}", categoryDTO);
        categoryService.save(categoryDTO);
        return Result.success();
    }

    /**
     * 分类分页查询
     */
    @GetMapping("/page") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("分类分页查询") // Swagger 文档中的接口说明
    public Result<PageResult> page(CategoryPageQueryDTO categoryPageQueryDTO) {
        log.info("分类分页查询：{}", categoryPageQueryDTO);
        return Result.success(categoryService.pageQuery(categoryPageQueryDTO));
    }

    /**
     * 删除分类
     */
    @DeleteMapping // DELETE 请求映射（@RequestMapping 的简写）
    @ApiOperation("删除分类") // Swagger 文档中的接口说明
    public Result<Void> delete(@RequestParam Long id) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("删除分类：{}", id);
        categoryService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改分类
     */
    @PutMapping // PUT 请求映射（@RequestMapping 的简写）
    @ApiOperation("修改分类") // Swagger 文档中的接口说明
    public Result<Void> update(@RequestBody CategoryDTO categoryDTO) { // 请求体 JSON 转为方法参数对象
        log.info("修改分类：{}", categoryDTO);
        categoryService.update(categoryDTO);
        return Result.success();
    }

    /**
     * 启用 / 禁用分类
     */
    @PostMapping("/status/{status}") // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("启用禁用分类") // Swagger 文档中的接口说明
    public Result<Void> startOrStop(@PathVariable Integer status, @RequestParam Long id) { // @PathVariable 取 URL 路径变量，@RequestParam 取请求参数
        log.info("分类状态变更：id={}, status={}", id, status);
        categoryService.startOrStop(status, id);
        return Result.success();
    }

    /**
     * 根据类型查询启用中的分类，供菜品 / 套餐下拉框使用
     */
    @GetMapping("/list") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("根据类型查询分类") // Swagger 文档中的接口说明
    public Result<List<Category>> list(@RequestParam(required = false) Integer type) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("根据类型查询分类：type={}", type);
        return Result.success(categoryService.list(type));
    }
}
