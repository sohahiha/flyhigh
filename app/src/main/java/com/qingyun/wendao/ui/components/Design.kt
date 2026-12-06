package com.qingyun.wendao.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingyun.wendao.ui.theme.SymbolsFont

/*
 * 設計稿元件庫：xiuxian-ui-full.json 的每個 item.kind 對應這裡的一個 Composable。
 * 轉換腳本（tools/gen_screens.py）產生的畫面只會呼叫這些函式，
 * 手寫的「真資料」畫面也共用它們，確保兩邊外觀一致。
 */

/** 以 Material Symbols 連字顯示圖示，名稱直接沿用設計稿（例如 "self_improvement"）。 */
@Composable
fun SymbolIcon(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
) {
    val fontSize = with(LocalDensity.current) { size.toSp() }
    Text(
        text = name,
        modifier = modifier,
        color = tint,
        fontFamily = SymbolsFont,
        fontSize = fontSize,
        lineHeight = fontSize,
        maxLines = 1,
    )
}

// ---- topAppBar -------------------------------------------------------------

@Composable
fun DTopAppBar(
    title: String,
    navIcon: String? = null,
    actionIcon: String? = null,
    onNav: (() -> Unit)? = null,
    onAction: (() -> Unit)? = null,
) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (navIcon != null) IconButton(onClick = { onNav?.invoke() }) { SymbolIcon(navIcon) }
        },
        actions = {
            if (actionIcon != null) IconButton(onClick = { onAction?.invoke() }) { SymbolIcon(actionIcon) }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )
}

// ---- card ------------------------------------------------------------------

@Composable
fun DCard(
    title: String,
    supporting: String? = null,
    icon: String? = null,
    modifier: Modifier = Modifier,
    minHeight: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable (() -> Unit)? = null,
) {
    val inner: @Composable () -> Unit = {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .then(if (minHeight > 0.dp) Modifier.height(minHeight - 32.dp) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) { SymbolIcon(icon, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (!supporting.isNullOrEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        supporting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                content?.invoke()
            }
        }
    }
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    if (onClick != null) Card(onClick = onClick, modifier = modifier.fillMaxWidth(), colors = colors) { inner() }
    else Card(modifier = modifier.fillMaxWidth(), colors = colors) { inner() }
}

// ---- text ------------------------------------------------------------------

@Composable
fun DText(text: String, size: Int = 14, bold: Boolean = false, modifier: Modifier = Modifier, center: Boolean = false) {
    Text(
        text,
        modifier = modifier,
        fontSize = size.sp,
        lineHeight = (size * 1.4f).sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = if (center) TextAlign.Center else null,
        color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// ---- progress --------------------------------------------------------------

@Composable
fun DLinearProgress(value: Float, wavy: Boolean = false, thickness: Dp = 8.dp, modifier: Modifier = Modifier) {
    val v = value.coerceIn(0f, 1f)
    if (wavy) {
        LinearWavyProgressIndicator(progress = { v }, modifier = modifier.fillMaxWidth())
    } else {
        LinearProgressIndicator(
            progress = { v },
            modifier = modifier
                .fillMaxWidth()
                .height(thickness),
        )
    }
}

@Composable
fun DCircularProgress(
    value: Float,
    size: Dp = 200.dp,
    thickness: Dp = 16.dp,
    wavy: Boolean = true,
    modifier: Modifier = Modifier,
    center: @Composable (() -> Unit)? = null,
) {
    val v = value.coerceIn(0f, 1f)
    val px = with(LocalDensity.current) { thickness.toPx() }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        if (wavy) {
            CircularWavyProgressIndicator(
                progress = { v },
                modifier = Modifier.size(size),
                stroke = Stroke(width = px, cap = StrokeCap.Round),
                trackStroke = Stroke(width = px, cap = StrokeCap.Round),
                // 粗線條時拉長波長，避免波紋擠成一顆顆圓點
                wavelength = (thickness * 3).coerceAtLeast(24.dp),
            )
        } else {
            CircularProgressIndicator(progress = { v }, modifier = Modifier.size(size), strokeWidth = thickness)
        }
        center?.invoke()
    }
}

// ---- button ----------------------------------------------------------------

@Composable
fun DButton(
    label: String,
    icon: String? = null,
    variant: String = "filled",
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    val content: @Composable () -> Unit = {
        if (icon != null) {
            SymbolIcon(icon, size = 18.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, maxLines = 1)
    }
    val m = modifier.height(48.dp)
    when (variant) {
        "tonal" -> FilledTonalButton(onClick, m, enabled = enabled) { content() }
        "outlined" -> OutlinedButton(onClick, m, enabled = enabled) { content() }
        "text" -> TextButton(onClick, m, enabled = enabled) { content() }
        else -> Button(onClick, m, enabled = enabled) { content() }
    }
}

// ---- listItem --------------------------------------------------------------

@Composable
fun DListItem(
    headline: String,
    supporting: String? = null,
    icon: String? = null,
    trailingIcon: String? = null,
    switch: Boolean = false,
    checked: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    trailingText: String? = null,
    onClick: (() -> Unit)? = null,
) {
    ListItem(
        headlineContent = { Text(headline) },
        supportingContent = supporting?.takeIf { it.isNotEmpty() }?.let { { Text(it) } },
        leadingContent = icon?.let { { SymbolIcon(it, tint = MaterialTheme.colorScheme.primary) } },
        trailingContent = when {
            switch -> { { Switch(checked = checked, onCheckedChange = onCheckedChange) } }
            trailingText != null -> { { Text(trailingText, style = MaterialTheme.typography.labelLarge) } }
            trailingIcon != null -> { { SymbolIcon(trailingIcon) } }
            else -> null
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    )
}

// ---- chip ------------------------------------------------------------------

@Composable
fun DChip(label: String, icon: String? = null, checked: Boolean = false, onClick: () -> Unit = {}) {
    FilterChip(
        selected = checked,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = icon?.let { { SymbolIcon(it, size = 18.dp) } },
    )
}

// ---- tabs ------------------------------------------------------------------

@Composable
fun DTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val tabs: @Composable () -> Unit = {
        labels.forEachIndexed { i, l ->
            Tab(selected = i == selected, onClick = { onSelect(i) }, text = { Text(l, maxLines = 1) })
        }
    }
    if (labels.size > 4) {
        PrimaryScrollableTabRow(selectedTabIndex = selected, edgePadding = 0.dp) { tabs() }
    } else {
        PrimaryTabRow(selectedTabIndex = selected) { tabs() }
    }
}

// ---- image（美術資源尚未到位前的佔位圖）-------------------------------------

@Composable
fun DImage(label: String, size: Dp = 200.dp, width: Dp = size, icon: String = "image", modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .width(width)
            .height(size)
            .clip(MaterialTheme.shapes.large)
            .background(Brush.verticalGradient(listOf(c.primaryContainer, c.tertiaryContainer))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SymbolIcon(icon, size = 40.dp, tint = c.onPrimaryContainer)
            Text(label, color = c.onPrimaryContainer, style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ---- select ----------------------------------------------------------------

@Composable
fun DSelect(
    label: String,
    options: List<String>,
    selected: Int,
    icon: String? = null,
    supporting: String? = null,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = options.getOrElse(selected) { "" },
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = icon?.let { { SymbolIcon(it) } },
            trailingIcon = { SymbolIcon(if (expanded) "arrow_drop_up" else "arrow_drop_down") },
            supportingText = supporting?.let { { Text(it) } },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { i, o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { onSelect(i); expanded = false })
            }
        }
    }
}

// ---- bottomNav -------------------------------------------------------------

data class NavTab(val icon: String, val label: String)

val MainTabs = listOf(
    NavTab("temple_buddhist", "洞府"),
    NavTab("menu_book", "功法"),
    NavTab("backpack", "儲物袋"),
    NavTab("landscape", "秘境"),
    NavTab("groups", "宗門"),
)

@Composable
fun DBottomNav(tabs: List<NavTab>, selected: Int, onSelect: (Int) -> Unit) {
    NavigationBar {
        tabs.forEachIndexed { i, t ->
            NavigationBarItem(
                selected = i == selected,
                onClick = { if (i != selected) onSelect(i) },
                icon = { SymbolIcon(t.icon) },
                label = { Text(t.label) },
            )
        }
    }
}

// ---- checkbox / switch -----------------------------------------------------

@Composable
fun DCheckbox(label: String, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChange, enabled = enabled)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun DSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// ---- dialog（覆蓋在畫面上的結果對話框）-------------------------------------

@Composable
fun DDialog(
    title: String,
    supporting: String,
    icon: String? = null,
    confirmLabel: String = "確定",
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
    extra: @Composable (() -> Unit)? = null,
    onConfirm: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
    ) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                SymbolIcon(icon, size = 32.dp, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(16.dp))
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Text(
                supporting,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            extra?.invoke()
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (dismissLabel != null) TextButton(onClick = { onDismiss?.invoke() }) { Text(dismissLabel) }
                TextButton(onClick = onConfirm) { Text(confirmLabel) }
            }
        }
    }
}

// ---- slider / textField / searchBar ----------------------------------------

@Composable
fun DSlider(value: Float, onChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    Slider(value = value, onValueChange = onChange, modifier = modifier.fillMaxWidth())
}

@Composable
fun DTextField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    icon: String? = null,
    supporting: String? = null,
    isError: Boolean = false,
    onIcon: (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        trailingIcon = icon?.let {
            { IconButton(onClick = { onIcon?.invoke() }) { SymbolIcon(it) } }
        },
        supportingText = supporting?.let { { Text(it) } },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun DSearchBar(placeholder: String, value: String, onChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { SymbolIcon("search") },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

// ---- extendedFab / toolbar / snackbar --------------------------------------

@Composable
fun DExtendedFab(label: String, icon: String, onClick: () -> Unit = {}) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = { SymbolIcon(icon) },
        text = { Text(label) },
    )
}

@Composable
fun DToolbar(icons: List<String>, enabled: (Int) -> Boolean = { true }, onClick: (Int) -> Unit = {}) {
    HorizontalFloatingToolbar(expanded = true) {
        icons.forEachIndexed { i, ic ->
            IconButton(onClick = { onClick(i) }, enabled = enabled(i)) { SymbolIcon(ic) }
        }
    }
}

@Composable
fun DSnackbar(text: String, action: String? = null, onAction: () -> Unit = {}) {
    Snackbar(
        action = action?.let { { TextButton(onClick = onAction) { Text(it) } } },
    ) { Text(text) }
}

// ---- map / box（水墨地圖與繪製區的佔位）------------------------------------

@Composable
fun DMap(height: Dp = 260.dp, modifier: Modifier = Modifier, overlay: @Composable (() -> Unit)? = null) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(MaterialTheme.shapes.large)
            .background(c.surfaceContainerHigh),
    ) {
        Canvas(Modifier.matchParentSize()) {
            // 簡單的水墨山形：三層起伏的山稜線
            val ink = listOf(c.outlineVariant, c.outline, c.primary.copy(alpha = 0.5f))
            ink.forEachIndexed { layer, color ->
                val p = Path()
                val baseY = size.height * (0.45f + layer * 0.17f)
                p.moveTo(0f, size.height)
                p.lineTo(0f, baseY)
                var x = 0f
                var up = true
                val step = size.width / (5 + layer * 2)
                while (x < size.width) {
                    val peak = baseY - (if (up) size.height * (0.18f - layer * 0.04f) else 0f)
                    p.quadraticTo(x + step / 2, peak, x + step, baseY)
                    x += step
                    up = !up
                }
                p.lineTo(size.width, size.height)
                p.close()
                drawPath(p, color.copy(alpha = 0.35f + layer * 0.15f))
            }
            drawCircle(c.tertiary, radius = 6.dp.toPx(), center = Offset(size.width * 0.78f, size.height * 0.42f))
        }
        overlay?.invoke()
    }
}

@Composable
fun DBox(height: Dp, modifier: Modifier = Modifier, content: @Composable (() -> Unit)? = null) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) { content?.invoke() }
}

/** 對話框型畫面（突破成功／失敗、新手引導）的半透明遮罩。 */
@Composable
fun DialogScrim(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
            .padding(24.dp)
            .then(Modifier.fillMaxWidth()),
        contentAlignment = Alignment.Center,
    ) { content() }
}
