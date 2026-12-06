package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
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
 * 管理端套餐接口。
 *
 * <p>所在层次：Controller。只负责接收参数、记录日志、调用 Service、
 * 用 Result 包装返回值。前端请求 /api/setmeal/** 时，由 nginx 改写成
 * /admin/setmeal/**。</p>
 *
 * <p>接口清单：
 * <ul>
 *   <li>POST /admin/setmeal：新增套餐；</li>
 *   <li>GET /admin/setmeal/page：分页查询；</li>
 *   <li>DELETE /admin/setmeal?ids=1,2：批量删除；</li>
 *   <li>GET /admin/setmeal/{id}：编辑回显；</li>
 *   <li>PUT /admin/setmeal：修改套餐；</li>
 *   <li>POST /admin/setmeal/status/{status}?id=1,2：批量启售 / 停售；</li>
 *   <li>GET /admin/setmeal/list?categoryId=：查询启售中的套餐。</li>
 * </ul>
 * </p>
 *
 * <p>注意：ids / id 参数支持前端用逗号拼接的批量格式，例如 1,2,3。</p>
 */
@RestController // @Controller + @ResponseBody：方法返回值自动序列化为 JSON
@RequestMapping("/admin/setmeal") // 请求路径映射：类级别定义统一前缀
@Api(tags = "套餐相关接口") // Swagger 文档分组（标注在 Controller 上）
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class SetmealController {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private SetmealService setmealService;

    /**
     * 新增套餐
     */
    @PostMapping // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("新增套餐") // Swagger 文档中的接口说明
    public Result<Void> save(@RequestBody SetmealDTO setmealDTO) { // 请求体 JSON 转为方法参数对象
        log.info("新增套餐：{}", setmealDTO);
        setmealService.save(setmealDTO);
        return Result.success();
    }

    /**
     * 套餐分页查询
     */
    @GetMapping("/page") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("套餐分页查询") // Swagger 文档中的接口说明
    public Result<PageResult> page(SetmealPageQueryDTO setmealPageQueryDTO) {
        log.info("套餐分页查询：{}", setmealPageQueryDTO);
        return Result.success(setmealService.pageQuery(setmealPageQueryDTO));
    }

    /**
     * 批量删除套餐
     */
    @DeleteMapping // DELETE 请求映射（@RequestMapping 的简写）
    @ApiOperation("批量删除套餐") // Swagger 文档中的接口说明
    public Result<Void> delete(@RequestParam List<Long> ids) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("批量删除套餐：{}", ids);
        setmealService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 根据 id 查询套餐详情
     */
    @GetMapping("/{id}") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("根据id查询套餐") // Swagger 文档中的接口说明
    public Result<SetmealVO> getById(@PathVariable Long id) { // 从 URL 路径占位符中提取参数
        log.info("根据id查询套餐：{}", id);
        return Result.success(setmealService.getById(id));
    }

    /**
     * 修改套餐
     */
    @PutMapping // PUT 请求映射（@RequestMapping 的简写）
    @ApiOperation("修改套餐") // Swagger 文档中的接口说明
    public Result<Void> update(@RequestBody SetmealDTO setmealDTO) { // 请求体 JSON 转为方法参数对象
        log.info("修改套餐：{}", setmealDTO);
        setmealService.update(setmealDTO);
        return Result.success();
    }

    /**
     * 批量启售 / 停售
     */
    @PostMapping("/status/{status}") // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("套餐起售停售") // Swagger 文档中的接口说明
    public Result<Void> startOrStop(@PathVariable Integer status, // 从 URL 路径占位符中提取参数
                                    @RequestParam("id") List<Long> ids) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("套餐状态变更：ids={}, status={}", ids, status);
        setmealService.startOrStop(status, ids);
        return Result.success();
    }

    /**
     * 查询启售中的套餐，可按分类过滤
     */
    @GetMapping("/list") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("根据分类查询启售中的套餐") // Swagger 文档中的接口说明
    public Result<List<Setmeal>> list(@RequestParam(required = false) Long categoryId) { // 从请求参数（查询串 / 表单）中提取参数
        log.info("查询启售中的套餐：categoryId={}", categoryId);
        return Result.success(setmealService.list(categoryId));
    }
}
