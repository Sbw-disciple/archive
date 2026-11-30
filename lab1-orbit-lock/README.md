# 实验一 · ORBIT-LOCK 逆向分析工具集

《软件逆向工程》课程设计一（2026-2027 第 1 学期，授课教师：李阳）配套的可复现分析工具。
靶场程序 `orbit_lock_easy.exe` / `orbit_lock_hard.exe` 为课程提供，**本仓库不含二进制样本**，只放自写脚本与文档。

## 目录

```
lab1-orbit-lock/
├─ src/
│  ├─ pe_rva.py          PE 结构解析 + RVA/VA ↔ 文件偏移换算
│  ├─ orbit_xor.py       第 2 关 XOR 混淆还原（爆破 / 前缀反推 / 指定密钥）
│  └─ keygen_fnv1a.py    FNV-1a 注册机，任意用户名生成序列号
├─ docs/
│  ├─ 01-任务书要点.md    任务书 7 条要求逐条对照
│  ├─ 02-分析流程.md      静态 + 动态的完整步骤与判据
│  ├─ 03-反调试矩阵.md    ad_suite 三项反调试的原理与绕过
│  └─ 04-报告提纲.md      报告章节与截图清单
└─ samples/              放自己的样本与运行记录（不入库）
```

## 快速开始

```bash
python src/pe_rva.py --demo                          # 拿 python.exe 当样本，看节表
python src/pe_rva.py orbit_lock_easy.exe -r 0x401000 # RVA -> 文件偏移
python src/pe_rva.py orbit_lock_hard.exe -v 0x140002A50
python src/orbit_xor.py --hex 0e131e1f7711 --prefix ORBIT   # 已知明文开头反推密钥
python src/orbit_xor.py --hex 0e131e1f7711 --key 5A
python src/keygen_fnv1a.py 张三 --dash                # 3901-87FB
python src/keygen_fnv1a.py 张三 --verify 390187FB      # 校验
```

全部脚本只依赖标准库，Python 3.8+ 直接跑，不需要装包。

## 三个脚本各自解决什么

| 脚本 | 对应任务书要求 | 关键点 |
|---|---|---|
| `pe_rva.py` | 用 DIE / PE-bear 完成样本识别，正确完成 RVA 与文件偏移换算 | 节表驱动换算，`.bss` 这类未初始化区返回「未映射」而不是瞎算 |
| `orbit_xor.py` | 还原第 2 关 XOR 混淆并解出明文口令 | 可读性打分排序，怪符号倒扣；有已知前缀时直接解方程 |
| `keygen_fnv1a.py` | 编写 FNV-1a 注册机，对任意用户名生成正确序列号 | 32/64 位常量分离，`verify()` 复刻程序的比较逻辑 |

## FNV-1a 说明

```
h = 0x811C9DC5 (32位) / 0xCBF29CE484222325 (64位)
for b in name.encode('utf-8'):
    h = ((h ^ b) * prime) & mask      # 先异或再乘，区别于 FNV-1
```

自检向量：`fnv1a(b"a") = 0xE40C292C`、`fnv1a(b"foobar") = 0xBF9CF968`，与公开资料一致，
用来确认算法没抄错——这一步对应任务书「结论须有证据」。

## 合规说明

只对课程提供的靶场程序做分析，脚本不包含任何绕过商业软件授权的内容；
样本二进制、截图原图与运行记录留在本机 `samples/`，不入库。
