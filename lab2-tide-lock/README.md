# 实验二 · TIDE-LOCK 六步法分析工具

《软件逆向工程》课程设计二（程序综合分析）配套仓库，覆盖任务书要求的「程序观察 → 信息提取 → 智能分析 → Python 实现 → 程序验证 → 结论复盘」六步法。
样本 `tide_lock.exe` 由课程提供，**本仓库不含二进制**。

## 目录

```
lab2-tide-lock/
├─ src/
│  ├─ solve.py          Base64 + XOR 还原（< 30 行，带中间输出）
│  └─ hash_check.py     MD5 / SHA1 / SHA256，用于进阶加分项
├─ docs/
│  ├─ 六步法记录表.md    任务书要求填的表，带填法示例
│  ├─ AI使用记录表.md    每条 AI 结论标注 采纳/存疑/否定 + 核验动作
│  ├─ Patch记录表.md     条件跳转 Patch 的地址与字节记录
│  └─ 评分对照.md        25/25/20/15/+10 五项怎么拿满
└─ samples/             本地样本与截图（不入库）
```

## 快速开始

```bash
python src/solve.py                       # 内置密文，自动筛单字节密钥
python src/solve.py <base64密文> 5A        # 已知密钥直接解
python src/hash_check.py TIDE-KEY-2026-A7F3
```

输出示例：

```
[1] Base64 解码：18 字节 -> 0e 13 1e 1f 77 11 1f 03 77 68 6a 68 6c 77 1b 6d 1c 69
[2] 候选 key=0x5A -> TIDE-KEY-2026-A7F3
```

## 校验链还原思路

任务书要求说明完整校验流程：**长度检查 → XOR 变换 → Base64 编码 → 结果比较**。
Ghidra 里对应的四段特征：

| 阶段 | 伪代码特征 | 观察点 |
|---|---|---|
| 长度检查 | `if (strlen(input) != 20) fail;` | 立即数与比较 |
| XOR 变换 | `buf[i] ^= key;` 循环 | 循环里对同一缓冲区的异或 |
| Base64 编码 | 查表 `ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/` | 64 字节常量表 |
| 结果比较 | `strcmp(encoded, const)` 或逐字节比较 | 比较双方缓冲区 |

`src/solve.py` 走的是反方向：把常量密文 Base64 解回字节，再异或掉 key，得到许可证密钥。

## 加分项

- **Hash**：`hash_check.py` 出 MD5/SHA256，报告里说明「校验侧只存摘要、口令不落盘」，并指出 MD5 已不适合安全存储。
- **Patch**：把条件跳转改成无条件（或 `nop`），让任意 20 字符输入通过，记录地址与前后字节，见 `docs/Patch记录表.md`。

## 合规说明

只对课程教学样本做分析；脚本与文档不包含任何针对商业软件的破解内容，样本二进制不入库。
