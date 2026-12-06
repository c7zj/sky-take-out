package com.sky.constant;

/**
 * 店铺营业状态相关常量。
 *
 * <p>作用：集中管理 Redis 中与店铺状态相关的 key，避免字符串常量散落在
 * Controller / Service 中；以后要改 key 名只需要改这一处。</p>
 *
 * <p>存储设计：
 * <ul>
 *   <li>key：shop_status；</li>
 *   <li>value："1" 表示营业中，"0" 表示打烊；</li>
 *   <li>使用 StringRedisTemplate 存取，redis-cli 里可以直接看到明文，
 *       比 RedisTemplate 默认的 JDK 序列化更适合排查问题。</li>
 * </ul>
 * </p>
 *
 * <p>注意：营业状态不建数据库表。它是多实例共享的短期状态，Redis 重启后
 * 丢失时可以按“打烊”兜底；如果以后业务要求重启后必须保留，再考虑落库。</p>
 */
public class ShopConstant {

    /** Redis 中保存店铺营业状态的 key */
    public static final String SHOP_STATUS_KEY = "shop_status";
}
