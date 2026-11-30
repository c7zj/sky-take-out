-- =============================================================================
-- 员工表初始化脚本。
--
-- 作用：
--   1. 创建管理端登录 / 员工管理所需的最小 employee 表；
--   2. 用 INSERT ... WHERE NOT EXISTS 幂等初始化测试账号 admin / 123456；
--   3. 校园版业务字段后续按需扩展。
--
-- 字段说明：
--   password   保存 MD5 摘要（admin 的 123456 摘要为 e10adc...）；
--   status     1 启用 / 0 禁用；
--   *_time / *_user 由后端 AutoFill 切面自动填充；
--   idx_username 唯一索引是用户名不重复的最终保障。
--
-- 注意：脚本可以重复执行，不会重复插入 admin。
-- =============================================================================

CREATE TABLE IF NOT EXISTS `employee` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) NOT NULL COMMENT '姓名',
  `username` varchar(32) NOT NULL COMMENT '用户名',
  `password` varchar(64) NOT NULL COMMENT '密码（MD5）',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `sex` varchar(2) NOT NULL COMMENT '性别',
  `id_number` varchar(18) NOT NULL COMMENT '身份证号',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `create_user` bigint DEFAULT NULL COMMENT '创建人',
  `update_user` bigint DEFAULT NULL COMMENT '修改人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='员工信息';

INSERT INTO `employee`
  (`name`, `username`, `password`, `phone`, `sex`, `id_number`, `status`,
   `create_time`, `update_time`, `create_user`, `update_user`)
SELECT '管理员', 'admin', 'e10adc3949ba59abbe56e057f20f883e', '13800000000', '1',
       '110101199001010011', 1, NOW(), NOW(), 1, 1
WHERE NOT EXISTS (
  SELECT 1 FROM `employee` WHERE `username` = 'admin'
);
