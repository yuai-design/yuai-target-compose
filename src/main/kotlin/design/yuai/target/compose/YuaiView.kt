@file:OptIn(ExperimentalMaterial3Api::class)

package design.yuai.target.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.rememberTooltipState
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
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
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

        "Toggle", "Switch", "material3::Switch" -> {
            val checked = attrs["checked"] == "true" || attrs["checked"] == ""
            Switch(
                checked = checked,
                onCheckedChange = {
                    host.change(node.id, it)
                    host.sendUserEvent(node.id, "checkedChange", it)
                },
                modifier = baseModifier,
            )
        }

        "BoxWithConstraints", "android::BoxWithConstraints" -> {
            BoxWithConstraints(modifier = baseModifier) {
                Column {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "LazyVerticalGrid", "android::LazyVerticalGrid" -> {
            val minColW = parseDp(attrs["minColumnWidth"])
            val cells = if (minColW != null && minColW > 0.dp) {
                GridCells.Adaptive(minColW)
            } else {
                GridCells.Fixed((attrs["columns"]?.toIntOrNull() ?: 2).coerceAtLeast(1))
            }
            val hGap = parseDp(attrs["horizontalSpacing"] ?: style["column-gap"] ?: style["gap"])
            val vGap = parseDp(attrs["verticalSpacing"] ?: style["row-gap"] ?: style["gap"])
            LazyVerticalGrid(
                columns = cells,
                horizontalArrangement = if (hGap != null) Arrangement.spacedBy(hGap) else Arrangement.Start,
                verticalArrangement = if (vGap != null) Arrangement.spacedBy(vGap) else Arrangement.Top,
                reverseLayout = attrs["reverseLayout"] == "true",
                userScrollEnabled = attrs["userScrollEnabled"] != "false",
                modifier = baseModifier,
            ) {
                items(node.children, key = { it.id }) { child ->
                    YuaiNodeView(host, snapshot, child, widgets)
                }
            }
        }

        "LazyHorizontalGrid", "android::LazyHorizontalGrid" -> {
            val minRowH = parseDp(attrs["minRowHeight"])
            val cells = if (minRowH != null && minRowH > 0.dp) {
                GridCells.Adaptive(minRowH)
            } else {
                GridCells.Fixed((attrs["rows"]?.toIntOrNull() ?: 2).coerceAtLeast(1))
            }
            val hGap = parseDp(attrs["horizontalSpacing"] ?: style["column-gap"] ?: style["gap"])
            val vGap = parseDp(attrs["verticalSpacing"] ?: style["row-gap"] ?: style["gap"])
            LazyHorizontalGrid(
                rows = cells,
                horizontalArrangement = if (hGap != null) Arrangement.spacedBy(hGap) else Arrangement.Start,
                verticalArrangement = if (vGap != null) Arrangement.spacedBy(vGap) else Arrangement.Top,
                reverseLayout = attrs["reverseLayout"] == "true",
                userScrollEnabled = attrs["userScrollEnabled"] != "false",
                modifier = baseModifier,
            ) {
                items(node.children, key = { it.id }) { child ->
                    YuaiNodeView(host, snapshot, child, widgets)
                }
            }
        }

        "LazyVerticalStaggeredGrid", "android::LazyVerticalStaggeredGrid" -> {
            val minColW = parseDp(attrs["minColumnWidth"])
            val cells = if (minColW != null && minColW > 0.dp) {
                StaggeredGridCells.Adaptive(minColW)
            } else {
                StaggeredGridCells.Fixed((attrs["columns"]?.toIntOrNull() ?: 2).coerceAtLeast(1))
            }
            val hGap = parseDp(attrs["horizontalSpacing"] ?: style["column-gap"] ?: style["gap"])
            val vGap = parseDp(attrs["verticalItemSpacing"] ?: style["row-gap"] ?: style["gap"]) ?: 0.dp
            LazyVerticalStaggeredGrid(
                columns = cells,
                verticalItemSpacing = vGap,
                horizontalArrangement = if (hGap != null) Arrangement.spacedBy(hGap) else Arrangement.Start,
                reverseLayout = attrs["reverseLayout"] == "true",
                userScrollEnabled = attrs["userScrollEnabled"] != "false",
                modifier = baseModifier,
            ) {
                items(node.children, key = { it.id }) { child ->
                    YuaiNodeView(host, snapshot, child, widgets)
                }
            }
        }

        "HorizontalPager", "android::HorizontalPager" -> {
            val count = (attrs["pageCount"]?.toIntOrNull() ?: node.children.size).coerceAtLeast(0)
            val initial = (attrs["currentPage"]?.toIntOrNull() ?: 0).coerceIn(0, (count - 1).coerceAtLeast(0))
            val pagerState = rememberPagerState(initialPage = initial) { count }
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = attrs["beyondViewportPageCount"]?.toIntOrNull() ?: 0,
                pageSpacing = parseDp(attrs["pageSpacing"]) ?: 0.dp,
                userScrollEnabled = attrs["userScrollEnabled"] != "false",
                reverseLayout = attrs["reverseLayout"] == "true",
                modifier = baseModifier,
            ) { page ->
                node.children.getOrNull(page)?.let { child ->
                    YuaiNodeView(host, snapshot, child, widgets)
                }
            }
        }

        "VerticalPager", "android::VerticalPager" -> {
            val count = (attrs["pageCount"]?.toIntOrNull() ?: node.children.size).coerceAtLeast(0)
            val initial = (attrs["currentPage"]?.toIntOrNull() ?: 0).coerceIn(0, (count - 1).coerceAtLeast(0))
            val pagerState = rememberPagerState(initialPage = initial) { count }
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = attrs["beyondViewportPageCount"]?.toIntOrNull() ?: 0,
                pageSpacing = parseDp(attrs["pageSpacing"]) ?: 0.dp,
                userScrollEnabled = attrs["userScrollEnabled"] != "false",
                reverseLayout = attrs["reverseLayout"] == "true",
                modifier = baseModifier,
            ) { page ->
                node.children.getOrNull(page)?.let { child ->
                    YuaiNodeView(host, snapshot, child, widgets)
                }
            }
        }

        "SelectionContainer", "android::SelectionContainer" -> {
            SelectionContainer(modifier = baseModifier) {
                Column {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "Image", "android::Image" -> {
            val desc = attrs["contentDescription"] ?: attrs["src"] ?: ""
            Box(modifier = baseModifier.semantics { contentDescription = desc }) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "AsyncImage", "android::AsyncImage" -> {
            val desc = attrs["contentDescription"] ?: attrs["model"] ?: ""
            Box(modifier = baseModifier.semantics { contentDescription = desc }) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "Canvas", "android::Canvas" -> {
            Canvas(modifier = baseModifier) {}
        }

        "Dialog", "android::Dialog" -> {
            if (attrs["open"] != "false") {
                Dialog(onDismissRequest = { host.sendUserEvent(node.id, "dismissRequest", null) }) {
                    Column(modifier = baseModifier) {
                        node.children.forEach { child ->
                            key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                        }
                    }
                }
            }
        }

        "Popup", "android::Popup" -> {
            if (attrs["open"] != "false") {
                Popup(onDismissRequest = { host.sendUserEvent(node.id, "dismissRequest", null) }) {
                    Column(modifier = baseModifier) {
                        node.children.forEach { child ->
                            key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                        }
                    }
                }
            }
        }

        "AndroidView", "android::AndroidView" -> {
            AndroidView(
                factory = { context -> android.view.View(context) },
                modifier = baseModifier,
            )
        }

        "CenterAlignedTopAppBar", "material3::CenterAlignedTopAppBar" -> {
            CenterAlignedTopAppBar(
                title = { Text(attrs["title"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "MediumTopAppBar", "material3::MediumTopAppBar" -> {
            MediumTopAppBar(
                title = { Text(attrs["title"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "LargeTopAppBar", "material3::LargeTopAppBar" -> {
            LargeTopAppBar(
                title = { Text(attrs["title"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "BottomAppBar", "material3::BottomAppBar" -> {
            BottomAppBar(modifier = baseModifier) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "NavigationBarItem", "material3::NavigationBarItem" -> {
            val selected = attrs["selected"] == "true"
            val labelText = attrs["label"]
            Row(modifier = baseModifier) {
                NavigationBarItem(
                    selected = selected,
                    onClick = { host.click(node.id) },
                    icon = { Text(attrs["icon"] ?: "") },
                    label = if (labelText != null) { { Text(labelText) } } else null,
                    alwaysShowLabel = attrs["alwaysShowLabel"] != "false",
                )
            }
        }

        "NavigationRail", "material3::NavigationRail" -> {
            NavigationRail(modifier = baseModifier) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "NavigationRailItem", "material3::NavigationRailItem" -> {
            val selected = attrs["selected"] == "true"
            val labelText = attrs["label"]
            NavigationRailItem(
                selected = selected,
                onClick = { host.click(node.id) },
                icon = { Text(attrs["icon"] ?: "") },
                label = if (labelText != null) { { Text(labelText) } } else null,
                alwaysShowLabel = attrs["alwaysShowLabel"] != "false",
                modifier = baseModifier,
            )
        }

        "ModalNavigationDrawer", "material3::ModalNavigationDrawer" -> {
            val drawerNodes = node.children.filter { it.attrs["slot"] == "drawerContent" }
            val contentNodes = node.children.filter { it.attrs["slot"] != "drawerContent" }
            ModalNavigationDrawer(
                drawerContent = {
                    ModalDrawerSheet {
                        drawerNodes.forEach { child ->
                            key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                        }
                    }
                },
                gesturesEnabled = attrs["gesturesEnabled"] != "false",
                modifier = baseModifier,
            ) {
                Column {
                    contentNodes.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "PermanentNavigationDrawer", "material3::PermanentNavigationDrawer" -> {
            val drawerNodes = node.children.filter { it.attrs["slot"] == "drawerContent" }
            val contentNodes = node.children.filter { it.attrs["slot"] != "drawerContent" }
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet {
                        drawerNodes.forEach { child ->
                            key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                        }
                    }
                },
                modifier = baseModifier,
            ) {
                Column {
                    contentNodes.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "ModalBottomSheet", "material3::ModalBottomSheet" -> {
            if (attrs["open"] != "false") {
                ModalBottomSheet(
                    onDismissRequest = { host.sendUserEvent(node.id, "dismissRequest", null) },
                    modifier = baseModifier,
                ) {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "BottomSheetScaffold", "material3::BottomSheetScaffold" -> {
            val sheetNodes = node.children.filter { it.attrs["slot"] == "sheetContent" }
            val bodyNodes = node.children.filter { it.attrs["slot"] != "sheetContent" }
            BottomSheetScaffold(
                sheetContent = {
                    sheetNodes.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                },
                sheetSwipeEnabled = attrs["sheetSwipeEnabled"] != "false",
                modifier = baseModifier,
            ) {
                Column {
                    bodyNodes.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "ExtendedFloatingActionButton", "material3::ExtendedFloatingActionButton" -> {
            ExtendedFloatingActionButton(
                onClick = { host.click(node.id) },
                expanded = attrs["expanded"] != "false",
                icon = { Text(attrs["icon"] ?: "") },
                text = { Text(attrs["text"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "IconButton", "material3::IconButton" -> {
            val enabled = attrs["disabled"] == null || attrs["disabled"] == "false"
            IconButton(
                onClick = { host.click(node.id) },
                enabled = enabled,
                modifier = baseModifier,
            ) {
                if (node.children.isEmpty()) {
                    Text(attrs["icon"] ?: "")
                } else {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "SegmentedButton", "material3::SegmentedButton" -> {
            val selected = attrs["selected"] == "true"
            SingleChoiceSegmentedButtonRow(modifier = baseModifier) {
                SegmentedButton(
                    selected = selected,
                    onClick = {
                        host.click(node.id)
                        host.sendUserEvent(node.id, "checkedChange", !selected)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 1),
                ) {
                    Text(attrs["label"] ?: node.inlineText())
                }
            }
        }

        "TriStateCheckbox", "material3::TriStateCheckbox" -> {
            val state = when (attrs["state"]?.lowercase()) {
                "on", "true" -> ToggleableState.On
                "indeterminate" -> ToggleableState.Indeterminate
                else -> ToggleableState.Off
            }
            TriStateCheckbox(
                state = state,
                onClick = { host.click(node.id) },
                modifier = baseModifier,
            )
        }

        "RadioButton", "material3::RadioButton" -> {
            RadioButton(
                selected = attrs["selected"] == "true",
                onClick = { host.click(node.id) },
                modifier = baseModifier,
            )
        }

        "Slider", "material3::Slider" -> {
            val minVal = attrs["min"]?.toFloatOrNull() ?: 0f
            val maxVal = (attrs["max"]?.toFloatOrNull() ?: 1f).coerceAtLeast(minVal + 0.001f)
            val current = (attrs["value"]?.toFloatOrNull() ?: minVal).coerceIn(minVal, maxVal)
            val steps = (attrs["steps"]?.toIntOrNull() ?: 0).coerceAtLeast(0)
            Slider(
                value = current,
                onValueChange = { host.sendUserEvent(node.id, "valueChange", it) },
                onValueChangeFinished = { host.sendUserEvent(node.id, "valueChangeFinished", current) },
                valueRange = minVal..maxVal,
                steps = steps,
                modifier = baseModifier,
            )
        }

        "RangeSlider", "material3::RangeSlider" -> {
            val minVal = attrs["min"]?.toFloatOrNull() ?: 0f
            val maxVal = (attrs["max"]?.toFloatOrNull() ?: 1f).coerceAtLeast(minVal + 0.001f)
            val startVal = (attrs["start"]?.toFloatOrNull() ?: minVal).coerceIn(minVal, maxVal)
            val endVal = (attrs["end"]?.toFloatOrNull() ?: maxVal).coerceIn(startVal, maxVal)
            val steps = (attrs["steps"]?.toIntOrNull() ?: 0).coerceAtLeast(0)
            RangeSlider(
                value = startVal..endVal,
                onValueChange = { range ->
                    host.sendUserEvent(node.id, "valueChange", "${range.start},${range.endInclusive}")
                },
                onValueChangeFinished = {
                    host.sendUserEvent(node.id, "valueChangeFinished", "$startVal,$endVal")
                },
                valueRange = minVal..maxVal,
                steps = steps,
                modifier = baseModifier,
            )
        }

        "AssistChip", "material3::AssistChip" -> {
            AssistChip(
                onClick = { host.click(node.id) },
                label = { Text(attrs["label"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "InputChip", "material3::InputChip" -> {
            InputChip(
                selected = attrs["selected"] == "true",
                onClick = { host.click(node.id) },
                label = { Text(attrs["label"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "SuggestionChip", "material3::SuggestionChip" -> {
            SuggestionChip(
                onClick = { host.click(node.id) },
                label = { Text(attrs["label"] ?: node.inlineText()) },
                modifier = baseModifier,
            )
        }

        "Badge", "material3::Badge" -> {
            val badgeText = attrs["text"] ?: node.inlineText()
            Badge(modifier = baseModifier) {
                if (badgeText.isNotEmpty()) {
                    Text(badgeText)
                }
            }
        }

        "BadgedBox", "material3::BadgedBox" -> {
            val badgeNodes = node.children.filter { it.attrs["slot"] == "badge" }
            val contentNodes = node.children.filter { it.attrs["slot"] != "badge" }
            BadgedBox(
                badge = {
                    badgeNodes.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                },
                modifier = baseModifier,
            ) {
                contentNodes.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "VerticalDivider", "material3::VerticalDivider" -> {
            VerticalDivider(modifier = baseModifier)
        }

        "AlertDialog", "material3::AlertDialog" -> {
            if (attrs["open"] != "false") {
                AlertDialog(
                    onDismissRequest = { host.sendUserEvent(node.id, "dismissRequest", null) },
                    confirmButton = {
                        TextButton(onClick = { host.sendUserEvent(node.id, "confirm", null) }) {
                            Text(attrs["confirmText"] ?: "OK")
                        }
                    },
                    dismissButton = attrs["dismissText"]?.let { dismissLabel ->
                        {
                            TextButton(onClick = { host.sendUserEvent(node.id, "dismissRequest", null) }) {
                                Text(dismissLabel)
                            }
                        }
                    },
                    title = attrs["title"]?.let { { Text(it) } },
                    text = attrs["text"]?.let { { Text(it) } },
                    modifier = baseModifier,
                )
            }
        }

        "BasicAlertDialog", "material3::BasicAlertDialog" -> {
            if (attrs["open"] != "false") {
                BasicAlertDialog(
                    onDismissRequest = { host.sendUserEvent(node.id, "dismissRequest", null) },
                    modifier = baseModifier,
                ) {
                    Column {
                        node.children.forEach { child ->
                            key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                        }
                    }
                }
            }
        }

        "DatePicker", "material3::DatePicker" -> {
            val state = rememberDatePickerState(
                initialSelectedDateMillis = attrs["selectedDateMillis"]?.toLongOrNull(),
            )
            DatePicker(
                state = state,
                showModeToggle = attrs["showModeToggle"] != "false",
                modifier = baseModifier,
            )
        }

        "DateRangePicker", "material3::DateRangePicker" -> {
            val state = rememberDateRangePickerState(
                initialSelectedStartDateMillis = attrs["startDateMillis"]?.toLongOrNull(),
                initialSelectedEndDateMillis = attrs["endDateMillis"]?.toLongOrNull(),
            )
            DateRangePicker(
                state = state,
                showModeToggle = attrs["showModeToggle"] != "false",
                modifier = baseModifier,
            )
        }

        "TimePicker", "material3::TimePicker" -> {
            val state = rememberTimePickerState(
                initialHour = attrs["hour"]?.toIntOrNull() ?: 0,
                initialMinute = attrs["minute"]?.toIntOrNull() ?: 0,
                is24Hour = attrs["is24Hour"] == "true",
            )
            TimePicker(state = state, modifier = baseModifier)
        }

        "SearchBar", "material3::SearchBar" -> {
            val query = attrs["query"] ?: ""
            val expanded = attrs["expanded"] == "true"
            val placeholder = attrs["placeholder"] ?: ""
            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = query,
                        onQueryChange = { host.sendUserEvent(node.id, "queryChange", it) },
                        onSearch = { host.sendUserEvent(node.id, "search", it) },
                        expanded = expanded,
                        onExpandedChange = { host.sendUserEvent(node.id, "expandedChange", it) },
                        placeholder = if (placeholder.isNotEmpty()) { { Text(placeholder) } } else null,
                    )
                },
                expanded = expanded,
                onExpandedChange = { host.sendUserEvent(node.id, "expandedChange", it) },
                modifier = baseModifier,
            ) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "TabRow", "material3::TabRow" -> {
            val selectedIdx = (attrs["selectedTabIndex"]?.toIntOrNull() ?: 0).coerceAtLeast(0)
            TabRow(selectedTabIndex = selectedIdx, modifier = baseModifier) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "ScrollableTabRow", "material3::ScrollableTabRow" -> {
            val selectedIdx = (attrs["selectedTabIndex"]?.toIntOrNull() ?: 0).coerceAtLeast(0)
            ScrollableTabRow(selectedTabIndex = selectedIdx, modifier = baseModifier) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "PrimaryTabRow", "material3::PrimaryTabRow" -> {
            val selectedIdx = (attrs["selectedTabIndex"]?.toIntOrNull() ?: 0).coerceAtLeast(0)
            PrimaryTabRow(selectedTabIndex = selectedIdx, modifier = baseModifier) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "Tab", "material3::Tab" -> {
            val label = attrs["text"] ?: node.inlineText()
            Tab(
                selected = attrs["selected"] == "true",
                onClick = { host.click(node.id) },
                text = if (label.isNotEmpty()) { { Text(label) } } else null,
                modifier = baseModifier,
            )
        }

        "Snackbar", "material3::Snackbar" -> {
            Snackbar(modifier = baseModifier) {
                Text(attrs["message"] ?: node.inlineText())
            }
        }

        "SnackbarHost", "material3::SnackbarHost" -> {
            val hostState = remember(node.id) { SnackbarHostState() }
            SnackbarHost(hostState = hostState, modifier = baseModifier)
        }

        "CircularProgressIndicator", "material3::CircularProgressIndicator" -> {
            val p = attrs["progress"]?.toFloatOrNull()
            if (p != null) {
                CircularProgressIndicator(progress = { p.coerceIn(0f, 1f) }, modifier = baseModifier)
            } else {
                CircularProgressIndicator(modifier = baseModifier)
            }
        }

        "LinearProgressIndicator", "material3::LinearProgressIndicator" -> {
            val p = attrs["progress"]?.toFloatOrNull()
            if (p != null) {
                LinearProgressIndicator(progress = { p.coerceIn(0f, 1f) }, modifier = baseModifier)
            } else {
                LinearProgressIndicator(modifier = baseModifier)
            }
        }

        "PullToRefreshBox", "material3::PullToRefreshBox" -> {
            PullToRefreshBox(
                isRefreshing = attrs["isRefreshing"] == "true",
                onRefresh = { host.sendUserEvent(node.id, "refresh", null) },
                modifier = baseModifier,
            ) {
                Column {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "DropdownMenu", "material3::DropdownMenu" -> {
            DropdownMenu(
                expanded = attrs["expanded"] == "true",
                onDismissRequest = { host.sendUserEvent(node.id, "dismissRequest", null) },
                modifier = baseModifier,
            ) {
                node.children.forEach { child ->
                    key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                }
            }
        }

        "DropdownMenuItem", "material3::DropdownMenuItem" -> {
            DropdownMenuItem(
                text = { Text(attrs["text"] ?: node.inlineText()) },
                onClick = { host.click(node.id) },
                modifier = baseModifier,
            )
        }

        "TooltipBox", "material3::TooltipBox" -> {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = { PlainTooltip { Text(attrs["text"] ?: "") } },
                state = rememberTooltipState(),
                modifier = baseModifier,
            ) {
                Column {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "ExposedDropdownMenuBox", "material3::ExposedDropdownMenuBox" -> {
            ExposedDropdownMenuBox(
                expanded = attrs["expanded"] == "true",
                onExpandedChange = { host.sendUserEvent(node.id, "expandedChange", it) },
                modifier = baseModifier,
            ) {
                Column {
                    node.children.forEach { child ->
                        key(child.id) { YuaiNodeView(host, snapshot, child, widgets) }
                    }
                }
            }
        }

        "Icon", "material3::Icon" -> {
            val iconName = attrs["name"] ?: ""
            val tint = parseColor(attrs["tint"] ?: style["color"]) ?: Color.Unspecified
            Text(
                text = iconName,
                color = tint,
                modifier = baseModifier.semantics {
                    contentDescription = attrs["contentDescription"] ?: iconName
                },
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
