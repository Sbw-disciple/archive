# course/ 课程作业

《软件逆向工程》课程设计（2026-2027 第 1 学期，教师：李阳）的两份作业。

| 目录 | 内容 | 入口 |
|---|---|---|
| `lab1-orbit-lock/` | 实验一：ORBIT-LOCK 逆向分析工具集 | `src/pe_rva.py`、`src/orbit_xor.py`、`src/keygen_fnv1a.py` |
| `lab2-tide-lock/` | 实验二：TIDE-LOCK 六步法分析 | `src/solve.py`、`src/hash_check.py` |

约定：

- 只用 Python 标准库，`python src/xxx.py` 直接跑，不需要装包；
- 靶场二进制（`*.exe`）、截图、运行记录放各项目 `samples/` 下，已被根 `.gitignore` 排除；
- 报告文档（docx/pdf）不在此目录，单独存放于交付包。
