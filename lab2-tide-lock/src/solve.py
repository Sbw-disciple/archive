#!/usr/bin/env python3
"""TIDE-LOCK 许可证密钥还原：Base64 解码 -> XOR 还原（代码 < 30 行）。

    python solve.py                    # 内置密文，自动筛单字节密钥
    python solve.py <base64> 5A        # 指定密文与密钥（hex）
"""
import base64
import sys

CIPHER = "DhMeH3cRHwN3aGpobHcbbRxp"   # 演示用密文，实际换成 Ghidra/strings 里读到的字符串
OK = set("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_")


def main():
    b64 = sys.argv[1] if len(sys.argv) > 1 else CIPHER
    raw = base64.b64decode(b64)
    print(f"[1] Base64 解码：{len(raw)} 字节 -> {raw.hex(' ')}")

    if len(sys.argv) > 2:                      # 已知密钥，直接解
        k = int(sys.argv[2], 16)
        print(f"[2] key=0x{k:02X} -> {bytes(c ^ k for c in raw).decode('utf-8', 'replace')}")
        return

    for k in range(256):                       # 未知密钥，按"像口令"筛出来
        text = bytes(c ^ k for c in raw).decode("latin1")
        if text.isascii() and text.isprintable() and sum(c in OK for c in text) / len(text) > 0.9:
            print(f"[2] 候选 key=0x{k:02X} -> {text}")


if __name__ == "__main__":
    main()
