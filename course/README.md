# course/ 课程作业

2026-2027 第 1 学期的课程交付，含两门课共四个项目。

| 目录 | 课程 | 内容 | 入口 |
| --- | --- | --- | --- |
| `lab1-orbit-lock/` | 软件逆向工程（李阳） | 实验一：ORBIT-LOCK 逆向分析工具集 | `src/pe_rva.py`、`src/orbit_xor.py`、`src/keygen_fnv1a.py` |
| `lab2-tide-lock/` | 软件逆向工程（李阳） | 实验二：TIDE-LOCK 六步法分析 | `src/solve.py`、`src/hash_check.py` |
| `springboot-brand-manage/` | SpringBoot 开发技术（郑少彬） | 课程设计一：品牌管理系统单体后端，CRUD + Redis 缓存 | `brand_manage/`，端口 9003 |
| `springcloud-brand-cloud/` | SpringCloud 开发技术（郑少彬） | 课程设计二：同业务拆微服务，Eureka + Feign + Hystrix | `brand-cloud/`，8761 / 8081 / 8082 |

约定：

- `lab*` 只用 Python 标准库，`python src/xxx.py` 直接跑，不需要装包；靶场二进制（`*.exe`）、截图、运行记录放各项目 `samples/` 下，已被根 `.gitignore` 排除。
- `springboot-*` / `springcloud-*` 为 Java 8 + Maven 工程，需本地 MySQL 与 Redis；构建产物 `target/` 已被根 `.gitignore` 排除，源码、SQL、Postman 集合、报告与演示截图完整保留。
- 报告与演示录屏按项目拆到各自 `docs/` 与 `demo.mp4`，不再单独存放于外部交付包。
