# SpringBoot 品牌管理系统

《SpringBoot 开发技术》课程设计一（2026-2027 第 1 学期，分布式技术 CY1 班，指导教师 郑少彬）。
单体后端服务：品牌信息增删改查 + Redis 查询缓存，全部接口用 Postman 验证。

## 技术栈

| 分类 | 选型 | 版本 |
| --- | --- | --- |
| 运行环境 | JDK | 1.8 |
| 构建 | Maven | 3.6 |
| 框架 | Spring Boot | 2.0.1.RELEASE |
| Web | spring-boot-starter-web（内嵌 Tomcat） | 随 Boot |
| 持久层 | Spring Data JPA（Hibernate 5.2） | 2.0.6 |
| 数据库 | MySQL | 5.7 |
| 缓存 | Redis（Lettuce 客户端） | 3.2 |
| 序列化 | Jackson | 2.9 |
| 测试 | Postman | 7.36 |
| IDE | IntelliJ IDEA | 2023.2 |

## 工程结构

```
springboot-brand-manage/
├── brand_manage/                        Maven 工程（端口 9003）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/brand/
│       │   ├── BrandApplication.java            启动类，@EnableCaching
│       │   ├── config/RedisConfig.java          key 字符串 + value JSON 序列化
│       │   ├── controller/BrandController.java  REST 接口
│       │   ├── controller/BrandExceptionHandler.java  @ControllerAdvice 统一异常
│       │   ├── dao/BrandDao.java                JpaRepository + 方法名派生查询
│       │   ├── entity/Result.java               统一响应 flag/code/message/data
│       │   ├── pojo/Brand.java                  @Entity → tb_brand
│       │   └── service/BrandService.java        缓存读写 + 缓存失效
│       └── resources/application.yml            端口、数据源、JPA、Redis
├── sql/brand.sql                        建库建表 + 6 条测试数据
├── postman/
│   ├── brand-manage.postman_collection.json
│   └── brand-add.json                   单条新增请求
└── docs/springboot-brand-report.docx    课程设计报告（含代码与运行截图）
```

请求链路：

```
Postman → BrandController → BrandService → Redis（命中直接返回）
                                      └→ BrandDao(JPA) → MySQL（未命中回填 30 分钟）
```

## 接口清单

统一前缀 `http://127.0.0.1:9003/brand`，返回体固定为 `{flag, code, message, data}`，`code` 20000 成功 / 20001 失败。

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | `/brand` | 查询全部 |
| GET | `/brand/{id}` | 按编号查询 |
| GET | `/brand/search/{brandname}` | 品牌名称模糊查询 |
| POST | `/brand` | 新增（id 由后端 UUID 生成） |
| PUT | `/brand/{id}` | 修改（id 取路径参数） |
| DELETE | `/brand/{id}` | 删除 |

## 启动步骤

1. 建库：`mysql -uroot -p < sql/brand.sql`
2. 改 `brand_manage/src/main/resources/application.yml` 的数据源账号密码（工程内默认 root/123456）。
3. 启动 Redis（默认 6379）。
4. `cd brand_manage && mvn spring-boot:run`，或 IDEA 直接运行 `BrandApplication`。

## 设计过程

1. **需求分析**：任务书给出品牌六字段（编号、名称、企业、排序、描述、状态），功能定为 F1 新增 / F2 删除 / F3 修改 / F4 查询全部 / F5 按编号查 / F6 模糊查；非功能要求为重复查询不重复打库、返回结构统一、异常不暴露堆栈。
2. **数据库设计**：库 `brand_db`（utf8），表 `tb_brand`，主键 `varchar(50)` 由程序生成 32 位 UUID（去横线），不用自增，便于后续分库合并不冲突。
3. **架构设计**：经典三层。控制层只做接收与包装；业务层承担缓存逻辑与主键生成；持久层用 `JpaRepository` 自动实现 CRUD；`BrandDao` 额外用方法名派生 `findByBrandnameLike`，不手写 SQL。
4. **缓存实现**：读走 Cache-Aside——先 `opsForValue().get`，命中即返回，未命中查库后 `set` 回填并设 30 分钟 TTL；写（增删改）后 `redisTemplate.keys("brand:*")` 全量清理，保证不读到旧数据。`RedisConfig` 把 value 序列化改成 JSON，`redis-cli` 里能直接读懂。
5. **异常处理**：`@ControllerAdvice` 捕获全部异常并转成 `Result(false, 20001, msg)`，前端不会收到 500 堆栈。
6. **测试**：Postman 集合覆盖 6 个接口；连续两次「查询全部」可在控制台看到 `[缓存未命中]` → `[缓存命中]`，改数据后能看到 `[缓存清理]`。

## 注意事项

- `pom.xml` 未锁定 MySQL 驱动版本，随 Boot 2.0.1 带入的是 `mysql-connector-java 5.1.x`，对应 `com.mysql.jdbc.Driver`；换成 MySQL 8 需改驱动类为 `com.mysql.cj.jdbc.Driver` 并补 `serverTimezone`。
- 缓存清理用 `keys("brand:*")` 全量扫，数据量大时应换成 `scan` 或按 key 精确删除。
- 报告封面学号/姓名沿用模板占位，未替换为本人信息；正文内容为本项目实际实现。
- 构建产物 `target/` 不入库。
