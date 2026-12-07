# SpringCloud 品牌管理系统

数字技术产业学院 2024 级《SpringCloud 开发技术》课程设计
—— 基于 Spring Cloud 的品牌信息管理微服务，实现品牌增删改查、Redis 缓存、Eureka 注册发现、Feign 远程调用与 Hystrix 熔断降级。

## 一、技术栈

| 分类 | 选型 | 版本 |
| --- | --- | --- |
| 运行环境 | JDK | 1.8 |
| 构建工具 | Maven | 3.6+ |
| 基础框架 | Spring Boot | 2.3.12.RELEASE |
| 微服务框架 | Spring Cloud | Hoxton.SR12 |
| 注册中心 | Eureka | 随 Spring Cloud |
| 远程调用 | OpenFeign | 随 Spring Cloud |
| 熔断降级 | Hystrix | 随 Spring Cloud |
| 持久层 | Spring Data JPA + Hibernate | 随 Spring Boot |
| 数据库 | MySQL | 8.x |
| 缓存 | Redis | 5.x / 6.x |

## 二、模块说明

```
brand-cloud
├── eureka-server      注册中心        端口 8761
├── brand-api          公共模块        实体 / 统一响应 / Feign 接口 / 降级实现
├── brand-service      服务提供者      端口 8081，JPA + MySQL + Redis
└── brand-consumer     服务消费者      端口 8082，Feign 调用 + Hystrix 熔断
```

调用链路：

```
PostMan → brand-consumer(8082) → Feign → brand-service(8081) → Redis → MySQL
                    ↑                          ↑
                    └────── Eureka(8761) ──────┘
```

## 三、环境准备

1. 安装 JDK 1.8，配置 `JAVA_HOME`。
2. 安装 MySQL 8.x，启动服务，默认端口 3306。
3. 安装 Redis（Windows 可用 Redis-x64 免安装版），启动，默认端口 6379。
4. 执行建表脚本：

```bash
mysql -uroot -p < sql/brand.sql
```

5. 按本机实际情况修改数据库账号密码：
   - `brand-service/src/main/resources/application.yml` 中的 `spring.datasource.username` / `password`

## 四、编译与启动

编译打包：

```bash
mvn clean package -DskipTests
```

依次启动三个服务（顺序不能颠倒）：

```bash
java -jar eureka-server/target/eureka-server-1.0.0.jar
java -jar brand-service/target/brand-service-1.0.0.jar
java -jar brand-consumer/target/brand-consumer-1.0.0.jar
```

启动完成后访问 <http://127.0.0.1:8761> 可以看到 `BRAND-SERVICE` 与 `BRAND-CONSUMER` 两个实例已注册。

用 IDEA 启动时，直接运行三个启动类即可：
`EurekaServerApplication`、`BrandServiceApplication`、`BrandConsumerApplication`。

## 五、接口清单

消费者对外接口（PostMan 测试这一组）：

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | `http://127.0.0.1:8082/api/brand/list` | 查询全部品牌 |
| GET | `http://127.0.0.1:8082/api/brand/list?brandname=华` | 按名称模糊查询 |
| GET | `http://127.0.0.1:8082/api/brand/b1001` | 按主键查询 |
| POST | `http://127.0.0.1:8082/api/brand` | 新增品牌 |
| PUT | `http://127.0.0.1:8082/api/brand` | 修改品牌 |
| DELETE | `http://127.0.0.1:8082/api/brand/b1001` | 删除品牌 |
| GET | `http://127.0.0.1:8082/api/brand/slow/b1001` | 慢接口，验证熔断 |

新增 / 修改的请求体：

```json
{
  "id": "b2001",
  "brandname": "安踏",
  "companyname": "安踏体育用品有限公司",
  "ordered": 7,
  "description": "专业运动品牌",
  "status": 1
}
```

新增时不传 `id` 会自动生成 32 位 UUID。

## 六、演示要点

### 1. Redis 缓存验证

连续两次调用 `GET /api/brand/list`，观察 `brand-service` 控制台：

- 第一次：`[缓存未命中] 已从 MySQL 查询并回写 Redis`
- 第二次：`[缓存命中]`

用 `redis-cli` 查看缓存内容：

```bash
redis-cli keys "brand:*"
redis-cli get "brand:list"
```

执行任意增删改后，`brand:list` 与 `brand:detail:{id}` 会被先删除，再次查询会重新回源。

### 2. Feign 远程调用验证

`brand-consumer` 不连数据库，所有请求都通过 `BrandClient` 转发到 `brand-service`，
在 PostMan 中调用 `/api/brand/list` 能返回数据即说明 Feign 调用成功。

### 3. Hystrix 熔断验证

方式一（超时熔断，推荐演示）：调用 `GET /api/brand/slow/b1001`，
提供者睡眠 3 秒，超过 Hystrix 的 2 秒阈值，立即返回：

```json
{"code": 503, "msg": "品牌服务暂时不可用，已触发熔断降级（慢接口超时）", "data": null}
```

方式二（宕机熔断）：直接停掉 `brand-service` 进程，再调用任意接口，
返回 `{"code":503,"msg":"品牌服务暂时不可用，已触发熔断降级（列表）","data":null}`。

## 七、PostMan 导入

导入 `postman/brand-cloud.postman_collection.json`，集合内的请求已按上面的接口清单配好，
直接逐个发送即可。
