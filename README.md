# 苍穹外卖 sky-take-out

## 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 11（本机用 JDK 17 编译，target 11） |
| Spring Boot | 2.7.3 |
| MyBatis | mybatis-spring-boot-starter 2.2.0 |
| Druid | 1.2.1 |
| PageHelper | 1.3.0 |
| Knife4j | 3.0.2 |
| MySQL | 8.x |
| Redis | 6.x |

## 模块说明

```
sky-take-out
├── pom.xml            父工程，统一管理版本
├── sky-common         公共模块：Result、常量、异常、BaseContext、JWT 工具、Jackson 配置
├── sky-pojo           实体模块：entity / dto / vo
└── sky-server         业务模块：controller / service / mapper / config
    └── application.yml / application-dev.yml
```

- `sky-server` 启动类：`com.sky.SkyApplication`，端口 8080。
- `sky-pojo`、`sky-server` 中的业务类（Employee、Category 等）随课程章节逐步添加。

## 启动前准备

1. 创建 `sky_take_out` 库（`utf8mb4`）；课程脚本仅作参考，校园预约自取业务表后续自行设计。
2. 启动 MySQL（Redis 暂未安装，涉及缓存的功能再启动）。
3. 本机私有配置写在 `sky-server/src/main/resources/application-local.yml`（已在 `.gitignore` 中，不会提交）：
   - MySQL：`sky.datasource.password`
   - Redis：`sky.redis.password`（无密码则留空）
   该文件在 `dev` 之后加载，会覆盖 `application-dev.yml` 中的同名配置。
4. 在项目根目录执行：

```bash
mvn clean package -DskipTests
# 或直接运行 com.sky.SkyApplication
```

管理端登录联调前，先执行 `sql/employee.sql` 建员工表并插入测试账号（`admin / 123456`）。

接口文档（Knife4j）地址：启动后访问 `http://localhost:8080/doc.html`。

## 版本注意事项

- 当前默认 JDK 17 编译、运行 Spring Boot 2.7.3 没有问题；如需完全贴合课程，可安装 JDK 11 并在 IDEA 中切换。
- 课程使用 `springfox/knife4j`，Spring Boot 2.6+ 必须配置
  `spring.mvc.pathmatch.matching-strategy=ant_path_matcher`（已在 `application.yml` 中配置）。
