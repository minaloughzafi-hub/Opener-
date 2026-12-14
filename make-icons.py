"""يولّد icon.png (إذا لم يوجد) ثم أيقونات أندرويد داخل مجلد android/."""
import os, shutil
from PIL import Image, ImageDraw

def draw_icon(s=512):
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([0, 0, s - 1, s - 1], radius=int(s * .22), fill="#4f46e5")
    # مجلد
    d.rounded_rectangle([s * .16, s * .27, s * .46, s * .38], radius=int(s * .03), fill="#fbbf24")
    d.rounded_rectangle([s * .16, s * .33, s * .84, s * .76], radius=int(s * .05), fill="#fcd34d")
    # سحّاب
    x = s * .5
    for i in range(7):
        y = s * (.33 + i * .06)
        d.rectangle([x - s * .03 + (s * .02 if i % 2 else 0), y, x + s * .01 + (s * .02 if i % 2 else 0), y + s * .035], fill="#92400e")
    d.rounded_rectangle([x - s * .05, s * .62, x + s * .05, s * .72], radius=int(s * .02), fill="#92400e")
    return img

if not os.path.exists("icon.png"):
    draw_icon().save("icon.png")

res = "android/app/src/main/res"
if os.path.isdir(res):
    src = Image.open("icon.png").convert("RGBA")
    for folder, px in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
        out = f"{res}/mipmap-{folder}"
        os.makedirs(out, exist_ok=True)
        ic = src.resize((px, px), Image.LANCZOS)
        for name in ("ic_launcher.png", "ic_launcher_round.png", "ic_launcher_foreground.png"):
            ic.save(f"{out}/{name}")
    shutil.rmtree(f"{res}/mipmap-anydpi-v26", ignore_errors=True)
    print("android icons written")
