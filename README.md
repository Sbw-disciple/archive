# hello-git

个人项目归档仓库，按类别分目录存放；同时用于验证 Git / GitHub SSH 通道。

## 分类索引

| 目录 | 分类 | 项目 | 说明 |
|---|---|---|---|
| [`course/`](course/) | 课程作业 | `lab1-orbit-lock`、`lab2-tide-lock` | 《软件逆向工程》课程设计一 / 二，脚本 + 分析文档 |
| [`game/`](game/) | 游戏工具 | `ggbh` | 鬼谷八荒内置修改器（MelonLoader 插件，C#） |
| [`libs/`](libs/) | 第三方库 | `bitcoinjs-lib` | Bitcoin JavaScript 库镜像（TypeScript + JS） |

```
hello-git/
├─ course/                 课程作业
│  ├─ lab1-orbit-lock/     ORBIT-LOCK 逆向分析：PE/RVA 换算、XOR 还原、FNV-1a 注册机
│  └─ lab2-tide-lock/      TIDE-LOCK 六步法：Base64+XOR 还原、哈希、记录表
├─ game/
│  └─ ggbh/                鬼谷八荒内置修改器：F4 悬浮窗，属性/道具/任务实时修改
└─ libs/
   └─ bitcoinjs-lib/       比特币 JS 库（含 src/ 编译产物与 ts_src/ 源码）
```

## 各类别说明

- **course/**：只用 Python 标准库，`python src/xxx.py` 直接跑。靶场二进制、截图、运行记录不入库（见 `.gitignore`）。
- **game/**：C# 项目，需 .NET 8 SDK 构建，产物 `GhbgMod.dll` 放游戏 `Mods/` 目录；只支持单机模式。
- **libs/**：第三方库整包镜像，保留上游 LICENSE 与 CHANGELOG，不改造源码；改动请回到上游仓库进行。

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
