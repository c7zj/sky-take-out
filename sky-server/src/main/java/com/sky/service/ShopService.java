package com.sky.service;

/**
 * 店铺营业状态业务接口。
 *
 * <p>作用：管理端设置营业状态、管理端和用户端查询营业状态共用同一套业务规则。
 * Controller 面向接口调用，具体实现见 ShopServiceImpl。</p>
 *
 * <p>状态约定：
 * <ul>
 *   <li>1：营业中；</li>
 *   <li>0：打烊；</li>
 *   <li>Redis 中没有值时，查询按打烊（0）兜底，保证前端拿到的永远是明确状态。</li>
 * </ul>
 * </p>
 */
public interface ShopService {

    /**
     * 查询店铺营业状态
     *
     * @return 1 营业中 / 0 打烊
     */
    Integer getStatus();

    /**
     * 设置店铺营业状态
     *
     * @param status 1 营业中 / 0 打烊
     */
    void setStatus(Integer status);
}
