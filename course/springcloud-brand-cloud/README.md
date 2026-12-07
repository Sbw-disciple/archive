# SpringCloud 品牌管理系统

《SpringCloud 开发技术》课程设计二（2026-2027 第 1 学期，分布式技术 CY1 班，学号 2024140040142，指导教师 郑少彬）。
同一业务从单体拆成微服务：Eureka 注册发现 + OpenFeign 远程调用 + Hystrix 熔断降级 + Redis 缓存。

## 技术栈

| 分类 | 选型 | 版本 |
| --- | --- | --- |
| 运行环境 | JDK | 1.8 |
| 构建 | Maven | 3.6+ |
| 基础框架 | Spring Boot | 2.3.12.RELEASE |
| 微服务 | Spring Cloud | Hoxton.SR12 |
| 注册中心 | Eureka | 随 Cloud |
| 远程调用 | OpenFeign | 随 Cloud |
| 熔断降级 | Hystrix | 随 Cloud |
| 持久层 | Spring Data JPA + Hibernate | 随 Boot |
| 数据库 | MySQL | 8.x（utf8mb4） |
| 缓存 | Redis | 5.x / 6.x |
| 简化 | Lombok | 随 Boot |

## 模块结构

```
brand-cloud/                          父工程，dependencyManagement 统一 Cloud 版本
├── eureka-server/    注册中心      8761
├── brand-api/        公共模块      实体 / Result / Feign 接口 / 降级实现
├── brand-service/    服务提供者    8081，JPA + MySQL + Redis
└── brand-consumer/   服务消费者    8082，Feign + Hystrix
```

调用链路：

```
Postman → brand-consumer(8082) → Feign → brand-service(8081) → Redis → MySQL
                 ↑                              ↑
                 └──────── Eureka(8761) ────────┘
```

## 接口清单

消费者对外接口（Postman 测这一组）：

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | `http://127.0.0.1:8082/api/brand/list` | 查询全部（按 ordered 升序） |
| GET | `http://127.0.0.1:8082/api/brand/list?brandname=华` | 按名称模糊查询 |
| GET | `http://127.0.0.1:8082/api/brand/{id}` | 查询详情 |
| POST | `http://127.0.0.1:8082/api/brand` | 新增（不传 id 生成 32 位 UUID） |
| PUT | `http://127.0.0.1:8082/api/brand` | 修改 |
| DELETE | `http://127.0.0.1:8082/api/brand/{id}` | 删除 |
| GET | `http://127.0.0.1:8082/api/brand/slow/{id}` | 慢接口，验证熔断 |

返回体 `{code, msg, data}`：200 成功 / 500 失败 / 503 降级。

## 启动步骤

1. 建库：`mysql -uroot -p < sql/brand.sql`
2. 改 `brand-cloud/brand-service/src/main/resources/application.yml` 的数据源密码（默认 123456）。
3. 启动 Redis（6379）。
4. IDEA Open `brand-cloud` 目录，等依赖下载完，**按顺序**启动三个启动类：
   `EurekaServerApplication`(8761) → `BrandServiceApplication`(8081) → `BrandConsumerApplication`(8082)。
5. 浏览器打开 <http://127.0.0.1:8761>，实例列表出现 `BRAND-SERVICE`、`BRAND-CONSUMER` 两个 UP 即成功。

命令行构建与启动：

```bash
cd brand-cloud
mvn clean package -DskipTests
java -jar eureka-server/target/eureka-server-1.0.0.jar
java -jar brand-service/target/brand-service-1.0.0.jar
java -jar brand-consumer/target/brand-consumer-1.0.0.jar
```

## 设计过程

1. **需求分析**：品牌六字段 + 增删改查；查询必须走 Redis；增删改必须先删缓存再改库；系统按微服务拆分，提供者不可用时不能把异常抛给调用方。
2. **数据库设计**：库 `brand_db`（utf8mb4），表 `brand`，字段与任务书《品牌基本信息表》一一对应；`ordered` 默认 0，`status` 默认 1。
3. **服务拆分**：把实体、统一响应、Feign 接口、降级实现抽到 `brand-api`，提供者与消费者共同依赖，同一份契约只写一遍；父 `pom.xml` 用 `dependencyManagement` 导入 `spring-cloud-dependencies`，四个子模块不写 Cloud 版本号。
4. **注册与发现**：`@EnableEurekaServer` 起注册中心，关闭自注册与注册表拉取；两个业务服务 `@EnableDiscoveryClient` 注册，`prefer-ip-address: true`、`instance-id: 服务名:端口`，租约 5s 续 10s 过期，方便演示下线。
5. **远程调用**：`@FeignClient(name = "brand-service")` 按服务名寻址，不写 IP 端口；方法签名与提供者 `BrandController` 完全对齐（`@GetMapping`/`@PathVariable`/`@RequestBody`）。消费者自身不连数据库，只做转发。
6. **熔断降级**：消费者 `feign.hystrix.enabled: true` 打开 Feign 对 Hystrix 的支持，`timeoutInMilliseconds: 2000`；`BrandClientFallback` 实现同一接口并标 `@Component`，任何超时或不可用都返回 `503 + 具体降级原因`。提供者专门留 `/brand/slow/{id}` 睡眠 3 秒，必然超过 2 秒阈值，用于稳定复现熔断。
7. **缓存策略**：查询走 Cache-Aside（`brand:list`、`brand:detail:{id}`，TTL 30 分钟）；增删改先删 `brand:list` 与该 id 的详情键，再写库——先删缓存再改库是任务书明确要求。模糊查询结果变化频繁不写缓存，避免 key 膨胀。
8. **验证**：8 张运行截图与演示录屏一一对应——Eureka 实例列表、Feign 查列表、控制台 `[缓存命中]`、`redis-cli keys brand:*`、Postman 新增「安踏」、列表变 7 条、MySQL 7 条、慢接口返回 503。

## 目录说明

| 路径 | 内容 |
| --- | --- |
| `brand-cloud/` | 完整 Maven 多模块工程，IDEA 直接 Open 此目录 |
| `sql/brand.sql` | 建库建表 + 6 条测试数据 |
| `postman/brand-cloud.postman_collection.json` | 接口测试集合，导入即可逐条发送 |
| `screenshots/01..08-*.png` | 报告图 6-1 ~ 6-8 原图：Eureka 控制台、Postman 查列表、控制台缓存命中、redis-cli 缓存键、Postman 新增、列表 7 条、MySQL 表、熔断 503 |
| `docs/springcloud-brand-report.docx` | 课程设计报告（含完整代码与截图） |
| `docs/submission-notes.txt` | 提交说明：文件清单、环境、启动步骤、功能与演示对应关系（保留原始交付包写法，目录名与本归档略有差异） |
| `demo.mp4` | 演示录屏，1920×1080，约 3 分 20 秒，底部带步骤字幕 |

## 注意事项

- 三个服务的启动顺序不能颠倒：注册中心未就绪时，提供者与消费者注册不上。
- Hystrix 处于维护模式（Spring Cloud 2020 起移除），本例固定在 Hoxton.SR12 才能用；新项目应换 Resilience4j。
- `application.yml` 里数据库密码为本地默认值 123456，入库前未脱敏，仅作课程演示。
- 构建产物 `target/` 不入库。
