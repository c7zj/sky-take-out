package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.constant.ShopConstant;
import com.sky.constant.StatusConstant;
import com.sky.exception.BaseException;
import com.sky.service.ShopService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 店铺营业状态业务实现。
 *
 * <p>所在层次：Service。负责状态合法性校验和 Redis 读写，不涉及数据库。</p>
 *
 * <p>核心流程：
 * <ol>
 *   <li>查询：读取 Redis key shop_status；没有值或值损坏时按打烊（0）兜底；</li>
 *   <li>设置：校验只能是 0 / 1，然后以字符串形式写回 Redis。</li>
 * </ol>
 * </p>
 *
 * <p>关键设计：
 * <ul>
 *   <li>使用 StringRedisTemplate 而不是 RedisTemplate：key / value 都是明文，
 *       redis-cli 里能看到 shop_status -> 1，排查方便；</li>
 *   <li>状态值复用 StatusConstant，不写魔法数字；</li>
 *   <li>读接口做兜底，写接口做校验，保证 Redis 中的值始终是合法的 "0" / "1"；</li>
 *   <li>多实例部署时，8080 和 8081 读的是同一个 Redis key，状态天然一致。</li>
 * </ul>
 * </p>
 *
 * <p>注意：Redis 未启动时，本类方法会抛连接异常，应用启动阶段不受影响，
 * 只有真正调用店铺状态接口时才会失败。</p>
 */
@Service // 声明为 Spring 业务层 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class ShopServiceImpl implements ShopService {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private StringRedisTemplate stringRedisTemplate;

    @Override // 重写父类 / 接口中的方法
    public Integer getStatus() {
        String value = stringRedisTemplate.opsForValue().get(ShopConstant.SHOP_STATUS_KEY);
        if (!StringUtils.hasText(value)) {
            log.info("店铺营业状态未设置，默认按打烊处理");
            return StatusConstant.DISABLE;
        }
        try {
            Integer status = Integer.valueOf(value);
            if (StatusConstant.ENABLE.equals(status) || StatusConstant.DISABLE.equals(status)) {
                return status;
            }
            log.warn("店铺营业状态值非法：{}，默认按打烊处理", value);
        } catch (NumberFormatException e) {
            log.warn("店铺营业状态值无法解析：{}，默认按打烊处理", value);
        }
        return StatusConstant.DISABLE;
    }

    @Override // 重写父类 / 接口中的方法
    public void setStatus(Integer status) {
        if (!StatusConstant.ENABLE.equals(status) && !StatusConstant.DISABLE.equals(status)) {
            throw new BaseException(MessageConstant.INVALID_STATUS);
        }

        stringRedisTemplate.opsForValue()
                .set(ShopConstant.SHOP_STATUS_KEY, String.valueOf(status));
        log.info("设置店铺营业状态：{}", StatusConstant.ENABLE.equals(status) ? "营业中" : "打烊");
    }
}
