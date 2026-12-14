#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""根据调用方给出的名字，在 docs/roster.md 里认领身份。

用法：
  Linux / macOS: python3 scripts/whoami.py <名字>
  Windows:       py -3 scripts/whoami.py <名字>
可用任意一个认领名：GitHub 用户名 / 模块名 / 分支名。
"""

import sys
from pathlib import Path

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")


def main():
    if len(sys.argv) != 2 or not sys.argv[1].strip():
        print("用法：python scripts/whoami.py <名字>（Windows 可用 py -3）")
        return 2

    name = sys.argv[1].strip().lower()
    roster = Path(__file__).resolve().parent.parent / "docs" / "roster.md"
    try:
        lines = roster.read_text(encoding="utf-8").splitlines()
    except OSError as exc:
        print("读不到 %s：%s" % (roster, exc))
        return 2

    matches = []
    for line in lines:
        if not line.startswith("|") or "docs/roles/" not in line:
            continue
        cells = [cell.strip() for cell in line.strip("|").split("|")]
        if len(cells) < 4:
            continue
        if name in cells[0].lower():
            matches.append(cells)

    if not matches:
        print("没有匹配的名字：%s" % sys.argv[1])
        return 1
    if len(matches) > 1:
        print("匹配到多行，停止，不要猜：")
        for cells in matches:
            print(" | ".join(cells))
        return 3

    cells = matches[0]
    print("分支：%s" % cells[1].strip("`"))
    print("模块：%s" % cells[2])
    print("角色文件：%s" % cells[3].strip("`"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
