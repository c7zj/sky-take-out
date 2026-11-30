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
@RestController
@RequestMapping("/admin/setmeal")
@Api(tags = "套餐相关接口")
@Slf4j
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    /**
     * 新增套餐
     */
    @PostMapping
    @ApiOperation("新增套餐")
    public Result<Void> save(@RequestBody SetmealDTO setmealDTO) {
        log.info("新增套餐：{}", setmealDTO);
        setmealService.save(setmealDTO);
        return Result.success();
    }

    /**
     * 套餐分页查询
     */
    @GetMapping("/page")
    @ApiOperation("套餐分页查询")
    public Result<PageResult> page(SetmealPageQueryDTO setmealPageQueryDTO) {
        log.info("套餐分页查询：{}", setmealPageQueryDTO);
        return Result.success(setmealService.pageQuery(setmealPageQueryDTO));
    }

    /**
     * 批量删除套餐
     */
    @DeleteMapping
    @ApiOperation("批量删除套餐")
    public Result<Void> delete(@RequestParam List<Long> ids) {
        log.info("批量删除套餐：{}", ids);
        setmealService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 根据 id 查询套餐详情
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询套餐")
    public Result<SetmealVO> getById(@PathVariable Long id) {
        log.info("根据id查询套餐：{}", id);
        return Result.success(setmealService.getById(id));
    }

    /**
     * 修改套餐
     */
    @PutMapping
    @ApiOperation("修改套餐")
    public Result<Void> update(@RequestBody SetmealDTO setmealDTO) {
        log.info("修改套餐：{}", setmealDTO);
        setmealService.update(setmealDTO);
        return Result.success();
    }

    /**
     * 批量启售 / 停售
     */
    @PostMapping("/status/{status}")
    @ApiOperation("套餐起售停售")
    public Result<Void> startOrStop(@PathVariable Integer status,
                                    @RequestParam("id") List<Long> ids) {
        log.info("套餐状态变更：ids={}, status={}", ids, status);
        setmealService.startOrStop(status, ids);
        return Result.success();
    }

    /**
     * 查询启售中的套餐，可按分类过滤
     */
    @GetMapping("/list")
    @ApiOperation("根据分类查询启售中的套餐")
    public Result<List<Setmeal>> list(@RequestParam(required = false) Long categoryId) {
        log.info("查询启售中的套餐：categoryId={}", categoryId);
        return Result.success(setmealService.list(categoryId));
    }
}
