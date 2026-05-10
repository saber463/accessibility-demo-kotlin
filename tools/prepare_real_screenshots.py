from __future__ import annotations

from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
SRC_DIR = ROOT / "img"
DST_DIR = ROOT / "assets" / "images"

SPECS = [
    ("9974e5e5235b5f788b9417b6a80b3030.jpg", "feature_启动引导_01.webp"),
    ("1b0b3d3189d3fb18c26fbb7f87344410.jpg", "feature_版本说明_02.webp"),
    ("4e9e739282634342251ef72506f46ef3.jpg", "feature_系统开关_03.webp"),
    ("479454be9f1a856cabe269240de042f3.jpg", "feature_权限状态_04.webp"),
    ("01f6e0a0a0c957e901ee6d3b15c7f1f6.jpg", "feature_快捷入口_05.webp"),
    ("b8597add290ac96e7c7e0cf5c8fa2c5a.jpg", "feature_传感器状态_06.webp"),
    ("b89bb7bc45e0732ece5ee9ee4d70be34.jpg", "feature_闪光震动_07.webp"),
    ("3c719a8f5d6407c58758d77b4457f7f7.jpg", "feature_音量联动_08.webp"),
]

MAX_BYTES = 200 * 1024
TARGET_WIDTH = 640
TARGET_DPI = (96, 96)


def compress_to_webp(src: Path, dst: Path) -> int:
    image = Image.open(src).convert("RGB")
    if image.width > TARGET_WIDTH:
        ratio = TARGET_WIDTH / image.width
        resized = image.resize((TARGET_WIDTH, int(image.height * ratio)), Image.LANCZOS)
    else:
        resized = image.copy()

    for quality in range(82, 42, -4):
        resized.save(dst, format="WEBP", quality=quality, method=6, dpi=TARGET_DPI)
        if dst.stat().st_size <= MAX_BYTES:
            return quality

    resized.save(dst, format="WEBP", quality=40, method=6, dpi=TARGET_DPI)
    return 40


def main() -> int:
    DST_DIR.mkdir(parents=True, exist_ok=True)
    for src_name, dst_name in SPECS:
        src = SRC_DIR / src_name
        dst = DST_DIR / dst_name
        quality = compress_to_webp(src, dst)
        size_kb = dst.stat().st_size / 1024
        print(f"{dst_name}: quality={quality}, size={size_kb:.1f}KB")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
