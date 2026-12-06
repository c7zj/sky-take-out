package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ShopService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端店铺接口。
 *
 * <p>所在层次：Controller。只负责接收参数、记录日志、调用 Service，
 * 状态校验和 Redis 读写在 ShopServiceImpl 中完成。</p>
 *
 * <p>接口清单：
 * <ul>
 *   <li>GET /admin/shop/status：查询当前营业状态；</li>
 *   <li>PUT /admin/shop/{status}：设置营业状态，status 只能是 0 / 1。</li>
 * </ul>
 * </p>
 *
 * <p>注意：
 * <ul>
 *   <li>前端请求 /api/shop/** 时，由 nginx 改写成 /admin/shop/**；</li>
 *   <li>/admin/** 已由 JwtTokenAdminInterceptor 统一校验 token，
 *       本 Controller 不需要单独处理登录态；</li>
 *   <li>显式指定 Bean 名称 adminShopController，避免和用户端同名的
 *       ShopController 冲突。</li>
 * </ul>
 * </p>
 */
@RestController("adminShopController") // 显式指定 Bean 名，避免与用户端 ShopController 重名
@RequestMapping("/admin/shop") // 请求路径映射：类级别定义统一前缀
@Api(tags = "店铺相关接口（管理端）") // Swagger 文档分组（标注在 Controller 上）
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class ShopController {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private ShopService shopService;

    /**
     * 设置店铺营业状态
     */
    @PutMapping("/{status}") // PUT 请求映射（@RequestMapping 的简写）
    @ApiOperation("设置店铺营业状态") // Swagger 文档中的接口说明
    public Result<Void> setStatus(@PathVariable Integer status) { // 从 URL 路径占位符中提取参数
        log.info("设置店铺营业状态：{}", status);
        shopService.setStatus(status);
        return Result.success();
    }

    /**
     * 查询店铺营业状态
     */
    @GetMapping("/status") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("查询店铺营业状态") // Swagger 文档中的接口说明
    public Result<Integer> getStatus() {
        log.info("查询店铺营业状态");
        return Result.success(shopService.getStatus());
    }
}
