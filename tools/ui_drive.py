#!/usr/bin/env python3
"""Small helper to drive the app over adb during smoke testing.

Usage:
  ui_drive.py texts                  -> print all text nodes with bounds
  ui_drive.py tap <text> [offset_y]  -> tap center of first node with this text (+y offset)
  ui_drive.py tapxy <x> <y>          -> tap raw coordinates
  ui_drive.py shot <name>            -> screencap + pull to /tmp/<name>.png
  ui_drive.py type <text>            -> type text (needs a focused input)
"""
import re
import subprocess
import sys

ADB = ["adb", "-s", "192.168.240.112:5555"]


def sh(*args, **kw):
    return subprocess.run(ADB + list(args), capture_output=True, text=True, **kw).stdout


def dump():
    sh("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = sh("shell", "cat", "/sdcard/ui.xml")
    return xml


def nodes(xml):
    out = []
    for m in re.finditer(r'<node[^>]*/?>', xml):
        tag = m.group(0)
        text = re.search(r'text="([^"]*)"', tag)
        bounds = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        clickable = re.search(r'clickable="(\w+)"', tag)
        if text and bounds:
            t = text.group(1).replace("&amp;", "&").replace("&quot;", '"').replace("&#39;", "'")
            x1, y1, x2, y2 = map(int, bounds.groups())
            out.append({
                "text": t,
                "bounds": (x1, y1, x2, y2),
                "clickable": clickable.group(1) == "true" if clickable else False,
            })
    return out


def main():
    cmd = sys.argv[1] if len(sys.argv) > 1 else "texts"
    if cmd == "texts":
        xml = dump()
        for n in nodes(xml):
            if n["text"].strip():
                print(f'{n["bounds"]} clickable={n["clickable"]} :: {n["text"][:60]}')
    elif cmd == "tap":
        target = sys.argv[2]
        offset = int(sys.argv[3]) if len(sys.argv) > 3 else 0
        xml = dump()
        for n in nodes(xml):
            if target in n["text"]:
                x1, y1, x2, y2 = n["bounds"]
                x = (x1 + x2) // 2
                y = (y1 + y2) // 2 + offset
                print(f"tapping ({x},{y}) for '{n['text'][:40]}'")
                print(sh("shell", "input", "tap", str(x), str(y)))
                return
        print("NOT FOUND:", target)
        sys.exit(1)
    elif cmd == "tapxy":
        print(sh("shell", "input", "tap", sys.argv[2], sys.argv[3]))
    elif cmd == "shot":
        name = sys.argv[2] if len(sys.argv) > 2 else "shot"
        sh("shell", "screencap", "-p", "/sdcard/s.png")
        subprocess.run(ADB + ["pull", "/sdcard/s.png", f"/tmp/{name}.png"], capture_output=True)
        print(f"/tmp/{name}.png")
    elif cmd == "type":
        print(sh("shell", "input", "text", sys.argv[2]))
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
