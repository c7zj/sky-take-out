-- =============================================================================
-- 菜品表初始化脚本。
--
-- 作用：
--   1. 创建 dish（菜品）和 dish_flavor（菜品口味）两张表；
--   2. 幂等插入几条测试菜品和一个带口味的菜品，供菜品 / 套餐模块联调。
--
-- 字段说明：
--   category_id  关联 category 表，只能是 type=1 的菜品分类；
--   price        售价，decimal(10,2)，最多两位小数；
--   image        图片 URL，本机默认由 /admin/common/upload 上传到 uploads 目录；
--   status       1 启售 / 0 停售，新增菜品默认停售；
--   flavors      口味保存在 dish_flavor，value 是 JSON 数组字符串，
--                例如 ["不辣","微辣","中辣"]。
--
-- 注意：
--   - 脚本可以重复执行，不会重复插入同名菜品或同名口味；
--   - 菜品有口味时，编辑采用“先删旧口味、再插新口味”的方式。
-- =============================================================================

CREATE TABLE IF NOT EXISTS `dish` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) NOT NULL COMMENT '菜品名称',
  `category_id` bigint NOT NULL COMMENT '菜品分类id',
  `price` decimal(10,2) NOT NULL COMMENT '菜品价格',
  `image` varchar(255) NOT NULL COMMENT '图片 URL',
  `description` varchar(255) DEFAULT NULL COMMENT '描述信息',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态 0:停售 1:启售',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜品';

CREATE TABLE IF NOT EXISTS `dish_flavor` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dish_id` bigint NOT NULL COMMENT '菜品id',
  `name` varchar(32) NOT NULL COMMENT '口味名称',
  `value` varchar(255) NOT NULL COMMENT '口味值，JSON 数组字符串',
  PRIMARY KEY (`id`),
  KEY `idx_dish_id` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜品口味';

-- 测试菜品：按分类名称查 id，避免依赖固定的自增 id
INSERT INTO `dish`
  (`name`, `category_id`, `price`, `image`, `description`, `status`,
   `create_time`, `update_time`, `create_user`, `update_user`)
SELECT '香辣鸡腿堡', c.id, 15.00, '/img/noImg.89ccbe0c.png', '经典香辣鸡腿堡', 1,
       NOW(), NOW(), 1, 1
FROM `category` c
WHERE c.type = 1 AND c.name = '主食'
  AND NOT EXISTS (SELECT 1 FROM `dish` d WHERE d.name = '香辣鸡腿堡');

INSERT INTO `dish`
  (`name`, `category_id`, `price`, `image`, `description`, `status`,
   `create_time`, `update_time`, `create_user`, `update_user`)
SELECT '珍珠奶茶', c.id, 8.00, '/img/noImg.89ccbe0c.png', '现煮珍珠，可选温度和甜度', 1,
       NOW(), NOW(), 1, 1
FROM `category` c
WHERE c.type = 1 AND c.name = '饮品'
  AND NOT EXISTS (SELECT 1 FROM `dish` d WHERE d.name = '珍珠奶茶');

INSERT INTO `dish`
  (`name`, `category_id`, `price`, `image`, `description`, `status`,
   `create_time`, `update_time`, `create_user`, `update_user`)
SELECT '香酥薯条', c.id, 6.00, '/img/noImg.89ccbe0c.png', '外酥里嫩', 1,
       NOW(), NOW(), 1, 1
FROM `category` c
WHERE c.type = 1 AND c.name = '小吃'
  AND NOT EXISTS (SELECT 1 FROM `dish` d WHERE d.name = '香酥薯条');

-- 给珍珠奶茶加两个口味，便于验证详情回显和编辑回显
INSERT INTO `dish_flavor` (`dish_id`, `name`, `value`)
SELECT d.id, '温度', '["热饮","常温","去冰","少冰"]'
FROM `dish` d
WHERE d.name = '珍珠奶茶'
  AND NOT EXISTS (
    SELECT 1 FROM `dish_flavor` f WHERE f.dish_id = d.id AND f.name = '温度'
  );

INSERT INTO `dish_flavor` (`dish_id`, `name`, `value`)
SELECT d.id, '甜度', '["无糖","少糖","半糖","全糖"]'
FROM `dish` d
WHERE d.name = '珍珠奶茶'
  AND NOT EXISTS (
    SELECT 1 FROM `dish_flavor` f WHERE f.dish_id = d.id AND f.name = '甜度'
  );
