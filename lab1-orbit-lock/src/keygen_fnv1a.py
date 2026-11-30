#!/usr/bin/env python3
"""FNV-1a 注册机：任意用户名 -> 正确的序列号，并可反向校验。

用法：
    python keygen_fnv1a.py 张三
    python keygen_fnv1a.py 张三 --bits 64 --dash
    python keygen_fnv1a.py --verify 张三 7C9E1B4D
"""
import argparse

OFFSET32, PRIME32 = 0x811C9DC5, 0x01000193
OFFSET64, PRIME64 = 0xCBF29CE484222325, 0x100000001B3


def fnv1a(data: bytes, bits: int = 32) -> int:
    """FNV-1a：先 xor 再乘，32/64 位各一套常量。"""
    if bits == 64:
        h, prime, mask = OFFSET64, PRIME64, (1 << 64) - 1
    else:
        h, prime, mask = OFFSET32, PRIME32, 0xFFFFFFFF
    for b in data:
        h ^= b
        h = (h * prime) & mask
    return h


def serial(name: str, bits: int = 32, dash: bool = False, upper: bool = True) -> str:
    """用户名按 UTF-8 编码后做 FNV-1a，输出定长大写十六进制。"""
    width = bits // 4
    text = f"{fnv1a(name.encode('utf-8'), bits):0{width}X}"
    if not upper:
        text = text.lower()
    if dash:
        half = width // 2
        text = f"{text[:half]}-{text[half:]}"
    return text


def verify(name: str, code: str, bits: int = 32) -> bool:
    """把用户输入规范化后与本地计算结果比对，等价于程序里的比较逻辑。"""
    norm = code.replace("-", "").replace(" ", "").strip().upper()
    return norm == serial(name, bits).replace("-", "")


def main():
    ap = argparse.ArgumentParser(description="FNV-1a 注册机")
    ap.add_argument("name", nargs="?", help="用户名")
    ap.add_argument("--bits", type=int, choices=(32, 64), default=32)
    ap.add_argument("--dash", action="store_true", help="序列号中间插入分隔符")
    ap.add_argument("--lower", action="store_true", help="小写输出")
    ap.add_argument("--verify", metavar="CODE", help="校验给定序列号是否匹配该用户名")
    args = ap.parse_args()

    if not args.name:
        ap.error("需要用户名")
    if args.verify is not None:
        ok = verify(args.name, args.verify, args.bits)
        print(f"用户名 {args.name}  序列号 {args.verify}  ->  {'通过' if ok else '不通过'}")
        print(f"应为 {serial(args.name, args.bits)}")
        return

    print(f"用户名 : {args.name}   (UTF-8 {args.name.encode('utf-8').hex(' ')})")
    print(f"哈希   : 0x{fnv1a(args.name.encode('utf-8'), args.bits):0{args.bits // 4}X}")
    print(f"序列号 : {serial(args.name, args.bits, args.dash, not args.lower)}")

    print("\n批量示例：")
    for n in ("张三", "student", "2024140040142", "test"):
        print(f"  {n:<16}{serial(n, args.bits, args.dash, not args.lower)}")


if __name__ == "__main__":
    main()
