package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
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
 * 管理端菜品接口。
 *
 * <p>所在层次：Controller。只负责接收参数、记录日志、调用 Service、
 * 用 Result 包装返回值。前端请求 /api/dish/** 时，由 nginx 改写成
 * /admin/dish/**。</p>
 *
 * <p>接口清单：
 * <ul>
 *   <li>POST /admin/dish：新增菜品；</li>
 *   <li>GET /admin/dish/page：分页查询；</li>
 *   <li>DELETE /admin/dish?ids=1,2：批量删除；</li>
 *   <li>GET /admin/dish/{id}：编辑回显；</li>
 *   <li>PUT /admin/dish：修改菜品；</li>
 *   <li>POST /admin/dish/status/{status}?id=1,2：批量启售 / 停售；</li>
 *   <li>GET /admin/dish/list?categoryId=：查询启售中的菜品，供套餐选菜。</li>
 * </ul>
 * </p>
 *
 * <p>注意：ids / id 参数支持前端用逗号拼接的批量格式，例如 1,2,3。</p>
 */
@RestController // @Controller + @ResponseBody：方法返回值自动序列化为 JSON
@RequestMapping("/admin/dish") // 请求路径映射：类级别定义统一前缀
@Api(tags = "菜品相关接口") // Swagger 文档分组（标注在 Controller 上）
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class DishController {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private DishService dishService;

    /**
     * 新增菜品
     */
    @PostMapping // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("新增菜品") // Swagger 文档中的接口说明
    public Result<Void> save(@RequestBody DishDTO dishDTO) { // 请求体 JSON 转为方法参数对象
        log.info("新增菜品：{}", dishDTO);
        dishService.save(dishDTO);
        return Result.success();
    }

    /**
     * 菜品分页查询
     */
    @GetMapping("/page") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("菜品分页查询") // Swagger 文档中的接口说明
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
        log.info("菜品分页查询：{}", dishPageQueryDTO);
        return Result.success(dishService.pageQuery(dishPageQueryDTO));
    }

    /**
     * 批量删除菜品
     */
    @DeleteMapping // DELETE 请求映射（@RequestMapping 的简写）
    @ApiOperation("批量删除菜品") // Swagger 文档中的接口说明
    public Result<Void> delete(@RequestParam List<Long> ids) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("批量删除菜品：{}", ids);
        dishService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 根据 id 查询菜品详情
     */
    @GetMapping("/{id}") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("根据id查询菜品") // Swagger 文档中的接口说明
    public Result<DishVO> getById(@PathVariable Long id) { // 从 URL 路径占位符中提取参数
        log.info("根据id查询菜品：{}", id);
        return Result.success(dishService.getById(id));
    }

    /**
     * 修改菜品
     */
    @PutMapping // PUT 请求映射（@RequestMapping 的简写）
    @ApiOperation("修改菜品") // Swagger 文档中的接口说明
    public Result<Void> update(@RequestBody DishDTO dishDTO) { // 请求体 JSON 转为方法参数对象
        log.info("修改菜品：{}", dishDTO);
        dishService.update(dishDTO);
        return Result.success();
    }

    /**
     * 批量启售 / 停售
     */
    @PostMapping("/status/{status}") // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("菜品起售停售") // Swagger 文档中的接口说明
    public Result<Void> startOrStop(@PathVariable Integer status, // 从 URL 路径占位符中提取参数
                                    @RequestParam("id") List<Long> ids) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("菜品状态变更：ids={}, status={}", ids, status);
        dishService.startOrStop(status, ids);
        return Result.success();
    }

    /**
     * 查询启售中的菜品，供套餐添加菜品时选择
     */
    @GetMapping("/list") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("根据分类查询启售中的菜品") // Swagger 文档中的接口说明
    public Result<List<Dish>> list(@RequestParam(required = false) Long categoryId) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("查询启售中的菜品：categoryId={}", categoryId);
        return Result.success(dishService.list(categoryId));
    }
}
