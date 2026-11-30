#!/usr/bin/env python3
"""正确密钥的哈希计算：MD5 / SHA256，用于说明 Hash 在许可证校验里的作用。

    python hash_check.py TIDE-KEY-2026-A7F3
    python hash_check.py --file key.txt
"""
import argparse
import hashlib


def digest(text: str) -> dict:
    """同一份字节流走三种摘要，输出大写小写两版，便于和程序里的常量对照。"""
    data = text.encode("utf-8")
    return {
        "md5": hashlib.md5(data).hexdigest(),
        "sha1": hashlib.sha1(data).hexdigest(),
        "sha256": hashlib.sha256(data).hexdigest(),
    }


def main():
    ap = argparse.ArgumentParser(description="密钥哈希计算")
    ap.add_argument("text", nargs="?", default="TIDE-KEY-2026-A7F3")
    ap.add_argument("--file", help="从文件读取（按原始字节计算）")
    args = ap.parse_args()

    if args.file:
        data = open(args.file, "rb").read()
        text = data.decode("utf-8", "replace")
        print(f"输入文件 : {args.file}（{len(data)} 字节，末尾换行也计入）")
    else:
        data, text = args.text.encode("utf-8"), args.text
        print(f"输入串   : {text}（UTF-8 {data.hex(' ')}）")

    print()
    for name, func in (("MD5", hashlib.md5), ("SHA1", hashlib.sha1), ("SHA256", hashlib.sha256)):
        h = func(data).hexdigest()
        print(f"{name:<8} 小写 {h}")
        print(f"{'':<8} 大写 {h.upper()}")

    print("\n用途：校验侧只存摘要不存明文；输入密钥算完摘要再比对，口令不落盘。")
    print("注意：MD5/SHA1 已不适合做安全口令存储（可彩虹表碰撞），课程里仅用于演示流程。")


if __name__ == "__main__":
    main()
