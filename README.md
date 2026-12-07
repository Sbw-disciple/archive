# hello-git

个人项目归档仓库，按类别分目录存放；同时用于验证 Git / GitHub SSH 通道。

## 分类索引

| 目录 | 分类 | 项目 | 说明 |
|---|---|---|---|
| [`course/`](course/) | 课程作业 | `lab1-orbit-lock`、`lab2-tide-lock`、`springboot-brand-manage`、`springcloud-brand-cloud` | 《软件逆向工程》实验一 / 二（Python 脚本 + 分析文档）；《SpringBoot 开发技术》《SpringCloud 开发技术》课程设计，同一品牌管理业务的单体与微服务两版 |
| [`game/`](game/) | 游戏工具 | `ggbh` | 鬼谷八荒内置修改器（MelonLoader 插件，C#） |
| [`libs/`](libs/) | 第三方库 | `bitcoinjs-lib` | Bitcoin JavaScript 库镜像（TypeScript + JS） |
| [`blockchain/`](blockchain/) | 区块链 | `chain-indexer` | 以太坊 ERC20 转账索引：Go 后台抓取入库 + HTTP 按地址查流水（Go + PostgreSQL） |

```
hello-git/
├─ course/                 课程作业
│  ├─ lab1-orbit-lock/     ORBIT-LOCK 逆向分析：PE/RVA 换算、XOR 还原、FNV-1a 注册机
│  ├─ lab2-tide-lock/      TIDE-LOCK 六步法：Base64+XOR 还原、哈希、记录表
│  ├─ springboot-brand-manage/  品牌管理系统（单体）：Spring Boot 2.0 + JPA + MySQL + Redis，:9003
│  └─ springcloud-brand-cloud/  品牌管理系统（微服务）：Eureka 8761 + 提供者 8081 + 消费者 8082，Feign + Hystrix
├─ game/
│  └─ ggbh/                鬼谷八荒内置修改器：F4 悬浮窗，属性/道具/任务实时修改
├─ libs/
│  └─ bitcoinjs-lib/       比特币 JS 库（含 src/ 编译产物与 ts_src/ 源码）
└─ blockchain/
   └─ chain-indexer/       以太坊 ERC20 转账索引：ingester 抓 eth_getLogs 入 PG，HTTP :8080 查流水
```

## 各类别说明

- **course/**：逆向实验只用 Python 标准库，`python src/xxx.py` 直接跑。品牌管理课程设计为 Java 8 + Maven 工程，需本地 MySQL 3306 与 Redis 6379；运行步骤见各项目 README。靶场二进制、运行记录、`target/` 构建产物不入库（见 `.gitignore`）。
- **game/**：C# 项目，需 .NET 8 SDK 构建，产物 `GhbgMod.dll` 放游戏 `Mods/` 目录；只支持单机模式。
- **libs/**：第三方库整包镜像，保留上游 LICENSE 与 CHANGELOG，不改造源码；改动请回到上游仓库进行。
- **blockchain/**：Go + PostgreSQL 链上索引。`chain-indexer` 后台 goroutine 用 eth_getLogs 抓 ERC20 Transfer 入库，HTTP 接口按地址查流水；跑前设 `DB_PASSWORD` 环境变量，`go run .` 启动。

## 用途

验证 Windows 11 + Git 2.56 + GitHub SSH 通道是否完整可用。

## 环境

| 项 | 值 |
|---|---|
| 系统 | Windows 11 家庭版 |
| Git | 2.56.0.windows.4 |
| 连接方式 | SSH over 443（`ssh.github.com:443`） |
| 默认分支 | main |

## 为什么用 443 端口

GitHub 的 SSH 默认端口 22 在国内部分网络下会被阻断。改用 `ssh.github.com:443` 可以走 HTTPS 端口，绕过限制。

配置写在 `~/.ssh/config`：

```
Host github.com
    HostName ssh.github.com
    Port 443
    User git
    IdentityFile ~/.ssh/id_ed25519
    IdentitiesOnly yes
```

配置之后，`git@github.com` 会自动连到 443 端口，地址写法不需要改。

## 注意

本机存在 hosts 劫持与伪造根证书（学校要求的学术访问工具所致），HTTPS 流量可能被解密。

因此本仓库全程使用 SSH 协议，不受证书体系影响。
