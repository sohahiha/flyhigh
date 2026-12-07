package com.qingyun.wendao.ui.screens.live

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qingyun.wendao.game.FaceSpec
import com.qingyun.wendao.game.Faces
import com.qingyun.wendao.game.Gender
import com.qingyun.wendao.ui.GameViewModel
import com.qingyun.wendao.ui.components.DButton
import com.qingyun.wendao.ui.components.DChip
import com.qingyun.wendao.ui.components.DTabs
import com.qingyun.wendao.ui.components.DText
import com.qingyun.wendao.ui.components.DTopAppBar
import com.qingyun.wendao.ui.components.ScreenScaffold
import com.qingyun.wendao.ui.components.SymbolIcon
import com.qingyun.wendao.ui.navigation.Nav

/*
 * 容貌：創角時隨機或自訂。目前還沒有分層美術圖，先用參考圖切出的零件縮圖（assets/face）＋文字描述呈現。
 */

private val thumbCache = HashMap<String, ImageBitmap?>()

/** 零件縮圖（assets/face/<code>.webp）。 */
@Composable
fun FacePartImage(code: String?, size: Dp, modifier: Modifier = Modifier, selected: Boolean = false) {
    val ctx = LocalContext.current
    val img = remember(code) {
        code?.let {
            thumbCache.getOrPut(it) {
                runCatching { ctx.assets.open("face/$it.webp").use(BitmapFactory::decodeStream)?.asImageBitmap() }.getOrNull()
            }
        }
    }
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .size(size)
            .clip(MaterialTheme.shapes.medium)
            .background(if (img != null) Color.White else c.surfaceContainerHighest)
            .border(if (selected) 3.dp else 1.dp, if (selected) c.primary else c.outlineVariant, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        if (img != null) Image(img, contentDescription = null, modifier = Modifier.fillMaxSize())
        else SymbolIcon("block", size = size / 3, tint = c.onSurfaceVariant)
    }
}

/** 已選零件的縮圖列；點縮圖可跳到該類別。 */
@Composable
fun FaceStrip(faces: Faces, spec: FaceSpec, onPick: ((String) -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (p in faces.visible(spec)) {
            Column(
                Modifier.width(64.dp).let { m -> onPick?.let { f -> m.clickable { f(p.code) } } ?: m },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FacePartImage(p.code, 64.dp)
                Text(p.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun GenderChips(spec: FaceSpec, onSelect: (Gender) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (g in Gender.entries) DChip(g.label, if (g == Gender.Male) "male" else "female", checked = spec.gender == g) { onSelect(g) }
    }
}

/** 創角畫面裡的「天生容貌」區塊。 */
@Composable
fun FaceSection(vm: GameViewModel, nav: Nav) {
    val d by vm.draft.collectAsStateWithLifecycle()
    val faces = vm.game.faces
    DText("天生容貌", size = 18, bold = true)
    GenderChips(d.face, vm::setFaceGender)
    FaceStrip(faces, d.face)
    DText(faces.describe(d.face))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DButton("隨機容貌", "casino", "tonal", Modifier.weight(1f)) { vm.randomFace() }
        DButton("自訂容貌", "tune", "outlined", Modifier.weight(1f)) { nav.go("face") }
    }
}

/** 自訂容貌：依類別挑零件。 */
@Composable
fun FaceScreen(vm: GameViewModel, nav: Nav, startCategory: String = "B") {
    val d by vm.draft.collectAsStateWithLifecycle()
    val faces = vm.game.faces
    val cats = faces.categories
    var tab by rememberSaveable { mutableIntStateOf(cats.indexOfFirst { it.id == startCategory }.coerceAtLeast(0)) }
    val cat = cats[tab]
    val spec = d.face
    val chosen = faces.selected(spec, cat).map { it.code }
    val active = faces.isActive(spec, cat)
    ScreenScaffold(topBar = { DTopAppBar("自訂容貌", "arrow_back", onNav = { nav.back() }) }) {
        GenderChips(spec, vm::setFaceGender)
        FaceStrip(faces, spec) { code -> faces.categoryOf(code)?.let { c -> tab = cats.indexOf(c) } }
        DText(faces.describe(spec))
        DTabs(cats.map { it.name }, tab) { tab = it }
        DText(
            when {
                !active -> "光頭不需選${cat.name}"
                cat.multi -> "可不選，最多 ${cat.max} 項"
                !cat.required -> "可不選"
                else -> "必選一項"
            },
        )
        FlowRow(
            Modifier.fillMaxWidth().alpha(if (active) 1f else 0.4f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!cat.required) PartTile(null, "無", chosen.isEmpty(), true) { vm.clearFaceCategory(cat.id) }
            for (p in cat.parts) {
                PartTile(p.code, p.name, p.code in chosen, active && faces.allowed(spec, p)) { vm.pickFacePart(p.code) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DButton("隨機此項", "casino", "tonal", Modifier.weight(1f), enabled = active) { vm.rerollFaceCategory(cat.id) }
            DButton("完成", "check", "filled", Modifier.weight(1f)) { nav.back() }
        }
    }
}

@Composable
private fun PartTile(code: String?, name: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(82.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FacePartImage(code, 82.dp, selected = selected)
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}
