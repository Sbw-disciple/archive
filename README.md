# hello-git

Git 环境验证仓库，同时存放《软件逆向工程》课程设计一 / 二的两个小项目。

## 项目

| 目录 | 内容 | 关键产出 |
|---|---|---|
| [`lab1-orbit-lock/`](lab1-orbit-lock/) | 实验一：ORBIT-LOCK 逆向分析工具集 | PE/RVA 换算、XOR 还原、FNV-1a 注册机、反调试矩阵 |
| [`lab2-tide-lock/`](lab2-tide-lock/) | 实验二：TIDE-LOCK 六步法分析 | Base64+XOR 还原脚本、哈希计算、六步法 / AI 使用 / Patch 记录表 |

两个项目只用 Python 标准库，`python src/xxx.py` 直接跑；靶场二进制与截图不入库，只留脚本和文档。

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
