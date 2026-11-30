-- =============================================================================
-- 分类表初始化脚本。
--
-- 作用：
--   1. 创建菜品 / 套餐共用的 category 表；
--   2. 幂等插入几条测试分类，供菜品、套餐模块的下拉框使用。
--
-- 字段说明：
--   type    1 菜品分类，2 套餐分类；
--   name    分类名称，同一类型下唯一；
--   sort    排序值，越小越靠前；
--   status  1 启用 / 0 禁用；
--   *_time / *_user 由后端 AutoFill 切面自动填充。
--
-- 注意：
--   - 脚本可以重复执行，不会重复插入同名分类；
--   - 分类下有菜品或套餐时不能删除，该规则在分类删除接口中校验。
-- =============================================================================

CREATE TABLE IF NOT EXISTS `category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type` int NOT NULL COMMENT '类型 1:菜品分类 2:套餐分类',
  `name` varchar(32) NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_type_name` (`type`, `name`),
  KEY `idx_type_status_sort` (`type`, `status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分类信息';

-- 菜品分类
INSERT INTO `category`
  (`type`, `name`, `sort`, `status`, `create_time`, `update_time`, `create_user`, `update_user`)
SELECT 1, '主食', 10, 1, NOW(), NOW(), 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `type` = 1 AND `name` = '主食');

INSERT INTO `category`
  (`type`, `name`, `sort`, `status`, `create_time`, `update_time`, `create_user`, `update_user`)
SELECT 1, '饮品', 20, 1, NOW(), NOW(), 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `type` = 1 AND `name` = '饮品');

INSERT INTO `category`
  (`type`, `name`, `sort`, `status`, `create_time`, `update_time`, `create_user`, `update_user`)
SELECT 1, '小吃', 30, 1, NOW(), NOW(), 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `type` = 1 AND `name` = '小吃');

-- 套餐分类
INSERT INTO `category`
  (`type`, `name`, `sort`, `status`, `create_time`, `update_time`, `create_user`, `update_user`)
SELECT 2, '单人套餐', 10, 1, NOW(), NOW(), 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `type` = 2 AND `name` = '单人套餐');

INSERT INTO `category`
  (`type`, `name`, `sort`, `status`, `create_time`, `update_time`, `create_user`, `update_user`)
SELECT 2, '双人套餐', 20, 1, NOW(), NOW(), 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `category` WHERE `type` = 2 AND `name` = '双人套餐');
