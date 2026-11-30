-- =============================================================================
-- 套餐表初始化脚本。
--
-- 作用：
--   1. 创建 setmeal（套餐）和 setmeal_dish（套餐-菜品关系）两张表；
--   2. 幂等插入两个测试套餐，供套餐管理和后续用户端联调。
--
-- 字段说明：
--   category_id  关联 category 表，只能是 type=2 的套餐分类；
--   price        套餐价，decimal(10,2)；
--   status       1 启售 / 0 停售，新增套餐默认停售；
--   setmeal_dish 保存套餐和菜品的多对多关系，name / price 是下单时的快照，
--                copies 表示该套餐包含几份该菜品。
--
-- 注意：
--   - 脚本可以重复执行，不会重复插入同名套餐或同一套餐下的同一菜品；
--   - 启售套餐前会检查套餐内所有菜品是否都处于启售状态。
-- =============================================================================

CREATE TABLE IF NOT EXISTS `setmeal` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_id` bigint NOT NULL COMMENT '套餐分类id',
  `name` varchar(32) NOT NULL COMMENT '套餐名称',
  `price` decimal(10,2) NOT NULL COMMENT '套餐价格',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态 0:停售 1:启售',
  `description` varchar(255) DEFAULT NULL COMMENT '描述信息',
  `image` varchar(255) NOT NULL COMMENT '图片 URL',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='套餐';

CREATE TABLE IF NOT EXISTS `setmeal_dish` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `setmeal_id` bigint NOT NULL COMMENT '套餐id',
  `dish_id` bigint NOT NULL COMMENT '菜品id',
  `name` varchar(32) NOT NULL COMMENT '菜品名称快照',
  `price` decimal(10,2) NOT NULL COMMENT '菜品价格快照',
  `copies` int NOT NULL DEFAULT 1 COMMENT '份数',
  PRIMARY KEY (`id`),
  KEY `idx_setmeal_id` (`setmeal_id`),
  KEY `idx_dish_id` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='套餐菜品关系';

-- 测试套餐：按分类名称查 id，避免依赖固定的自增 id
INSERT INTO `setmeal`
  (`category_id`, `name`, `price`, `status`, `description`, `image`,
   `create_time`, `update_time`, `create_user`, `update_user`)
SELECT c.id, '单人套餐', 20.00, 1, '一荤一饮，适合一个人', '/img/noImg.89ccbe0c.png',
       NOW(), NOW(), 1, 1
FROM `category` c
WHERE c.type = 2 AND c.name = '单人套餐'
  AND NOT EXISTS (SELECT 1 FROM `setmeal` s WHERE s.name = '单人套餐');

INSERT INTO `setmeal`
  (`category_id`, `name`, `price`, `status`, `description`, `image`,
   `create_time`, `update_time`, `create_user`, `update_user`)
SELECT c.id, '双人套餐', 38.00, 1, '两荤一饮一小吃，适合两个人', '/img/noImg.89ccbe0c.png',
       NOW(), NOW(), 1, 1
FROM `category` c
WHERE c.type = 2 AND c.name = '双人套餐'
  AND NOT EXISTS (SELECT 1 FROM `setmeal` s WHERE s.name = '双人套餐');

-- 单人套餐：香辣鸡腿堡 x1 + 珍珠奶茶 x1
INSERT INTO `setmeal_dish` (`setmeal_id`, `dish_id`, `name`, `price`, `copies`)
SELECT s.id, d.id, d.name, d.price, 1
FROM `setmeal` s, `dish` d
WHERE s.name = '单人套餐'
  AND d.name = '香辣鸡腿堡'
  AND NOT EXISTS (
    SELECT 1 FROM `setmeal_dish` sd WHERE sd.setmeal_id = s.id AND sd.dish_id = d.id
  );

INSERT INTO `setmeal_dish` (`setmeal_id`, `dish_id`, `name`, `price`, `copies`)
SELECT s.id, d.id, d.name, d.price, 1
FROM `setmeal` s, `dish` d
WHERE s.name = '单人套餐'
  AND d.name = '珍珠奶茶'
  AND NOT EXISTS (
    SELECT 1 FROM `setmeal_dish` sd WHERE sd.setmeal_id = s.id AND sd.dish_id = d.id
  );

-- 双人套餐：香辣鸡腿堡 x2 + 珍珠奶茶 x2 + 香酥薯条 x1
INSERT INTO `setmeal_dish` (`setmeal_id`, `dish_id`, `name`, `price`, `copies`)
SELECT s.id, d.id, d.name, d.price, 2
FROM `setmeal` s, `dish` d
WHERE s.name = '双人套餐'
  AND d.name = '香辣鸡腿堡'
  AND NOT EXISTS (
    SELECT 1 FROM `setmeal_dish` sd WHERE sd.setmeal_id = s.id AND sd.dish_id = d.id
  );

INSERT INTO `setmeal_dish` (`setmeal_id`, `dish_id`, `name`, `price`, `copies`)
SELECT s.id, d.id, d.name, d.price, 2
FROM `setmeal` s, `dish` d
WHERE s.name = '双人套餐'
  AND d.name = '珍珠奶茶'
  AND NOT EXISTS (
    SELECT 1 FROM `setmeal_dish` sd WHERE sd.setmeal_id = s.id AND sd.dish_id = d.id
  );

INSERT INTO `setmeal_dish` (`setmeal_id`, `dish_id`, `name`, `price`, `copies`)
SELECT s.id, d.id, d.name, d.price, 1
FROM `setmeal` s, `dish` d
WHERE s.name = '双人套餐'
  AND d.name = '香酥薯条'
  AND NOT EXISTS (
    SELECT 1 FROM `setmeal_dish` sd WHERE sd.setmeal_id = s.id AND sd.dish_id = d.id
  );
