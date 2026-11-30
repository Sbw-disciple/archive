#!/usr/bin/env python3
"""第 2 关 XOR 混淆还原：单字节爆破 / 已知前缀求密钥 / 指定密钥解出明文。

用法：
    python orbit_xor.py --hex 1E2A3B...            # 单字节密钥爆破，按可读性打分取前 10
    python orbit_xor.py --hex 1E2A3B... --key 5A   # 指定密钥（hex）
    python orbit_xor.py --hex 1E2A3B... --prefix ORBIT   # 已知明文开头，反推密钥
    python orbit_xor.py --demo                      # 用内置样例跑一遍
"""
import argparse
import string

PRINTABLE = set(bytes(string.printable, "ascii")) - {0x0B, 0x0C}
# 明文里常见的字符：字母、数字、空格和少量标点
PLAUSIBLE = set(b"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
                b" _-./:=@{}(),:'\"")


def xor(data, key):
    """key 为 bytes，按位循环异或。"""
    return bytes(b ^ key[i % len(key)] for i, b in enumerate(data))


def score(buf):
    """可读性打分：常见字符占比 + 元音比例（英文口令的粗略特征） - 怪符号惩罚。"""
    if not buf:
        return 0.0
    good = sum(1 for b in buf if b in PLAUSIBLE)
    bad = sum(1 for b in buf if b not in PRINTABLE)
    lower = bytes(buf).lower()
    vowel = sum(1 for b in lower if b in b"aeiou")
    ratio = vowel / len(buf)
    return good / len(buf) * 100 - bad * 5 + max(0.0, 1 - abs(ratio - 0.38) / 0.38) * 20


def brute(data, top=10):
    out = []
    for k in range(256):
        buf = xor(data, bytes([k]))
        out.append((score(buf), k, buf))
    out.sort(reverse=True)
    return out[:top]


def main():
    ap = argparse.ArgumentParser(description="XOR 混淆还原")
    ap.add_argument("--hex", help="密文字节串（hex）")
    ap.add_argument("--file", help="从文件读密文，与 --hex 二选一")
    ap.add_argument("--key", help="密钥 hex，多字节自动循环")
    ap.add_argument("--prefix", help="已知明文前缀，用于反推单字节密钥")
    ap.add_argument("--top", type=int, default=10, help="爆破时列出前 N 个候选")
    ap.add_argument("--demo", action="store_true", help="运行内置样例")
    args = ap.parse_args()

    if args.demo:
        plain = "ORBIT-K2-XOR-PASS".encode()
        k = 0x5A
        args.hex = xor(plain, bytes([k])).hex()
        print(f"[样例] 明文 {plain.decode()}  密钥 0x{k:02X}")
        print(f"[样例] 密文 {args.hex}")

    if not args.hex and not args.file:
        ap.error("需要 --hex / --file / --demo 之一")

    data = bytes.fromhex(args.hex) if args.hex else open(args.file, "rb").read()
    print(f"密文长度 {len(data)} 字节")

    if args.prefix:
        want = args.prefix.encode()
        found = [k for k in range(256) if xor(data[:len(want)], bytes([k])) == want]
        if found:
            for k in found:
                print(f"命中密钥 0x{k:02X} -> {(xor(data, bytes([k]))).decode('utf-8', 'replace')}")
            return
        print("单字节假设不成立，尝试多字节或确认前缀是否抄对")
        return

    if args.key:
        key = bytes.fromhex(args.key)
        buf = xor(data, key)
        print(f"密钥 {args.key.upper()} 解出：{buf.decode('utf-8', 'replace')}")
        print(f"原始字节：{buf.hex(' ')}")
        return

    print(f"\n单字节爆破候选（可读性降序，前 {args.top}）：")
    for sc, k, buf in brute(data, args.top):
        text = "".join(chr(b) if b in PRINTABLE else "." for b in buf)
        print(f"  key=0x{k:02X}  score={sc:5.2f}  {text}")


if __name__ == "__main__":
    main()
