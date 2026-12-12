#!/usr/bin/env python3
"""Rasterise the FreeLLMAPI launcher icons for every density."""
import os
import shutil
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RSVG = sys.argv[1] if len(sys.argv) > 1 else "rsvg-convert"

# density name -> legacy launcher icon size (48dp) / adaptive foreground (108dp)
DENSITIES = {
    "mdpi": (48, 108),
    "hdpi": (72, 162),
    "xhdpi": (96, 216),
    "xxhdpi": (144, 324),
    "xxxhdpi": (192, 432),
}

ICON = os.path.join(ROOT, "icons", "icon.svg")
ROUND = os.path.join(ROOT, "icons", "icon_round.svg")
FG = os.path.join(ROOT, "icons", "icon_foreground.svg")


def render(svg, size, dest):
    subprocess.run(
        [RSVG, "-w", str(size), "-h", str(size), "-o", dest, svg],
        check=True,
    )


def main():
    for density, (legacy, adaptive) in DENSITIES.items():
        folder = os.path.join(ROOT, "res", f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        render(ICON, legacy, os.path.join(folder, "ic_launcher.png"))
        render(ROUND, legacy, os.path.join(folder, "ic_launcher_round.png"))
        render(FG, adaptive, os.path.join(folder, "ic_launcher_foreground.png"))
        print(f"  {density}: {legacy}px legacy, {adaptive}px foreground")

    # 512px master for the GitHub release / store listing
    assets = os.path.join(ROOT, "store")
    os.makedirs(assets, exist_ok=True)
    render(ICON, 512, os.path.join(assets, "icon-512.png"))
    print("  store/icon-512.png")


if __name__ == "__main__":
    main()
