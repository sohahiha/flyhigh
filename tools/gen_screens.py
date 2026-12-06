"""
把 M3E Canvas 匯出的 xiuxian-ui-full.json 轉成 Jetpack Compose 畫面骨架。

    python tools/gen_screens.py [../xiuxian-ui-full.json]

規則（對應《開發步驟》步驟二）：
  - 每個 frame        → ui/screens/generated/<Id>MockScreen.kt 的一個 Composable
  - 每個 group(axis)  → Row（x）／Column（y）
  - 每個 item.kind    → ui/components/Design.kt 的對應元件
  - action.to         → nav.go(route, Transition)；"back" → nav.back()
  - note              → 程式註解
另外產生 DesignRoutes.kt：路由表與 MockScreen(route) 分派函式。
產生的檔案每次都會覆寫，不要手改；要接真資料請在 ui/screens/live/ 另寫畫面。
"""
import json
import os
import re
import sys
from collections import defaultdict

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "..", "xiuxian-ui-full.json")
OUT = os.path.join(ROOT, "app/src/main/java/com/qingyun/wendao/ui/screens/generated")
PKG = "com.qingyun.wendao.ui.screens.generated"
FRAME_W, DESIGN_W = 492, 412

MAIN_TABS = ["洞府", "功法", "儲物袋", "秘境", "宗門"]
TRANSITIONS = {"slide": "Slide", "fade": "Fade", "expand": "Expand", "slideUp": "SlideUp"}


def kstr(s):
    if s is None:
        return "null"
    s = str(s).replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$").replace("\n", "\\n")
    return f'"{s}"'


def comment(note, indent):
    if not note:
        return ""
    lines = re.findall(r".{1,60}", note.replace("*/", "* /"))
    return "".join(f"{indent}// {l}\n" for l in lines)


def camel(fid):
    return fid[0].upper() + fid[1:]


def nav_call(act):
    if not act:
        return None
    to = act.get("to")
    if to == "back":
        return "nav.back()"
    t = TRANSITIONS.get(act.get("transition"), "Slide")
    return f'nav.go({kstr(to)}, Transition.{t})'


class Frame:
    def __init__(self, f):
        self.f = f
        self.id = f["id"]
        self.groups = []
        self.state = []      # 狀態變數宣告
        self.top = None
        self.bottom = None
        self.fab = None
        self.targets = set()

    @property
    def dialog(self):
        return self.f.get("bg") == "surfaceContainerHighest"

    def var(self, item, kind, init):
        name = "s" + re.sub(r"\W", "_", item["id"])
        self.state.append(f"    var {name} by rememberSaveable {{ mutableStateOf({init}) }}")
        return name

    def click(self, act):
        c = nav_call(act)
        if act and act.get("to") not in (None, "back"):
            self.targets.add(act["to"])
        return c

    def item(self, it, mod="Modifier"):
        k = it["kind"]
        lab, ic = it.get("label") or "", it.get("icon")
        sup = it.get("supporting")
        act = self.click(it.get("action"))
        on = f"{{ {act} }}" if act else "null"
        if k == "card":
            h = it.get("size2") or 0
            return f"DCard({kstr(lab)}, {kstr(sup)}, {kstr(ic)}, modifier = {mod}, minHeight = {h}.dp, onClick = {on})"
        if k == "text":
            return f"DText({kstr(lab)}, size = {it.get('size', 14)}, bold = {str(bool(it.get('bold'))).lower()})"
        if k == "linearProgress":
            v = (it.get("value") or 0) / 100
            return f"DLinearProgress({v}f, wavy = {str(bool(it.get('wavy'))).lower()}, thickness = {it.get('trackThickness', 8)}.dp)"
        if k == "circularProgress":
            v = (it.get("value") or 0) / 100
            return (f"DCircularProgress({v}f, size = {it.get('size', 200)}.dp, thickness = {it.get('trackThickness', 8)}.dp,"
                    f" wavy = {str(bool(it.get('wavy'))).lower()})")
        if k == "button":
            return f"DButton({kstr(lab)}, {kstr(ic)}, {kstr(it.get('variant'))}, modifier = {mod}) {{ {act or ''} }}"
        if k == "listItem":
            if it.get("switch"):
                v = self.var(it, k, str(bool(it.get("checked"))).lower())
                return (f"DListItem({kstr(lab)}, {kstr(sup)}, {kstr(ic)}, switch = true, checked = {v},"
                        f" onCheckedChange = {{ {v} = it }})")
            return f"DListItem({kstr(lab)}, {kstr(sup)}, {kstr(ic)}, {kstr(it.get('icon2'))}, onClick = {on})"
        if k == "chip":
            v = self.var(it, k, str(bool(it.get("checked"))).lower())
            return f"DChip({kstr(lab)}, {kstr(ic)}, checked = {v}) {{ {v} = !{v} }}"
        if k == "tabs":
            v = self.var(it, k, str(it.get("selected", 0)))
            labels = ", ".join(kstr(t.get("label")) for t in it.get("tabs", []))
            return f"DTabs(listOf({labels}), {v}) {{ {v} = it }}"
        if k == "image":
            s = it.get("size", 200)
            return f"DImage({kstr(lab)}, size = {it.get('size2', s)}.dp, width = {s}.dp)"
        if k == "select":
            v = self.var(it, k, str(it.get("selected", 0)))
            opts = ", ".join(kstr(t.get("label")) for t in it.get("tabs", []))
            return f"DSelect({kstr(lab)}, listOf({opts}), {v}, {kstr(ic)}, {kstr(sup)}) {{ {v} = it }}"
        if k == "checkbox":
            v = self.var(it, k, str(bool(it.get("checked"))).lower())
            return f"DCheckbox({kstr(lab)}, {v}, {{ {v} = it }})"
        if k == "switch":
            v = self.var(it, k, str(bool(it.get("checked"))).lower())
            return f"DSwitch({kstr(lab)}, {v}) {{ {v} = it }}"
        if k == "dialog":
            return f"DDialog({kstr(lab)}, {kstr(sup or '')}, {kstr(ic)}, onConfirm = {{ {act or ''} }})"
        if k == "slider":
            v = self.var(it, k, f"{(it.get('value') or 0) / 100}f")
            return f"DSlider({v}, {{ {v} = it }})"
        if k == "textField":
            v = self.var(it, k, '""')
            return f"DTextField({kstr(lab)}, {v}, {{ {v} = it }}, {kstr(ic)}, {kstr(sup)})"
        if k == "searchBar":
            v = self.var(it, k, '""')
            return f"DSearchBar({kstr(lab)}, {v}) {{ {v} = it }}"
        if k == "toolbar":
            icons = ", ".join(kstr(t.get("icon")) for t in it.get("tabs", []))
            return f"DToolbar(listOf({icons}))"
        if k == "snackbar":
            return f"DSnackbar({kstr(lab)}, {kstr(sup)})"
        if k == "map":
            return f"DMap(height = {it.get('size2', 260)}.dp)"
        if k == "box":
            return f"DBox(height = {it.get('size2', 200)}.dp)"
        if k == "extendedFab":
            return f"DExtendedFab({kstr(lab)}, {kstr(ic)}) {{ {act or ''} }}"
        raise ValueError(f"未支援的元件種類：{k}")

    def special(self, it):
        """topAppBar／bottomNav／extendedFab 放進 Scaffold 的固定位置。"""
        k = it["kind"]
        acts = it.get("actions") or {}
        if k == "topAppBar":
            a1, a2 = self.click(acts.get("icon")), self.click(acts.get("icon2"))
            self.top = (f"DTopAppBar({kstr(it.get('label'))}, {kstr(it.get('icon'))}, {kstr(it.get('icon2'))}, "
                        f"onNav = {('{ ' + a1 + ' }') if a1 else 'null'}, onAction = {('{ ' + a2 + ' }') if a2 else 'null'})")
            return True
        if k == "bottomNav":
            labels = [t.get("label") for t in it.get("tabs", [])]
            tabs = "MainTabs" if labels == MAIN_TABS else "listOf(" + ", ".join(
                f"NavTab({kstr(t.get('icon'))}, {kstr(t.get('label'))})" for t in it["tabs"]) + ")"
            branches = []
            for key, a in sorted(acts.items()):
                i = key.split(":")[1]
                self.targets.add(a["to"])
                branches.append(f"{i} -> nav.tab({kstr(a['to'])})")
            self.bottom = f"DBottomNav({tabs}, {it.get('selected', 0)}) {{ when (it) {{ {'; '.join(branches)} }} }}"
            return True
        if k == "extendedFab":
            self.fab = self.item(it)
            return True
        return False

    def body(self):
        out = []
        center_frame = self.f.get("place") == "center"
        for g in self.groups:
            items = [it for it in g["items"] if not self.special(it)]
            if not items:
                continue
            for it in items:
                out.append(comment(it.get("note"), "        ").rstrip("\n"))
            off = g["x"] - self.f["x"]
            if g["axis"] == "x" and len(items) > 1:
                if all(i["kind"] == "chip" for i in items):
                    inner = "\n".join(f"            {self.item(i)}" for i in items)
                    out.append(f"        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {{\n{inner}\n        }}")
                else:
                    inner = "\n".join(
                        f"            Box(Modifier.weight({i.get('size') or 1}f)) {{ {self.item(i, 'Modifier.fillMaxWidth()')} }}"
                        for i in items)
                    out.append(f"        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {{\n{inner}\n        }}")
            elif g["axis"] == "y" and len(items) > 1:
                inner = "\n".join(f"            {self.item(i, 'Modifier.fillMaxWidth()')}" for i in items)
                out.append(f"        Column {{\n{inner}\n        }}")
            else:
                it = items[0]
                size = it.get("size")
                centered = center_frame or (size and off > 24 and abs(off + size / 2 - DESIGN_W / 2) < 30) \
                    or it["kind"] in ("toolbar", "circularProgress")
                full = "Modifier.fillMaxWidth()" if (size or 0) >= 300 or it["kind"] in ("card",) else "Modifier"
                code = self.item(it, full)
                if centered:
                    out.append(f"        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {{ {code} }}")
                else:
                    out.append(f"        {code}")
        return "\n".join(l for l in out if l)

    def render(self):
        body = self.body()
        f = self.f
        doc = comment(f.get("note"), "")
        lines = [f"/** 「{f['name']}」設計稿畫面（假資料）。 */", doc.rstrip("\n"),
                 "@Composable", f"fun {camel(self.id)}MockScreen(nav: Nav) {{"]
        lines += self.state
        if self.dialog:
            lines += ["    DialogScreen {", body.replace("\n        ", "\n            ").replace("        ", "        ", 1), "    }"]
        else:
            args = []
            if self.top:
                args.append(f"        topBar = {{ {self.top} }},")
            if self.bottom:
                args.append(f"        bottomBar = {{ {self.bottom} }},")
            if self.fab:
                args.append(f"        fab = {{ {self.fab} }},")
            if f.get("place") == "center":
                args.append("        centered = true,")
            lines += ["    ScreenScaffold(", *args, "    ) {", body, "    }"]
        lines.append("}")
        return "\n".join(l for l in lines if l != "")


HEADER = f"""// 由 tools/gen_screens.py 從 xiuxian-ui-full.json 自動產生，請勿手改。
@file:Suppress("UNUSED_VARIABLE", "UnusedImport")

package {PKG}

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qingyun.wendao.ui.components.*
import com.qingyun.wendao.ui.navigation.Nav
import com.qingyun.wendao.ui.navigation.Transition

"""


def main():
    data = json.load(open(SRC, encoding="utf-8"))
    frames = {f["id"]: Frame(f) for f in data["frames"]}
    orphans = []
    for g in data["groups"]:
        # 同一欄中、位置在 group 上方最近的 frame；長捲動畫面（如「更多玩法」）會超出一格高度
        column = [fr for fr in frames.values() if fr.f["x"] <= g["x"] < fr.f["x"] + FRAME_W and fr.f["y"] <= g["y"]]
        owner = max(column, key=lambda fr: fr.f["y"], default=None)
        if owner:
            owner.groups.append(g)
        else:
            orphans.append(g["id"])
    os.makedirs(OUT, exist_ok=True)
    for name in os.listdir(OUT):
        if name.endswith(".kt"):
            os.remove(os.path.join(OUT, name))

    all_targets = set()
    for fr in frames.values():
        fr.groups.sort(key=lambda g: (g["y"], g["x"]))
        code = fr.render()
        all_targets |= fr.targets
        with open(os.path.join(OUT, f"{camel(fr.id)}MockScreen.kt"), "w", encoding="utf-8", newline="\n") as fh:
            fh.write(HEADER + code + "\n")

    routes = ",\n".join(
        f"    RouteInfo({kstr(fr.id)}, {kstr(fr.f['name'])}, {kstr(fr.f.get('note', ''))})" for fr in frames.values())
    cases = "\n".join(f"        {kstr(fr.id)} -> {camel(fr.id)}MockScreen(nav)" for fr in frames.values())
    with open(os.path.join(OUT, "DesignRoutes.kt"), "w", encoding="utf-8", newline="\n") as fh:
        fh.write(HEADER + f"""data class RouteInfo(val id: String, val name: String, val note: String)

/** 設計稿的全部 {len(frames)} 個畫面。 */
val DesignRoutes = listOf(
{routes},
)

/** 依路由顯示設計稿畫面（假資料版）。 */
@Composable
fun MockScreen(route: String, nav: Nav) {{
    when (route) {{
{cases}
        else -> ScreenScaffold(topBar = {{ DTopAppBar("找不到畫面", "arrow_back", onNav = {{ nav.back() }}) }}) {{ DText(route) }}
    }}
}}
""")

    missing = sorted(t for t in all_targets if t not in frames)
    unreachable = sorted(set(frames) - all_targets - {"home"})
    print(f"產生 {len(frames)} 個畫面 → {OUT}")
    if orphans:
        print("不屬於任何 frame 的 group：", ", ".join(orphans))
    if missing:
        print("action 指向不存在的畫面：", ", ".join(missing))
    print("沒有任何按鈕連到的畫面：", ", ".join(unreachable) or "（無）")

    # 收集所有圖示名稱，給字型子集化使用
    icons = set()

    def walk(o):
        if isinstance(o, dict):
            for k, v in o.items():
                if k in ("icon", "icon2") and isinstance(v, str):
                    icons.add(v)
                walk(v)
        elif isinstance(o, list):
            for v in o:
                walk(v)
    walk(data)
    with open(os.path.join(ROOT, "tools", "design_icons.txt"), "w", encoding="utf-8") as fh:
        fh.write("\n".join(sorted(icons)) + "\n")


if __name__ == "__main__":
    main()
