# 员工管理系统（Spring Cloud 微服务版）

学号：2024140040142　姓名：苏博文　包名：com.emp

## 一、技术栈与版本（已实测运行）

| 组件 | 版本 | 本机路径 |
|---|---|---|
| JDK | 1.8.0_172 | `C:\Program Files\Java\jdk1.8.0_172` |
| Maven | 3.6.3 | `D:\tools\maven` |
| MySQL | 8.0.36 | `D:\tools\mysql`，账号 root / 123456 |
| Redis | 3.2.100 | `D:\tools\redis` |
| Spring Boot | 2.0.1.RELEASE | 父工程统一管理 |
| Spring Cloud | Finchley.SR4 | Eureka / Zuul / Hystrix / OpenFeign 均在此版本内 |
| 驱动 | mysql-connector-java 8.0.33 | |

必须使用 JDK 8：Zuul 与 Hystrix 已在 Spring Cloud 2020 之后的版本中被移除，本工程锁定 Finchley.SR4。
Maven 运行前要保证 `JAVA_HOME` 指向 JDK 8，否则编译或启动会报 IllegalAccessError。

## 二、模块与端口

| 模块 | 端口 | 作用 |
|---|---|---|
| emp-common | - | 员工实体 Employee，供提供者与消费者共用 |
| emp-eureka | 8761 | 注册中心 |
| emp-provider | 8001 | 员工服务提供者（JPA + MySQL + Redis） |
| emp-consumer | 8002 | 服务消费者（Feign 调用 + Hystrix 熔断） |
| emp-zuul | 9000 | 网关，统一访问入口 |

## 三、启动与停止

一键启动（自动拉起 MySQL、Redis 与四个微服务）：双击 `start-all.bat`
一键停止微服务：双击 `stop-all.bat`
编译打包：

```bat
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_172
set PATH=D:\tools\maven\bin;%PATH%
mvn clean package -DskipTests
```

启动后访问 `http://localhost:8761`，应看到 EMP-PROVIDER、EMP-CONSUMER、EMP-ZUUL 三行 UP。

## 四、数据库初始化

```bat
D:\tools\mysql\bin\mysql.exe -u root -p123456 --default-character-set=utf8mb4 < db\emp.sql
```

执行后 `emp` 库的 `employee` 表有 8 条记录。

## 五、接口清单

| 方法 | 提供者（8001） | 消费者（8002，Feign） | 网关（9000） |
|---|---|---|---|
| GET | `/emp/all` | `/consumer/emp/all` | `/provider/emp/all` |
| GET | `/emp/{empno}` | `/consumer/emp/{empno}` | `/provider/emp/{empno}` |
| POST | `/emp` | `/consumer/emp` | `/provider/emp` |
| PUT | `/emp` | `/consumer/emp` | `/provider/emp` |
| DELETE | `/emp/{empno}` | `/consumer/emp/{empno}` | `/provider/emp/{empno}` |

Postman 集合：`postman\emp-mgmt.postman_collection.json`（4 组 16 条，含熔断组）。

## 六、缓存策略

- 查询单个：key = `emp:{empno}`，TTL 60 秒；命中直接返回，未命中查 MySQL 后回写
- 查询全部：key = `emp:all`，TTL 60 秒
- 增 / 删 / 改：先 `DEL` 掉 `emp:{empno}` 与 `emp:all`，再操作数据库
- 验证：`D:\tools\redis\redis-cli.exe KEYS "emp:*"`、`TTL "emp:1001"`

## 七、已验证结果（2026-12-13 实测）

| 验证项 | 结果 |
|---|---|
| `mvn clean package` | BUILD SUCCESS，四个可执行 jar |
| Eureka 注册 | 三实例 UP |
| 直连 8001 增删改查 | 通过，查全部返回 8 条 |
| Feign 8002 调用 | 通过，与直连结果一致 |
| Zuul 9000 转发 | `/provider/**`、`/consumer/**` 均 200 |
| Redis 缓存 | 首次查询写入 `emp:1001`，TTL 60，二次查询命中缓存 |
| Hystrix 熔断 | 停 provider 后返回「服务不可用 / 已熔断降级」 |

## 八、开发中已修复的问题

1. `javax.persistence-api` 未指定版本 → Maven 读 pom 失败，显式写 `2.2`
2. 实体在 `com.emp.common` 包下 → 报 `Not a managed type`，加 `@EntityScan`
3. 启用 Lettuce 连接池 → 缺 `commons-pool2`，移除 `spring.redis.lettuce.pool` 配置
4. 网关 `/consumer/**` 返回 404 → 该路由加 `strip-prefix: false` 保留前缀
5. 熔断不生效 → 开 `feign.hystrix.enabled` 并把 Hystrix 超时调到 8000ms
6. 改完数据查到旧值 → 写操作改为先删缓存再写库

## 九、目录结构

```
emp-parent
├── pom.xml                 父工程，统一版本管理
├── start-all.bat           一键启动（MySQL + Redis + 四服务）
├── stop-all.bat            一键停止微服务
├── db/emp.sql              建库建表 + 8 条测试数据
├── postman/                Postman 集合
├── emp-common              公共实体
├── emp-eureka              注册中心
├── emp-provider            服务提供者
├── emp-consumer            服务消费者
└── emp-zuul                网关
```
