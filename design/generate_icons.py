#!/usr/bin/env python3
# 【历史脚本】早期位图图标生成器：从 design/ic_launcher_source.png 生成
# Android 各密度 mipmap PNG。当前版本 App 已改用矢量图标
# app/src/main/res/drawable/ic_launcher.xml，不再需要本脚本生成 mipmap。
# 本脚本与 design/ 下的 PNG 仅作为原始设计稿留档，保留供参考。
# 用法（如需重新生成位图）：把 1024x1024（或更大正方形）原图放到
# design/ic_launcher_source.png，然后执行：python3 design/generate_icons.py
import os
from PIL import Image

BASE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(BASE, "ic_launcher_source.png")
RES = os.path.join(BASE, "..", "app", "src", "main", "res")

# 密度 -> 启动图标边长（px）
SIZES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}


def main():
    im = Image.open(SRC).convert("RGBA")
    w, h = im.size
    side = min(w, h)
    if w != h:  # 居中裁成正方形
        left = (w - side) // 2
        top = (h - side) // 2
        im = im.crop((left, top, left + side, top + side))

    # 存档高清版（商店/备份用）
    im.resize((1024, 1024), Image.LANCZOS).save(os.path.join(BASE, "ic_launcher_1024.png"))
    im.resize((512, 512), Image.LANCZOS).save(os.path.join(BASE, "ic_launcher_512.png"))

    for dens, px in SIZES.items():
        d = os.path.join(RES, f"mipmap-{dens}")
        os.makedirs(d, exist_ok=True)
        im.resize((px, px), Image.LANCZOS).save(os.path.join(d, "ic_launcher.png"))
        print(f"mipmap-{dens}/ic_launcher.png {px}x{px}")


if __name__ == "__main__":
    main()
