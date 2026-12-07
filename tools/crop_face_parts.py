"""從臉譜參考圖切出每個零件的縮圖：連通元件找頭像，彩色小元件（特效、耳環）併入最近的頭像，灰黑小元件（文字）丟掉。"""
import sys, glob, os
from collections import deque
import numpy as np
from PIL import Image

src, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
CODES = {
 'B': [f'B{i:02}' for i in range(1, 9)],
 'C': [f'C{i:02}' for i in range(1, 10)],
 'D': [f'D{i:02}' for i in range(1, 11)],
 'E': [f'E{i:02}' for i in range(1, 13)],
 'F': [f'F{i:02}' for i in range(1, 15)],
 'G': [f'G{i:02}' for i in range(1, 17)],
 'H': [f'H{i:02}' for i in range(1, 8)],
 'I': ['I01', 'I02', 'I03', 'I04', 'I05', 'I06', 'I08', 'I09'],
 'J': ['J01', 'J02', 'J03', 'J04', 'J06', 'J07', 'J08', 'J09'],
 'K': [f'K{i:02}' for i in range(1, 9)],
 'L': [f'L{i:02}' for i in range(1, 14)],
 'M': [f'M{i:02}' for i in range(1, 16)],
 'N': [f'N{i:02}' for i in range(1, 12)],
 'O': [f'O{i:02}' for i in range(1, 15)],
 'P': [f'P{i:02}' for i in range(1, 7)],
 'Q': [f'Q{i:02}' for i in range(1, 6)],
 'R': [f'R{i:02}' for i in range(1, 9)],
}
S = 2  # 半解析度做連通元件

def components(mask):
    h, w = mask.shape
    lab = np.zeros((h, w), np.int32)
    comps = []
    n = 0
    ys, xs = np.nonzero(mask)
    for y0, x0 in zip(ys, xs):
        if lab[y0, x0]:
            continue
        n += 1
        q = deque([(y0, x0)]); lab[y0, x0] = n
        pts = []
        while q:
            y, x = q.popleft(); pts.append((y, x))
            for dy in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    yy, xx = y + dy, x + dx
                    if 0 <= yy < h and 0 <= xx < w and mask[yy, xx] and not lab[yy, xx]:
                        lab[yy, xx] = n; q.append((yy, xx))
        p = np.array(pts)
        comps.append(dict(id=n, area=len(p), y0=p[:, 0].min(), y1=p[:, 0].max(), x0=p[:, 1].min(), x1=p[:, 1].max()))
    return lab, comps

def overlap(a, b, pad=0):
    return not (a['x1'] + pad < b['x0'] or b['x1'] + pad < a['x0'] or a['y1'] + pad < b['y0'] or b['y1'] + pad < a['y0'])

for letter, codes in CODES.items():
    f = glob.glob(os.path.join(src, letter + '_*.webp'))[0]
    im = Image.open(f).convert('RGB')
    full = np.asarray(im).astype(int)
    a = full[::S, ::S]
    mask = a.min(axis=2) < 232
    lab, comps = components(mask)
    sat = a.max(axis=2) - a.min(axis=2)
    big = [dict(c) for c in comps if c['area'] > 1500 and (c['y1'] - c['y0']) > 40]
    # 互相重疊的大元件（光環、火焰）併成同一顆頭
    merged = True
    while merged:
        merged = False
        for i in range(len(big)):
            for j in range(i + 1, len(big)):
                if overlap(big[i], big[j]):
                    b = big.pop(j); a_ = big[i]
                    for k, fn in (('x0', min), ('y0', min), ('x1', max), ('y1', max)):
                        a_[k] = fn(a_[k], b[k])
                    merged = True; break
            if merged: break
    # 彩色小元件（特效、耳環、花瓣）併入最近的頭
    textmask = np.zeros(lab.shape, bool)
    for c in comps:
        if c['area'] > 1500 and (c['y1'] - c['y0']) > 40:
            continue
        m = lab == c['id']
        if sat[m].mean() < 40:
            textmask |= m  # 文字
            continue
        cy, cx = (c['y0'] + c['y1']) / 2, (c['x0'] + c['x1']) / 2
        best = min(big, key=lambda b: max(0, b['x0'] - cx, cx - b['x1']) + max(0, b['y0'] - cy, cy - b['y1']))
        dist = max(0, best['x0'] - cx, cx - best['x1']) + max(0, best['y0'] - cy, cy - best['y1'])
        if dist < 40:
            for k, fn in (('x0', min), ('y0', min), ('x1', max), ('y1', max)):
                best[k] = fn(best[k], c[k])
    # 依列、再依欄排序
    big.sort(key=lambda b: (b['y0'] + b['y1']) / 2)
    rows, cur = [], []
    for b in big:
        if cur and (b['y0'] + b['y1']) / 2 - (cur[-1]['y0'] + cur[-1]['y1']) / 2 > 40:
            rows.append(cur); cur = []
        cur.append(b)
    rows.append(cur)
    heads = [b for r in rows for b in sorted(r, key=lambda b: b['x0'])]
    status = 'OK' if len(heads) == len(codes) else 'MISMATCH'
    print(letter, len(heads), len(codes), status)
    if status != 'OK':
        for b in heads: print('   ', {k: b[k] * S for k in ('x0', 'y0', 'x1', 'y1')})
        continue
    tm = np.kron(textmask, np.ones((S, S), bool))[:full.shape[0], :full.shape[1]]
    tm = tm | np.roll(tm, 1, 0) | np.roll(tm, -1, 0) | np.roll(tm, 1, 1) | np.roll(tm, -1, 1)
    clean = full.copy().astype(np.uint8); clean[tm] = 255
    for code, b in zip(codes, heads):
        x0, y0, x1, y1 = b['x0'] * S, b['y0'] * S, b['x1'] * S + S, b['y1'] * S + S
        side = max(x1 - x0, y1 - y0) + 12
        cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
        box = (int(cx - side / 2), int(cy - side / 2), int(cx + side / 2), int(cy + side / 2))
        keep = np.full(clean.shape, 255, np.uint8)
        keep[y0 - 3:y1 + 3, x0 - 3:x1 + 3] = clean[y0 - 3:y1 + 3, x0 - 3:x1 + 3]
        tile = Image.new('RGB', (side, side), (255, 255, 255))
        tile.paste(Image.fromarray(keep).crop(box), (0, 0))
        tile.resize((160, 160), Image.LANCZOS).save(os.path.join(out, code + '.webp'), quality=90, method=6)
