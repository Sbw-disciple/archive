# libs/ 第三方库

| 目录 | 库 | 版本 | 许可 | 用途 |
|---|---|---|---|---|
| `bitcoinjs-lib/` | bitcoinjs-lib | 7.0.5 | MIT | 客户端 Bitcoin JavaScript 库（地址、交易、脚本、PSBT） |

约定：

- 整包镜像上游源码，**不改造**：`ts_src/` 是 TypeScript 源码，`src/` 是编译产物，`test/` 是上游测试；
- 保留上游 `LICENSE`、`CHANGELOG.md`、`CONTRIBUTING.md`，版权归原作者；
- 需要改动时回到上游仓库提 PR，不在此镜像里分叉；
- `node_modules/` 不入库，用 `npm ci` 按 `package-lock.json` 还原依赖。

快速验证：

```bash
cd libs/bitcoinjs-lib
npm ci
npm test
```
