#!/usr/bin/env python3
"""PE 结构解析与 RVA <-> 文件偏移换算（纯标准库）。

用法：
    python pe_rva.py <pe文件>                  # 打印 DOS/NT 头关键字段与节表
    python pe_rva.py <pe文件> -r 0x401000       # RVA -> 文件偏移
    python pe_rva.py <pe文件> -v 0x140001000    # VA  -> 文件偏移（自动减 ImageBase）
    python pe_rva.py --demo                     # 用当前 Python 解释器自身做样本
"""
import struct
import sys

MACHINE = {0x14C: "x86", 0x8664: "x64", 0xAA64: "ARM64"}


def parse(path):
    with open(path, "rb") as f:
        data = f.read()
    if data[:2] != b"MZ":
        raise ValueError("不是 PE 文件：缺少 MZ 头")
    lfanew = struct.unpack_from("<I", data, 0x3C)[0]
    if data[lfanew:lfanew + 4] != b"PE\0\0":
        raise ValueError("不是 PE 文件：缺少 PE 签名")

    coff = lfanew + 4
    machine, nsec, _, _, _, opt_size, _ = struct.unpack_from("<HHIIIHH", data, coff)
    opt = coff + 20
    magic = struct.unpack_from("<H", data, opt)[0]
    pe32p = magic == 0x20B
    if magic not in (0x10B, 0x20B):
        raise ValueError("未知 OptionalHeader Magic: 0x%X" % magic)

    image_base = struct.unpack_from("<Q" if pe32p else "<I", data, opt + (24 if pe32p else 28))[0]
    entry = struct.unpack_from("<I", data, opt + 16)[0]
    size_of_headers = struct.unpack_from("<I", data, opt + 60)[0]
    num_dirs = struct.unpack_from("<I", data, opt + (108 if pe32p else 92))[0]

    sec_off = opt + opt_size
    sections = []
    for i in range(nsec):
        base = sec_off + i * 40
        name = data[base:base + 8].rstrip(b"\0").decode("latin1")
        vsize, vaddr, rawsize, rawptr = struct.unpack_from("<IIII", data, base + 8)
        chars = struct.unpack_from("<I", data, base + 36)[0]
        sections.append({
            "name": name, "vsize": vsize, "vaddr": vaddr,
            "rawsize": rawsize, "rawptr": rawptr, "chars": chars,
        })

    return {
        "path": path, "size": len(data), "pe32p": pe32p, "machine": machine,
        "image_base": image_base, "entry": entry, "size_of_headers": size_of_headers,
        "sections": sections, "num_dirs": num_dirs,
    }


def rva_to_offset(pe, rva):
    """RVA -> 文件偏移；落在头部时原样返回，落在节的空洞里返回 None。"""
    if rva < pe["size_of_headers"]:
        return rva
    for s in pe["sections"]:
        span = max(s["vsize"], s["rawsize"])
        if s["vaddr"] <= rva < s["vaddr"] + span:
            delta = rva - s["vaddr"]
            if delta >= s["rawsize"]:
                return None  # 未初始化数据（.bss 一类），磁盘上没有对应字节
            return s["rawptr"] + delta
    return None


def offset_to_rva(pe, off):
    for s in pe["sections"]:
        if s["rawptr"] <= off < s["rawptr"] + s["rawsize"]:
            return s["vaddr"] + (off - s["rawptr"])
    if off < pe["size_of_headers"]:
        return off
    return None


def show(pe):
    print(f"文件      : {pe['path']}  ({pe['size']} 字节)")
    print(f"架构      : {MACHINE.get(pe['machine'], hex(pe['machine']))}"
          f"  {'PE32+' if pe['pe32p'] else 'PE32'}")
    print(f"ImageBase : 0x{pe['image_base']:X}")
    print(f"入口 RVA  : 0x{pe['entry']:X} -> 文件偏移 0x{rva_to_offset(pe, pe['entry']) or 0:X}")
    print(f"头部大小  : 0x{pe['size_of_headers']:X}")
    print()
    head = f"{'节':<10}{'VAddr':>12}{'VSize':>12}{'RawPtr':>12}{'RawSize':>12}  属性"
    print(head)
    print("-" * len(head))
    for s in pe["sections"]:
        flag = "R" if s["chars"] & 0x40000000 else "-"
        flag += "W" if s["chars"] & 0x80000000 else "-"
        flag += "X" if s["chars"] & 0x20000000 else "-"
        cells = [f"0x{s[k]:X}".rjust(12) for k in ("vaddr", "vsize", "rawptr", "rawsize")]
        print(f"{s['name']:<10}" + "".join(cells) + f"  {flag}")


def main(argv):
    if not argv:
        print(__doc__)
        return 1
    if argv[0] == "--demo":
        path, rest = sys.executable, argv[1:]
    elif argv[0].startswith("-"):
        print(__doc__)
        return 1
    else:
        path, rest = argv[0], argv[1:]

    pe = parse(path)
    show(pe)

    i = 0
    while i < len(rest):
        a = rest[i]
        if a in ("-r", "-v") and i + 1 < len(rest):
            val = int(rest[i + 1], 0)
            rva = val - pe["image_base"] if a == "-v" else val
            off = rva_to_offset(pe, rva)
            print(f"\n{'VA' if a == '-v' else 'RVA'} 0x{val:X}"
                  f" -> RVA 0x{rva:X} -> 文件偏移 "
                  + (f"0x{off:X}" if off is not None else "未映射（内存中无文件对应字节）"))
            i += 2
        else:
            i += 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
