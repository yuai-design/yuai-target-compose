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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
            Text(
                text = node.inlineText(),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = parseColor(style["color"]) ?: MaterialTheme.colorScheme.onSurface,
                ),
                modifier = baseModifier.semantics { heading() },
            )
        }

        "Text", "p", "Span", "span", "Code", "code" -> {
            val isStrike = style["text-decoration"] == "line-through"
            val fontWeight = when (style["font-weight"]?.lowercase()) {
                "bold", "700", "800" -> FontWeight.Bold
                "600", "semibold" -> FontWeight.SemiBold
                "500", "medium" -> FontWeight.Medium
                else -> FontWeight.Normal
            }
            val fontFamily = if (tag == "Code" || tag == "code" || style["font-family"] == "mono") {
                FontFamily.Monospace
            } else {
                FontFamily.Default
            }
            Text(
                text = node.inlineText(),
                color = parseColor(style["color"]) ?: MaterialTheme.colorScheme.onSurface,
                fontSize = parseSp(style["font-size"]) ?: MaterialTheme.typography.bodyMedium.fontSize,
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                textDecoration = if (isStrike) TextDecoration.LineThrough else TextDecoration.None,
                modifier = baseModifier,
            )
        }

        "Button", "button" -> {
            val enabled = attrs["disabled"] == null || attrs["disabled"] == "false"
            Button(
                onClick = { host.click(node.id) },
                enabled = enabled,
                modifier = baseModifier,
            ) {
                Text(text = node.inlineText())
            }
        }

        "Input", "input" -> {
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
                modifier = baseModifier.fillMaxWidth(),
            )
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
            Spacer(modifier = baseModifier.width(8.dp).height(8.dp))
        }

        "Row" -> {
            val gap = parseDp(style["gap"]) ?: 8.dp
            Row(
                horizontalArrangement = Arrangement.spacedBy(gap),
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
            Surface(
                shape = RoundedCornerShape(parseDp(style["corner-radius"] ?: style["border-radius"]) ?: 10.dp),
                tonalElevation = parseDp(style["elevation"]) ?: 1.dp,
                border = if (style["border"] != null) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                modifier = baseModifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    node.children.forEach { child ->
                        key(child.id) {
                            YuaiNodeView(host, snapshot, child, widgets)
                        }
                    }
                }
            }
        }

        "Layer" -> {
            val x = parseDp(attrs["x"]) ?: 0.dp
            val y = parseDp(attrs["y"]) ?: 0.dp
            Surface(
                shadowElevation = 8.dp,
                shape = RoundedCornerShape(12.dp),
                modifier = baseModifier.offset(x = x, y = y),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    node.children.forEach { child ->
                        key(child.id) {
                            YuaiNodeView(host, snapshot, child, widgets)
                        }
                    }
                }
            }
        }

        "Box" -> {
            Box(modifier = baseModifier) {
                Column(verticalArrangement = Arrangement.spacedBy(parseDp(style["gap"]) ?: 6.dp)) {
                    node.children.forEach { child ->
                        key(child.id) {
                            YuaiNodeView(host, snapshot, child, widgets)
                        }
                    }
                }
            }
        }

        else -> {
            val gap = parseDp(style["gap"]) ?: 8.dp
            Column(
                verticalArrangement = Arrangement.spacedBy(gap),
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
    val radius = parseDp(style["corner-radius"] ?: style["border-radius"])
    val shape = RoundedCornerShape(radius ?: 0.dp)

    if (radius != null) {
        mod = mod.clip(shape)
    }
    parseColor(style["background"])?.let { bg ->
        mod = mod.background(bg, shape)
    }
    if (style["border"] != null) {
        mod = mod.border(1.dp, Color(0x3394A3B8), shape)
    }
    parseDp(style["padding"])?.let { p ->
        mod = mod.padding(p)
    }
    parseDp(style["width"])?.let { w ->
        mod = mod.width(w)
    }
    parseDp(style["height"])?.let { h ->
        mod = mod.height(h)
    }
    style["opacity"]?.toFloatOrNull()?.let { a ->
        mod = mod.alpha(a)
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
