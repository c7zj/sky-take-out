package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.ShopService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端店铺接口。
 *
 * <p>所在层次：Controller。只提供营业状态查询，供小程序判断当前是否可以下单；
 * 具体状态读取逻辑复用 ShopServiceImpl。</p>
 *
 * <p>接口清单：
 * <ul>
 *   <li>GET /user/shop/status：查询当前营业状态，1 营业 / 0 打烊。</li>
 * </ul>
 * </p>
 *
 * <p>注意：
 * <ul>
 *   <li>该接口在 WebMvcConfiguration 的用户端拦截器白名单中，
 *       游客不登录也可以查询店铺是否营业；</li>
 *   <li>显式指定 Bean 名称 userShopController，避免和管理端同名的
 *       ShopController 冲突。</li>
 * </ul>
 * </p>
 */
@RestController("userShopController") // 显式指定 Bean 名，避免与管理端 ShopController 重名
@RequestMapping("/user/shop") // 请求路径映射：类级别定义统一前缀
@Api(tags = "店铺相关接口（用户端）") // Swagger 文档分组（标注在 Controller 上）
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class ShopController {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private ShopService shopService;

    /**
     * 查询店铺营业状态
     */
    @GetMapping("/status") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("查询店铺营业状态") // Swagger 文档中的接口说明
    public Result<Integer> getStatus() {
        log.info("用户端查询店铺营业状态");
        return Result.success(shopService.getStatus());
    }
}
