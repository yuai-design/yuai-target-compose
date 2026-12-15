package design.yuai.target.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import design.yuai.source.TreeSnapshot
import design.yuai.source.YuaiHost
import design.yuai.source.YuaiNode
import design.yuai.source.YuaiTarget

/**
 * Custom Jetpack Compose widget renderer registered for Yuai `widget Name { ... }` contracts
 * (e.g. `TopAppBar`, `BottomSheet`, `NavigationBar`, `AndroidView`).
 */
typealias ComposeWidgetRenderer = @Composable (
    host: YuaiHost,
    node: YuaiNode,
    styles: Map<String, String>,
) -> Unit

object YuaiComposeTarget {
    fun defaultTarget(scheme: String = "light", widthDp: Int = 412): YuaiTarget =
        YuaiTarget(
            "android",
            if (widthDp >= 600) "tablet" else "mobile",
            scheme,
            widthDp,
            listOf("touch", "safe_area", "rich_layout", "material_you", "haptics", "ime"),
        )
}

/**
 * Observe live {@link TreeSnapshot} updates from a {@link YuaiHost} as Jetpack Compose State.
 */
@Composable
fun rememberYuaiSnapshot(host: YuaiHost): State<TreeSnapshot> {
    val state = remember(host) { mutableStateOf(host.snapshot) }
    DisposableEffect(host) {
        val listener = java.util.function.Consumer<TreeSnapshot> { snap ->
            state.value = snap
        }
        host.addSnapshotListener(listener)
        state.value = host.snapshot
        onDispose { host.removeSnapshotListener(listener) }
    }
    return state
}

internal fun parseDp(raw: String?): Dp? {
    val s = raw?.trim() ?: return null
    return when {
        s.endsWith("rem") -> s.removeSuffix("rem").trim().toFloatOrNull()?.let { (it * 16f).dp }
        s.endsWith("dp") -> s.removeSuffix("dp").trim().toFloatOrNull()?.dp
        s.endsWith("px") -> s.removeSuffix("px").trim().toFloatOrNull()?.dp
        else -> s.toFloatOrNull()?.dp
    }
}

internal fun parseSp(raw: String?): TextUnit? {
    val s = raw?.trim() ?: return null
    return when {
        s.endsWith("rem") -> s.removeSuffix("rem").trim().toFloatOrNull()?.let { (it * 16f).sp }
        s.endsWith("sp") -> s.removeSuffix("sp").trim().toFloatOrNull()?.sp
        s.endsWith("px") -> s.removeSuffix("px").trim().toFloatOrNull()?.sp
        else -> s.toFloatOrNull()?.sp
    }
}

internal fun parseColor(raw: String?): Color? {
    val s = raw?.trim() ?: return null
    if (s.startsWith("#")) {
        val hex = s.removePrefix("#")
        return when (hex.length) {
            3 -> {
                val r = hex.substring(0, 1).toIntOrNull(16)?.times(17) ?: return null
                val g = hex.substring(1, 2).toIntOrNull(16)?.times(17) ?: return null
                val b = hex.substring(2, 3).toIntOrNull(16)?.times(17) ?: return null
                Color(r, g, b)
            }
            6 -> hex.toLongOrNull(16)?.let { Color(0xFF000000L or it) }
            8 -> {
                val r = hex.substring(0, 2).toIntOrNull(16) ?: return null
                val g = hex.substring(2, 4).toIntOrNull(16) ?: return null
                val b = hex.substring(4, 6).toIntOrNull(16) ?: return null
                val a = hex.substring(6, 8).toIntOrNull(16) ?: return null
                Color(r, g, b, a)
            }
            else -> null
        }
    }
    return when (s.lowercase()) {
        "white" -> Color.White
        "black" -> Color.Black
        "red" -> Color(0xFFEF4444)
        "green" -> Color(0xFF22C55E)
        "blue" -> Color(0xFF3B82F6)
        "yellow" -> Color(0xFFEAB308)
        "cyan" -> Color(0xFF06B6D4)
        "gray", "grey" -> Color(0xFF94A3B8)
        "transparent" -> Color.Transparent
        else -> null
    }
}
