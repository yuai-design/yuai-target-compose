package design.yuai.target.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import design.yuai.source.TreeSnapshot
import design.yuai.source.YuaiHost
import design.yuai.source.YuaiNode
import design.yuai.source.change
import design.yuai.source.click
import design.yuai.source.input

/**
 * Declarative Android Jetpack Compose output driver for Yuai.
 * Renders a {@link YuaiHost}'s live {@link TreeSnapshot} using Material 3 components
 * and optional host-registered custom {@link ComposeWidgetRenderer}s.
 */
@Composable
fun YuaiRootView(
    host: YuaiHost,
    modifier: Modifier = Modifier,
    widgets: Map<String, ComposeWidgetRenderer> = emptyMap(),
) {
    val snapshot by rememberYuaiSnapshot(host)
    Column(
        modifier = modifier,
    ) {
        snapshot.nodes.forEach { node ->
            key(node.id) {
                YuaiNodeView(host = host, snapshot = snapshot, node = node, widgets = widgets)
            }
        }
    }
}

@Composable
private fun YuaiNodeView(
    host: YuaiHost,
    snapshot: TreeSnapshot,
    node: YuaiNode,
    widgets: Map<String, ComposeWidgetRenderer>,
) {
    if (node.isText) {
        Text(text = node.text ?: "")
        return
    }

    val tag = node.tag ?: "Box"
    val style = snapshot.resolveStyles(node)
    val attrs = node.attrs

    // Dispatch to host-registered custom @Composable widgets first (e.g. TopAppBar, BottomSheet)
    widgets[tag]?.let { customRenderer ->
        customRenderer(host, node, style)
        return
    }

    val baseModifier = applyYuaiStyles(Modifier, style, attrs).let { mod ->
        if (node.hasEvent("click") && tag != "Button" && tag != "Checkbox" && tag != "Toggle") {
            mod.clickable { host.click(node.id) }
        } else {
            mod
        }
    }

    when (tag) {
        "Heading", "h1", "h2", "h3" -> {
            val fontSize = parseSp(style["font-size"])
            val fontWeight = parseFontWeight(style["font-weight"])
            val color = parseColor(style["color"]) ?: Color.Unspecified
            Text(
                text = node.inlineText(),
                color = color,
                fontSize = fontSize ?: androidx.compose.ui.unit.TextUnit.Unspecified,
                fontWeight = fontWeight,
                modifier = baseModifier.semantics { heading() },
            )
        }

        "Text", "BasicText", "p", "Span", "span", "Code", "code" -> {
            val decTokens = style["text-decoration"]?.lowercase()?.split(Regex("\\s+")) ?: emptyList()
            val textDec = when {
                "underline" in decTokens && "line-through" in decTokens ->
                    TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                "underline" in decTokens -> TextDecoration.Underline
                "line-through" in decTokens -> TextDecoration.LineThrough
                else -> TextDecoration.None
            }
            val fontWeight = when (style["font-weight"]?.lowercase()) {
                "100", "thin" -> FontWeight.Thin
                "200", "extralight" -> FontWeight.ExtraLight
                "300", "light" -> FontWeight.Light
                "500", "medium" -> FontWeight.Medium
                "600", "semibold" -> FontWeight.SemiBold
                "700", "bold" -> FontWeight.Bold
                "800", "extrabold" -> FontWeight.ExtraBold
                "900", "black" -> FontWeight.Black
                else -> FontWeight.Normal
            }
            val fontStyle = if (style["font-style"]?.lowercase() == "italic") FontStyle.Italic else FontStyle.Normal
            val fontFamily = when {
                tag == "Code" || tag == "code" || style["font-family"] in listOf("mono", "monospace") -> FontFamily.Monospace
                style["font-family"] == "serif" -> FontFamily.Serif
                style["font-family"] == "sans-serif" -> FontFamily.SansSerif
                else -> FontFamily.Default
            }
            val textAlign = when (style["text-align"]?.lowercase()) {
                "center" -> TextAlign.Center
                "right", "end" -> TextAlign.End
                "justify" -> TextAlign.Justify
                "left", "start" -> TextAlign.Start
                else -> null
            }
            val overflow = when (style["text-overflow"]?.lowercase()) {
                "ellipsis" -> TextOverflow.Ellipsis
                "visible" -> TextOverflow.Visible
                else -> TextOverflow.Clip
            }
            val noWrap = style["white-space"]?.lowercase() == "nowrap"
            val maxLines = style["max-lines"]?.toIntOrNull() ?: if (noWrap) 1 else Int.MAX_VALUE
            Text(
                text = node.inlineText(),
                color = parseColor(style["color"]) ?: MaterialTheme.colorScheme.onSurface,
                fontSize = parseSp(style["font-size"]) ?: MaterialTheme.typography.bodyMedium.fontSize,
                fontWeight = fontWeight,
                fontStyle = fontStyle,
                fontFamily = fontFamily,
                lineHeight = parseSp(style["line-height"]) ?: MaterialTheme.typography.bodyMedium.lineHeight,
                letterSpacing = parseSp(style["letter-spacing"]) ?: MaterialTheme.typography.bodyMedium.letterSpacing,
                textAlign = textAlign,
                textDecoration = textDec,
                overflow = overflow,
                softWrap = !noWrap,
                maxLines = maxLines,
                modifier = baseModifier,
            )
        }

        "Button", "button", "FilledTonalButton", "OutlinedButton", "ElevatedButton", "TextButton" -> {
            val enabled = attrs["disabled"] == null || attrs["disabled"] == "false"
            if (tag == "OutlinedButton") {
                OutlinedButton(
                    onClick = { host.click(node.id) },
                    enabled = enabled,
                    modifier = baseModifier,
                ) {
                    Text(text = node.inlineText())
                }
            } else {
                Button(
                    onClick = { host.click(node.id) },
                    enabled = enabled,
                    modifier = baseModifier,
                ) {
                    Text(text = node.inlineText())
                }
            }
        }

        "Input", "input", "BasicTextField", "BasicSecureTextField", "TextField", "OutlinedTextField" -> {
            val value = attrs["value"] ?: ""
            val placeholder = attrs["placeholder"] ?: ""
            OutlinedTextField(
                value = value,
                onValueChange = { host.input(node.id, it) },
                placeholder = if (placeholder.isNotEmpty()) {
                    { Text(placeholder) }
                } else {
                    null
                },
                singleLine = true,
                modifier = baseModifier,
            )
        }

        "Textarea", "textarea" -> {
            val value = attrs["value"] ?: ""
            val placeholder = attrs["placeholder"] ?: ""
            val minLines = attrs["min-lines"]?.toIntOrNull() ?: 1
            val maxLines = attrs["max-lines"]?.toIntOrNull() ?: Int.MAX_VALUE
            OutlinedTextField(
                value = value,
                onValueChange = { host.input(node.id, it) },
                placeholder = if (placeholder.isNotEmpty()) {
                    { Text(placeholder) }
                } else {
                    null
                },
                minLines = minLines,
                maxLines = maxLines,
                modifier = baseModifier,
            )
        }

        "Select", "select" -> {
            val options = node.children
                .filter { it.tag == "Option" || it.tag == "option" }
                .map { opt ->
                    val label = opt.inlineText()
                    val v = opt.attrs["value"] ?: label
                    v to label
                }
            val currentVal = attrs["value"] ?: options.firstOrNull()?.first ?: ""
            val currentLabel = options.firstOrNull { it.first == currentVal }?.second ?: currentVal
            var expanded by remember(node.id) { mutableStateOf(false) }
            Box(modifier = baseModifier) {
                OutlinedButton(onClick = { expanded = true }) {
                    Text(currentLabel)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { (optVal, optLabel) ->
                        DropdownMenuItem(
                            text = { Text(optLabel) },
                            onClick = {
                                expanded = false
                                host.change(node.id, optVal)
                            },
                        )
                    }
                }
            }
        }

        "ScrollView" -> {
            val gap = parseDp(style["gap"])
            Column(
                verticalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Top,
                modifier = baseModifier.verticalScroll(rememberScrollState()),
            ) {
                node.children.forEach { child ->
                    key(child.id) {
                        YuaiNodeView(host, snapshot, child, widgets)
                    }
                }
            }
        }

        "Divider", "HorizontalDivider", "hr" -> {
            HorizontalDivider(modifier = baseModifier)
        }

        "Surface" -> {
            Surface(modifier = baseModifier) {
                Column {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "Column", "LazyColumn", "FlowColumn", "Scaffold", "ListItem" -> {
            val gap = parseDp(style["gap"])
            Column(
                verticalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Top,
                modifier = baseModifier,
            ) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "LazyRow", "FlowRow", "NavigationBar" -> {
            val gap = parseDp(style["gap"])
            Row(
                horizontalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = baseModifier,
            ) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "TopAppBar", "material3::TopAppBar" -> {
            val gap = parseDp(style["gap"])
            Row(
                modifier = baseModifier,
                horizontalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                attrs["title"]?.let { Text(text = it) }
                node.children.forEach { child ->
                    key(child.id) {
                        YuaiNodeView(host, snapshot, child, widgets)
                    }
                }
            }
        }

        "FilterChip", "material3::FilterChip" -> {
            val selected = attrs["selected"] == "true"
            FilterChip(
                selected = selected,
                onClick = { host.click(node.id) },
                label = { Text(attrs["label"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "Card", "ElevatedCard", "OutlinedCard", "material3::Card" -> {
            val gap = parseDp(style["gap"])
            ElevatedCard(modifier = baseModifier) {
                Column(
                    verticalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Top,
                ) {
                    node.children.forEach { child ->
                        key(child.id) {
                            YuaiNodeView(host, snapshot, child, widgets)
                        }
                    }
                }
            }
        }

        "FloatingActionButton", "material3::FloatingActionButton" -> {
            FloatingActionButton(
                onClick = { host.click(node.id) },
                modifier = baseModifier,
            ) {
                Text(attrs["label"] ?: node.inlineText())
            }
        }

        "Checkbox" -> {
            val checked = attrs["checked"] == "true" || attrs["checked"] == ""
            Checkbox(
                checked = checked,
                onCheckedChange = { host.change(node.id, it) },
                modifier = baseModifier,
            )
        }

        "Toggle" -> {
            val checked = attrs["checked"] == "true" || attrs["checked"] == ""
            Switch(
                checked = checked,
                onCheckedChange = { host.change(node.id, it) },
                modifier = baseModifier,
            )
        }

        "Spacer" -> {
            Spacer(modifier = baseModifier)
        }

        "Row" -> {
            val gap = parseDp(style["gap"])
            Row(
                horizontalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = baseModifier,
            ) {
                node.children.forEach { child ->
                    key(child.id) {
                        YuaiNodeView(host, snapshot, child, widgets)
                    }
                }
            }
        }

        "Item", "li" -> {
            val gap = parseDp(style["gap"])
            Row(
                modifier = baseModifier,
                horizontalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                node.children.forEach { child ->
                    key(child.id) {
                        YuaiNodeView(host, snapshot, child, widgets)
                    }
                }
            }
        }

        "Layer" -> {
            val x = parseDp(attrs["x"]) ?: 0.dp
            val y = parseDp(attrs["y"]) ?: 0.dp
            Box(modifier = baseModifier.offset(x = x, y = y)) {
                Column {
                    node.children.forEach { child ->
                        key(child.id) {
                            YuaiNodeView(host, snapshot, child, widgets)
                        }
                    }
                }
            }
        }

        "Box" -> {
            val gap = parseDp(style["gap"])
            Box(modifier = baseModifier) {
                Column(verticalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Top) {
                    node.children.forEach { child ->
                        key(child.id) {
                            YuaiNodeView(host, snapshot, child, widgets)
                        }
                    }
                }
            }
        }

        else -> {
            val gap = parseDp(style["gap"])
            Column(
                verticalArrangement = if (gap != null) Arrangement.spacedBy(gap) else Arrangement.Top,
                modifier = baseModifier,
            ) {
                node.children.forEach { child ->
                    key(child.id) {
                        YuaiNodeView(host, snapshot, child, widgets)
                    }
                }
            }
        }
    }
}

private fun applyYuaiStyles(
    initial: Modifier,
    style: Map<String, String>,
    attrs: Map<String, String>,
): Modifier {
    var mod = initial
    val shape = when (style["shape"]?.lowercase()) {
        "circle", "pill", "capsule" -> CircleShape
        "rectangle", "none" -> RectangleShape
        else -> {
            val rawRadius = style["corner-radius"] ?: style["border-radius"]
            if (rawRadius == "50%" || rawRadius == "9999px") CircleShape
            else RoundedCornerShape(parseDp(rawRadius) ?: 0.dp)
        }
    }

    style["z-index"]?.toFloatOrNull()?.let { mod = mod.zIndex(it) }
    val ox = parseDp(style["offset-x"] ?: style["left"])
    val oy = parseDp(style["offset-y"] ?: style["top"])
    if (ox != null || oy != null) {
        mod = mod.offset(x = ox ?: 0.dp, y = oy ?: 0.dp)
    }
    if (style["safe-area-inset"] != null || style["safe-area"] != null) {
        mod = mod.safeDrawingPadding()
    }
    if (style["ime-padding"] != null) {
        mod = mod.imePadding()
    }

    // Outer margin
    val mBase = parseDp(style["margin"])
    val mTop = parseDp(style["margin-top"] ?: style["margin-vertical"]) ?: mBase
    val mBottom = parseDp(style["margin-bottom"] ?: style["margin-vertical"]) ?: mBase
    val mStart = parseDp(style["margin-start"] ?: style["margin-left"] ?: style["margin-horizontal"]) ?: mBase
    val mEnd = parseDp(style["margin-end"] ?: style["margin-right"] ?: style["margin-horizontal"]) ?: mBase
    if (mTop != null || mBottom != null || mStart != null || mEnd != null) {
        mod = mod.padding(
            start = mStart ?: 0.dp,
            top = mTop ?: 0.dp,
            end = mEnd ?: 0.dp,
            bottom = mBottom ?: 0.dp,
        )
    }

    style["scale"]?.toFloatOrNull()?.let { mod = mod.scale(it) }
    (style["rotation"] ?: style["rotate"])?.removeSuffix("deg")?.toFloatOrNull()?.let { mod = mod.rotate(it) }
    style["opacity"]?.toFloatOrNull()?.let { mod = mod.alpha(it.coerceIn(0f, 1f)) }

    if (style["width"] == "100%") mod = mod.fillMaxWidth() else parseDp(style["width"])?.let { mod = mod.width(it) }
    parseDp(style["height"])?.let { mod = mod.height(it) }
    val minW = parseDp(style["min-width"])
    val maxW = parseDp(style["max-width"])
    if (minW != null || maxW != null) mod = mod.widthIn(min = minW ?: 0.dp, max = maxW ?: androidx.compose.ui.unit.Dp.Unspecified)
    val minH = parseDp(style["min-height"])
    val maxH = parseDp(style["max-height"])
    if (minH != null || maxH != null) mod = mod.heightIn(min = minH ?: 0.dp, max = maxH ?: androidx.compose.ui.unit.Dp.Unspecified)

    parseDp(style["shadow-elevation"] ?: style["elevation"])?.let { elev ->
        if (elev > 0.dp) mod = mod.shadow(elev, shape)
    }

    if (style["corner-radius"] != null || style["border-radius"] != null || style["shape"] != null) {
        mod = mod.clip(shape)
    } else if (style["overflow"] == "hidden") {
        mod = mod.clipToBounds()
    }

    parseColor(style["background"] ?: style["background-color"])?.let { bg ->
        mod = mod.background(bg, shape)
    }

    val rawBorder = style["border"]?.trim()
    val hasBorder = (rawBorder != null && rawBorder != "none" && rawBorder != "0") ||
        style["border-width"] != null || style["border-color"] != null
    if (hasBorder) {
        val tokens = rawBorder?.split(Regex("\\s+")) ?: emptyList()
        val bw = parseDp(style["border-width"]) ?: tokens.firstNotNullOfOrNull { parseDp(it) } ?: 1.dp
        val bc = parseColor(style["border-color"])
            ?: tokens.firstNotNullOfOrNull { parseColor(it) }
        if (bc != null) {
            mod = mod.border(bw, bc, shape)
        }
    }

    // Inner padding
    val pBase = parseDp(style["padding"])
    val pTop = parseDp(style["padding-top"] ?: style["padding-vertical"]) ?: pBase
    val pBottom = parseDp(style["padding-bottom"] ?: style["padding-vertical"]) ?: pBase
    val pStart = parseDp(style["padding-start"] ?: style["padding-left"] ?: style["padding-horizontal"]) ?: pBase
    val pEnd = parseDp(style["padding-end"] ?: style["padding-right"] ?: style["padding-horizontal"]) ?: pBase
    if (pTop != null || pBottom != null || pStart != null || pEnd != null) {
        mod = mod.padding(
            start = pStart ?: 0.dp,
            top = pTop ?: 0.dp,
            end = pEnd ?: 0.dp,
            bottom = pBottom ?: 0.dp,
        )
    }

    val a11yLabel = attrs["a11y-label"]
    val a11yRole = attrs["a11y-role"]
    if (a11yLabel != null || a11yRole != null) {
        mod = mod.semantics {
            if (a11yLabel != null) contentDescription = a11yLabel
            when (a11yRole) {
                "button" -> role = Role.Button
                "header" -> heading()
                "checkbox" -> role = Role.Checkbox
                "switch" -> role = Role.Switch
            }
        }
    }
    return mod
}

private fun parseFontWeight(raw: String?): FontWeight? = when (raw?.lowercase()) {
    "100", "thin" -> FontWeight.Thin
    "200", "extralight" -> FontWeight.ExtraLight
    "300", "light" -> FontWeight.Light
    "400", "normal", "regular" -> FontWeight.Normal
    "500", "medium" -> FontWeight.Medium
    "600", "semibold" -> FontWeight.SemiBold
    "700", "bold" -> FontWeight.Bold
    "800", "extrabold" -> FontWeight.ExtraBold
    "900", "black" -> FontWeight.Black
    else -> null
}
