"""crop.py <src.png> <dst.png> x y w h [pad]  — CSS-pixel rect, screenshots are DPR 2."""
import sys
from PIL import Image

src, dst, x, y, w, h = sys.argv[1], sys.argv[2], *map(int, sys.argv[3:7])
pad = int(sys.argv[7]) if len(sys.argv) > 7 else 8
im = Image.open(src)
s = 2
box = [max(0, int((x - pad) * s)), max(0, int((y - pad) * s)),
       min(im.width, int((x + w + pad) * s)), min(im.height, int((y + h + pad) * s))]
im.crop(box).save(dst, optimize=True)
print(dst, im.crop(box).size)
