"""由 app 的 faces.json 產生 國風Q版角色素材/05_臉譜零件/臉譜資料庫.md。

    python tools/gen_face_doc.py

faces.json 是 app 實際使用的資料；這份 md 是給人看、補內容用的。
在 md 補好新零件後，請同步回 faces.json（並在 crop_face_parts.py 的 CODES 加上代碼、重切縮圖），再重跑本腳本。
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CFG = os.path.join(ROOT, "app", "src", "main", "assets", "config", "faces.json")
OUT = os.path.join(os.path.dirname(ROOT), "國風Q版角色素材", "05_臉譜零件", "臉譜資料庫.md")
THUMB = "../../QingyunWendao/app/src/main/assets/face"
SHEETS = "參考圖"

# 還沒做的類別與空號（給人補內容用）
PENDING_CATEGORIES = [
    ("A", "年齡", "one", ["少年", "青年", "中年", "老年"]),
]
GAPS = {"J": ["J05"], "I": ["I07"]}
SHEET_NAMES = {
    "B": "臉型", "C": "膚色", "D": "眉毛", "E": "眼型", "F": "瞳色", "G": "表情", "H": "鼻子", "I": "嘴唇",
    "J": "鬍子", "K": "額間印記", "L": "臉部特徵", "M": "髮型", "N": "髮色", "O": "髮飾頭冠", "P": "耳朵",
    "Q": "面具遮面", "R": "氣息特效",
}
NOTES = {
    "G": "表情本身包含眼神和嘴型，選了 G 之後 E、I 只當補充。",
    "J": "女性固定為 J01 無鬚。",
    "M": "髮型提示詞裡的 `[color]` 會換成 N 的髮色。M12、M13 是光頭，選了之後不用選髮色，多數髮飾也不能戴。",
    "N": "光頭時不顯示，但會保留，換回有頭髮的髮型時沿用。",
    "O": "O01–O10、O13 戴在頭髮上，光頭不能選；O11 斗笠、O12 帷帽、O14 小彎角可以。",
    "Q": "Q01、Q02、Q05 會遮住部分五官，搭配時表情與眼型盡量選簡單的。",
}


def kind_label(c):
    if c["kind"] == "one":
        return "必選一項"
    if c["kind"] == "multi":
        return f"可不選，最多 {c.get('max', 1)} 項"
    return "可不選"


def chance_label(c):
    if c["kind"] == "one":
        return "必定"
    if c["kind"] == "multi":
        return f"每項 {round(c.get('chance', 1) * 100)}%"
    return f"{round(c.get('chance', 1) * 100)}%"


def limits(p):
    out = []
    if p.get("maleOnly"):
        out.append("限男性")
    if p.get("bald"):
        out.append("光頭")
    if p.get("needsHair"):
        out.append("需有頭髮")
    w, fw = p.get("weight", 10), p.get("femaleWeight", p.get("weight", 10))
    if w == 0 and (fw == 0 or p.get("maleOnly")):
        out.append("只能自訂")
    return "、".join(out)


def weight(p):
    w = p.get("weight", 10)
    if p.get("maleOnly"):
        return f"{w} / –"
    return f"{w} / {p.get('femaleWeight', w)}"


def main():
    cfg = json.load(open(CFG, encoding="utf-8"))
    cats = cfg["categories"]
    total = sum(len(c["parts"]) for c in cats)
    L = []
    w = L.append
    w("# 臉譜零件資料庫")
    w("")
    w("角色外觀拆成零件，每個零件一個代碼，像積木一樣組合。app 創角時的「天生容貌」就是用這份資料隨機或自訂。")
    w("")
    w("- **資料來源**：app 使用 `QingyunWendao/app/src/main/assets/config/faces.json`；本檔由 `QingyunWendao/tools/gen_face_doc.py` 產生。")
    w("- **縮圖**：`QingyunWendao/app/src/main/assets/face/<代碼>.webp`，由 `tools/crop_face_parts.py` 從 `參考圖/` 切出。")
    w("- **補內容**：直接在本檔填空白列或新增列，之後同步回 faces.json、重切縮圖、再重新產生本檔。")
    w("")
    w("## 欄位說明")
    w("")
    w("| 欄位 | 說明 |")
    w("|---|---|")
    w("| 代碼 | 類別字母＋兩位數，例如 B03。存檔只記代碼，代碼一旦使用就不要改。 |")
    w("| 中文名 | 遊戲內顯示的名稱，也用在容貌描述（例如「瓜子臉、劍眉、鳳眼」）。 |")
    w("| 英文提示詞 | 生成圖片用，套進 `03_提示詞/00_畫風模板_通用.md` 的【角色描述】。 |")
    w("| 權重 男/女 | 隨機時被抽到的相對機率，預設 10；0 表示只能自訂、不會隨機出現。 |")
    w("| 限制 | 限男性、需有頭髮（光頭不能選）、光頭、只能自訂。 |")
    w("")
    w("## 類別總覽")
    w("")
    w(f"目前共 {len(cats)} 類、{total} 個零件。")
    w("")
    w("| 代碼 | 類別 | 選法 | 隨機出現率 | 參考圖 | 數量 |")
    w("|---|---|---|---|---|---|")
    for cid, name, kind, items in PENDING_CATEGORIES:
        w(f"| {cid} | {name} | 必選一項 | 必定 | （待補） | 0 |")
    for c in cats:
        sheet = f"{c['id']}_{SHEET_NAMES.get(c['id'], c['name'])}.webp"
        w(f"| {c['id']} | {c['name']} | {kind_label(c)} | {chance_label(c)} | [{sheet}]({SHEETS}/{sheet}) | {len(c['parts'])} |")
    w("")
    w("組合範例（魔修）：`B03 C01 D01 E03 F06 G06 H03 I02 J01 M03 N01 O03 K04`")
    w("")
    w("---")
    for cid, name, kind, items in PENDING_CATEGORIES:
        w("")
        w(f"## {cid} {name}（待補）")
        w("")
        w("還沒有參考圖。名稱先照 `04_未來計畫/臉譜資料庫規劃.md`，其他欄位待填。")
        w("")
        w("| 代碼 | 縮圖 | 中文名 | 英文提示詞 | 權重 男/女 | 限制 |")
        w("|---|---|---|---|---|---|")
        for i, n in enumerate(items, 1):
            w(f"| {cid}{i:02} |  | {n} |  |  |  |")
    for c in cats:
        w("")
        w(f"## {c['id']} {c['name']}（{kind_label(c)}）")
        w("")
        if c["id"] in NOTES:
            w(NOTES[c["id"]])
            w("")
        w("| 代碼 | 縮圖 | 中文名 | 英文提示詞 | 權重 男/女 | 限制 |")
        w("|---|---|---|---|---|---|")
        rows = [(p["code"], p) for p in c["parts"]] + [(g, None) for g in GAPS.get(c["id"], [])]
        for code, p in sorted(rows, key=lambda r: r[0]):
            if p is None:
                w(f"| {code} |  | （空號，待補） |  |  |  |")
            else:
                img = f'<img src="{THUMB}/{code}.webp" width="56">'
                w(f"| {code} | {img} | {p['name']} | {p['prompt']} | {weight(p)} | {limits(p)} |")
    w("")
    w("---")
    w("")
    w("## 待補清單")
    w("")
    w("- [ ] **A 年齡**：參考圖與零件都還沒做。")
    w("- [ ] **I07**：嘴唇的參考圖上兩格都標成 I07，目前暫定為 I05 露單虎牙、I06 尖牙，I07 空號。")
    w("- [ ] **J05**：鬍子的參考圖沒有 J05，目前空號。")
    w("- [ ] 門派服裝等其他類別（見 `04_未來計畫/臉譜資料庫規劃.md`）。")
    w("")
    w("## 新增零件的步驟")
    w("")
    w("1. 參考圖放進 `參考圖/`，檔名為 `<類別字母>_<類別名>.webp`，零件由左到右、由上到下排列。")
    w("2. 在本檔對應的表格補上代碼、中文名、英文提示詞、權重和限制。")
    w("3. 同步回 app：把新零件加進 faces.json，在 `crop_face_parts.py` 的 CODES 補上代碼並重跑，最後重跑 `gen_face_doc.py`。")
    w("")
    with open(OUT, "w", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join(L))
    print(OUT, total)


if __name__ == "__main__":
    main()
