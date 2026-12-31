/*
 * OpenTune Project Original (2026)
 * Arturo254 (github.com/Arturo254)
 * Licensed Under GPL-3.0 | see git history for contributors
 */

package com.arturo254.opentune.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arturo254.opentune.LocalPlayerAwareWindowInsets
import com.arturo254.opentune.R
import com.arturo254.opentune.constants.PlaylistHeaderArtAlignFractionKey
import com.arturo254.opentune.constants.PlaylistHeaderArtHeightDpKey
import com.arturo254.opentune.constants.PlaylistHeaderArtSingleKey
import com.arturo254.opentune.constants.PlaylistHeaderArtSizeDpKey
import com.arturo254.opentune.constants.PlaylistHeaderArtTopOffsetDpKey
import com.arturo254.opentune.constants.PlaylistHeaderMetaBiasKey
import com.arturo254.opentune.constants.PlaylistHeaderMetaOffsetYDpKey
import com.arturo254.opentune.constants.PlaylistHeaderTitleBiasKey
import com.arturo254.opentune.constants.PlaylistHeaderTitleMarqueeKey
import com.arturo254.opentune.constants.PlaylistHeaderTitleMaxLinesKey
import com.arturo254.opentune.constants.PlaylistHeaderTitleOffsetYDpKey
import com.arturo254.opentune.constants.PlaylistHeaderTitleWidthDpKey
import com.arturo254.opentune.constants.PlaylistUiCustomLayoutEnabledKey
import com.arturo254.opentune.constants.PlaylistUiCustomLayoutJsonKey
import com.arturo254.opentune.ui.component.IconButton
import com.arturo254.opentune.ui.component.PLAYLIST_UI_GRID_DP
import com.arturo254.opentune.ui.component.PlaylistArtGridMode
import com.arturo254.opentune.ui.component.PlaylistUiActionType
import com.arturo254.opentune.ui.component.PlaylistUiButtonStyle
import com.arturo254.opentune.ui.component.PlaylistUiElement
import com.arturo254.opentune.ui.component.PlaylistUiElementContent
import com.arturo254.opentune.ui.component.PlaylistUiLayoutCodec
import com.arturo254.opentune.ui.component.defaultPlaylistUiElements
import com.arturo254.opentune.ui.component.resolveCollisionFreeLayoutDp
import com.arturo254.opentune.ui.component.resolvePlaylistArtGridMode
import com.arturo254.opentune.ui.component.snapPlaylistArtSizeDp
import com.arturo254.opentune.ui.component.snapToGridDp
import com.arturo254.opentune.ui.component.snapToHalfGridDp
import com.arturo254.opentune.ui.utils.backToMain
import com.arturo254.opentune.utils.rememberPreference
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CustomizePlaylistUiScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val (customEnabled, onCustomEnabledChange) = rememberPreference(
        key = PlaylistUiCustomLayoutEnabledKey,
        defaultValue = false,
    )
    val (savedJson, onSavedJsonChange) = rememberPreference(
        key = PlaylistUiCustomLayoutJsonKey,
        defaultValue = "",
    )
    val (headerArtSingle, onHeaderArtSingleChange) = rememberPreference(
        key = PlaylistHeaderArtSingleKey,
        defaultValue = false,
    )
    val (headerArtSizeDp, onHeaderArtSizeDpChange) = rememberPreference(
        key = PlaylistHeaderArtSizeDpKey,
        defaultValue = 280f,
    )
    val (headerArtHeightDp, onHeaderArtHeightDpChange) = rememberPreference(
        key = PlaylistHeaderArtHeightDpKey,
        defaultValue = 280f,
    )
    val (headerArtAlignFraction, onHeaderArtAlignFractionChange) = rememberPreference(
        key = PlaylistHeaderArtAlignFractionKey,
        defaultValue = 0.5f,
    )
    val (headerArtTopOffsetDp, onHeaderArtTopOffsetDpChange) = rememberPreference(
        key = PlaylistHeaderArtTopOffsetDpKey,
        defaultValue = 8f,
    )
    val (headerTitleBias, onHeaderTitleBiasChange) = rememberPreference(
        key = PlaylistHeaderTitleBiasKey,
        defaultValue = 0.5f,
    )
    val (headerTitleOffsetYDp, onHeaderTitleOffsetYDpChange) = rememberPreference(
        key = PlaylistHeaderTitleOffsetYDpKey,
        defaultValue = 0f,
    )
    val (headerTitleWidthDp, onHeaderTitleWidthDpChange) = rememberPreference(
        key = PlaylistHeaderTitleWidthDpKey,
        defaultValue = 280f,
    )
    val (headerTitleMaxLines, onHeaderTitleMaxLinesChange) = rememberPreference(
        key = PlaylistHeaderTitleMaxLinesKey,
        defaultValue = 2,
    )
    val (headerTitleMarquee, onHeaderTitleMarqueeChange) = rememberPreference(
        key = PlaylistHeaderTitleMarqueeKey,
        defaultValue = false,
    )
    val (headerMetaBias, onHeaderMetaBiasChange) = rememberPreference(
        key = PlaylistHeaderMetaBiasKey,
        defaultValue = 0.5f,
    )
    val (headerMetaOffsetYDp, onHeaderMetaOffsetYDpChange) = rememberPreference(
        key = PlaylistHeaderMetaOffsetYDpKey,
        defaultValue = 0f,
    )

    val elements = remember {
        mutableStateListOf<PlaylistUiElement>().apply {
            addAll(PlaylistUiLayoutCodec.decode(savedJson))
        }
    }

    var selectedId by remember { mutableStateOf<String?>(null) }
    var contextMenuElementId by remember { mutableStateOf<String?>(null) }
    var showArtContextMenu by remember { mutableStateOf(false) }
    var showTitleContextMenu by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var draggingToTopBar by remember { mutableStateOf(false) }
    var isAnyDragging by remember { mutableStateOf(false) }
    val editorScrollState = rememberScrollState()

    fun updateElement(id: String, transform: (PlaylistUiElement) -> PlaylistUiElement) {
        val index = elements.indexOfFirst { it.id == id }
        if (index >= 0) {
            elements[index] = transform(elements[index])
        }
    }

    val sampleColors = listOf(
        Color(0xFF4F6D7A),
        Color(0xFFC06C84),
        Color(0xFF6C5B7B),
        Color(0xFF355C7D),
    )

    val topBarItems = elements.filter { it.inTopBar && it.type != PlaylistUiActionType.SPACER }
    val bodyElements = elements.filter { !it.inTopBar }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (draggingToTopBar) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    } else {
                        Color.Transparent
                    },
                ),
                navigationIcon = {
                    IconButton(
                        onClick = navController::navigateUp,
                        onLongClick = navController::backToMain,
                    ) {
                        Icon(
                            painterResource(R.drawable.arrow_back),
                            contentDescription = null,
                        )
                    }
                },
                title = {
                    // Seamless live Top Bar slot between Back and Search
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                    ) {
                        if (draggingToTopBar) {
                            Text(
                                text = "Drop for Top Bar",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        topBarItems.forEach { topEl ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (topEl.useMonet) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier.clickable {
                                    updateElement(topEl.id) { it.copy(inTopBar = false) }
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(topEl.type.iconRes),
                                        contentDescription = topEl.type.label,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    if (topEl.style != PlaylistUiButtonStyle.ICON_ONLY) {
                                        Spacer(Modifier.width(4.dp))
                                        Text(topEl.type.label, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAddDialog = true },
                        onLongClick = {},
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add),
                            contentDescription = "Add button or space",
                        )
                    }
                    TextButton(
                        onClick = {
                            onSavedJsonChange(PlaylistUiLayoutCodec.encode(elements.toList()))
                            onCustomEnabledChange(true)
                            Toast.makeText(context, "Playlist UI layout saved", Toast.LENGTH_SHORT).show()
                        },
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = {},
                        onLongClick = {},
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = null,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            sampleColors[0].copy(alpha = 0.28f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                ),
        ) {
            // Subtle always-visible 10dp alignment grid across the whole editor
            val bgGridStepPx = with(density) { PLAYLIST_UI_GRID_DP.dp.toPx() }
            val bgGridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                var gx = 0f
                while (gx <= size.width) {
                    drawLine(bgGridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += bgGridStepPx
                }
                var gy = 0f
                while (gy <= size.height) {
                    drawLine(bgGridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += bgGridStepPx
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(
                        LocalPlayerAwareWindowInsets.current.only(
                            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                        )
                    )
                    .verticalScroll(editorScrollState, enabled = !isAnyDragging)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            selectedId = null
                            contextMenuElementId = null
                            showArtContextMenu = false
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Playlist Header Art (hold for menu, hold & drag to move!)
                var artDragDelta by remember { mutableStateOf(Offset.Zero) }
                val animatedArtDrag by animateOffsetAsState(
                    targetValue = artDragDelta,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "headerArtDrag",
                )
                val artAlign = BiasAlignment(
                    horizontalBias = ((headerArtAlignFraction * 2f) - 1f).coerceIn(-1f, 1f),
                    verticalBias = 0f,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            top = headerArtTopOffsetDp.dp,
                            bottom = 4.dp,
                        ),
                    contentAlignment = artAlign,
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(animatedArtDrag.x.roundToInt(), animatedArtDrag.y.roundToInt()) }
                            .pointerInput(headerArtAlignFraction, headerArtTopOffsetDp) {
                                var moved = 0f
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        showArtContextMenu = true
                                        isAnyDragging = true
                                        moved = 0f
                                        artDragDelta = Offset.Zero
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        moved += abs(amount.x) + abs(amount.y)
                                        if (moved > 8f) showArtContextMenu = false
                                        artDragDelta += amount
                                    },
                                    onDragEnd = {
                                        isAnyDragging = false
                                        if (moved > 8f) {
                                            val dxDp = with(density) { artDragDelta.x.toDp().value }
                                            val dyDp = with(density) { artDragDelta.y.toDp().value }
                                            val nextAlign = (headerArtAlignFraction + (dxDp / 180f)).coerceIn(0f, 1f)
                                            val nextTop = snapToGridDp((headerArtTopOffsetDp + dyDp).coerceIn(0f, 160f))
                                            onHeaderArtAlignFractionChange(nextAlign)
                                            onHeaderArtTopOffsetDpChange(nextTop)
                                        }
                                        artDragDelta = Offset.Zero
                                    },
                                    onDragCancel = {
                                        isAnyDragging = false
                                        artDragDelta = Offset.Zero
                                    },
                                )
                            },
                    ) {
                        val artGridMode = resolvePlaylistArtGridMode(headerArtSizeDp, headerArtHeightDp)
                        Surface(
                            modifier = Modifier
                                .size(
                                    width = headerArtSizeDp.coerceIn(100f, 360f).dp,
                                    height = headerArtHeightDp.coerceIn(80f, 360f).dp,
                                )
                                .shadow(
                                    elevation = 24.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    spotColor = sampleColors[0].copy(alpha = 0.5f),
                                ),
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            if (headerArtSingle) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(sampleColors[0]),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Sample Art 1",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                }
                            } else {
                                when (artGridMode) {
                                    PlaylistArtGridMode.MATRIX_2X1 -> {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            listOf("Art 1", "Art 2").forEachIndexed { i, label ->
                                                Box(
                                                    modifier = Modifier.weight(1f).fillMaxSize().background(sampleColors[i]),
                                                    contentAlignment = Alignment.Center,
                                                ) { Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White) }
                                            }
                                        }
                                    }
                                    PlaylistArtGridMode.MATRIX_1X2 -> {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            listOf("Art 1", "Art 2").forEachIndexed { i, label ->
                                                Box(
                                                    modifier = Modifier.weight(1f).fillMaxWidth().background(sampleColors[i]),
                                                    contentAlignment = Alignment.Center,
                                                ) { Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White) }
                                            }
                                        }
                                    }
                                    PlaylistArtGridMode.MATRIX_2X2 -> {
                                        val labels = listOf("Art 1", "Art 2", "Art 3", "Art 4")
                                        val alignments = listOf(
                                            Alignment.TopStart,
                                            Alignment.TopEnd,
                                            Alignment.BottomStart,
                                            Alignment.BottomEnd,
                                        )
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            alignments.forEachIndexed { index, alignment ->
                                                Box(
                                                    modifier = Modifier
                                                        .align(alignment)
                                                        .fillMaxSize(0.5f)
                                                        .background(sampleColors[index]),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(labels[index], style = MaterialTheme.typography.labelMedium, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Corner resize handle on Header Art (larger 28dp touch target, locks scroll while resizing)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 10.dp, y = 10.dp)
                                .size(28.dp)
                                .pointerInput(headerArtSizeDp, headerArtHeightDp) {
                                    var w = headerArtSizeDp
                                    var h = headerArtHeightDp
                                    detectDragGestures(
                                        onDragStart = {
                                            isAnyDragging = true
                                            w = headerArtSizeDp
                                            h = headerArtHeightDp
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            w = (w + with(density) { amount.x.toDp().value }).coerceIn(100f, 360f)
                                            h = (h + with(density) { amount.y.toDp().value }).coerceIn(80f, 360f)
                                            onHeaderArtSizeDpChange(w)
                                            onHeaderArtHeightDpChange(h)
                                        },
                                        onDragEnd = {
                                            isAnyDragging = false
                                            val (snappedW, snappedH) = snapPlaylistArtSizeDp(w, h)
                                            onHeaderArtSizeDpChange(snappedW)
                                            onHeaderArtHeightDpChange(snappedH)
                                        },
                                        onDragCancel = {
                                            isAnyDragging = false
                                        },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            )
                        }

                        // Art Context Menu (shown on hold)
                        DropdownMenu(
                            expanded = showArtContextMenu,
                            onDismissRequest = { showArtContextMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Art Mode: 2x2 Matrix") },
                                leadingIcon = { if (!headerArtSingle) Icon(painterResource(R.drawable.check), null) },
                                onClick = {
                                    onHeaderArtSingleChange(false)
                                    showArtContextMenu = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Art Mode: Single Art") },
                                leadingIcon = { if (headerArtSingle) Icon(painterResource(R.drawable.check), null) },
                                onClick = {
                                    onHeaderArtSingleChange(true)
                                    showArtContextMenu = false
                                },
                            )
                            HorizontalDivider()
                            listOf(180f to "Small (180dp)", 240f to "Medium (240dp)", 280f to "Large (280dp)", 340f to "Full (340dp)").forEach { (sz, label) ->
                                DropdownMenuItem(
                                    text = { Text("Size: $label") },
                                    leadingIcon = { if (headerArtSizeDp.roundToInt() == sz.roundToInt()) Icon(painterResource(R.drawable.check), null) },
                                    onClick = {
                                        onHeaderArtSizeDpChange(sz)
                                        onHeaderArtHeightDpChange(sz)
                                        showArtContextMenu = false
                                    },
                                )
                            }
                            HorizontalDivider()
                            listOf(0f to "Left", 0.5f to "Center", 1f to "Right").forEach { (frac, label) ->
                                DropdownMenuItem(
                                    text = { Text("Position: $label") },
                                    leadingIcon = { if (abs(headerArtAlignFraction - frac) < 0.1f) Icon(painterResource(R.drawable.check), null) },
                                    onClick = {
                                        onHeaderArtAlignFractionChange(frac)
                                        showArtContextMenu = false
                                    },
                                )
                            }
                            HorizontalDivider()
                            listOf(8f to "Compact (8dp)", 24f to "Normal (24dp)", 48f to "Low (48dp)").forEach { (off, label) ->
                                DropdownMenuItem(
                                    text = { Text("Top Offset: $label") },
                                    leadingIcon = { if (abs(headerArtTopOffsetDp - off) < 4f) Icon(painterResource(R.drawable.check), null) },
                                    onClick = {
                                        onHeaderArtTopOffsetDpChange(off)
                                        showArtContextMenu = false
                                    },
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Reset Art") },
                                onClick = {
                                    onHeaderArtSingleChange(false)
                                    onHeaderArtSizeDpChange(280f)
                                    onHeaderArtHeightDpChange(280f)
                                    onHeaderArtAlignFractionChange(0.5f)
                                    onHeaderArtTopOffsetDpChange(8f)
                                    showArtContextMenu = false
                                },
                            )
                        }
                    }
                }

                // Real Playlist Name (dotted border, corner resize handle snapping 1/2/3/4 lines, hold menu for marquee/multi-line, drag to move!)
                var titleDragDelta by remember { mutableStateOf(Offset.Zero) }
                val animatedTitleDrag by animateOffsetAsState(
                    targetValue = titleDragDelta,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "headerTitleDrag",
                )
                val titleDashColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                val titleDashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                val titleHeightDp = (if (headerTitleMarquee) 1 else headerTitleMaxLines.coerceIn(1, 4)) * 32f
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .offset(y = headerTitleOffsetYDp.dp),
                    contentAlignment = BiasAlignment(((headerTitleBias * 2f) - 1f).coerceIn(-1f, 1f), 0f),
                ) {
                    val maxAvailableTitleWidthDp = (maxWidth.value - 4f).coerceAtLeast(120f)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(animatedTitleDrag.x.roundToInt(), animatedTitleDrag.y.roundToInt()) }
                            .width(headerTitleWidthDp.coerceIn(120f, maxAvailableTitleWidthDp).dp)
                            .height(titleHeightDp.dp)
                            .drawBehind {
                                val padPx = 2.dp.toPx()
                                drawRoundRect(
                                    color = titleDashColor,
                                    topLeft = Offset(-padPx, -padPx),
                                    size = androidx.compose.ui.geometry.Size(size.width + padPx * 2f, size.height + padPx * 2f),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                    style = Stroke(width = 1.6f, pathEffect = titleDashEffect),
                                )
                            }
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .pointerInput(headerTitleBias, headerTitleOffsetYDp) {
                                var moved = 0f
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        showTitleContextMenu = true
                                        isAnyDragging = true
                                        moved = 0f
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        moved += abs(amount.x) + abs(amount.y)
                                        if (moved > 8f) showTitleContextMenu = false
                                        titleDragDelta += amount
                                    },
                                    onDragEnd = {
                                        isAnyDragging = false
                                        if (moved > 8f) {
                                            val dxDp = with(density) { titleDragDelta.x.toDp().value }
                                            val dyDp = with(density) { titleDragDelta.y.toDp().value }
                                            onHeaderTitleBiasChange((headerTitleBias + (dxDp / 180f)).coerceIn(0f, 1f))
                                            onHeaderTitleOffsetYDpChange(snapToHalfGridDp((headerTitleOffsetYDp + dyDp).coerceIn(-80f, 80f)))
                                        }
                                        titleDragDelta = Offset.Zero
                                    },
                                    onDragCancel = {
                                        isAnyDragging = false
                                        titleDragDelta = Offset.Zero
                                    },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Sample Playlist Name",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = if (headerTitleMarquee) 1 else headerTitleMaxLines.coerceIn(1, 4),
                            modifier = Modifier
                                .fillMaxWidth()
                                .let { if (headerTitleMarquee) it.basicMarquee() else it },
                        )

                        // Corner resize handle for title box (width snaps at 5dp, height snaps to 1..4 lines)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 12.dp, y = 12.dp)
                                .size(24.dp)
                                .pointerInput(headerTitleWidthDp, titleHeightDp) {
                                    var w = headerTitleWidthDp
                                    var h = titleHeightDp
                                    detectDragGestures(
                                        onDragStart = {
                                            isAnyDragging = true
                                            w = headerTitleWidthDp
                                            h = titleHeightDp
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            w = (w + with(density) { amount.x.toDp().value }).coerceIn(120f, 360f)
                                            h = (h + with(density) { amount.y.toDp().value }).coerceIn(28f, 140f)
                                            onHeaderTitleWidthDpChange(snapToHalfGridDp(w))
                                            val snappedLines = (h / 32f).roundToInt().coerceIn(1, 4)
                                            onHeaderTitleMaxLinesChange(snappedLines)
                                            if (snappedLines > 1) onHeaderTitleMarqueeChange(false)
                                        },
                                        onDragEnd = { isAnyDragging = false },
                                        onDragCancel = { isAnyDragging = false },
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            )
                        }

                        DropdownMenu(
                            expanded = showTitleContextMenu,
                            onDismissRequest = { showTitleContextMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Mode: 1-line scrolling (marquee)") },
                                leadingIcon = { if (headerTitleMarquee) Icon(painterResource(R.drawable.check), null) },
                                onClick = {
                                    onHeaderTitleMarqueeChange(true)
                                    onHeaderTitleMaxLinesChange(1)
                                    showTitleContextMenu = false
                                },
                            )
                            listOf(1, 2, 3, 4).forEach { lines ->
                                DropdownMenuItem(
                                    text = { Text("Mode: $lines line${if (lines > 1) "s" else ""} (no scroll)") },
                                    leadingIcon = {
                                        if (!headerTitleMarquee && headerTitleMaxLines == lines) {
                                            Icon(painterResource(R.drawable.check), null)
                                        }
                                    },
                                    onClick = {
                                        onHeaderTitleMarqueeChange(false)
                                        onHeaderTitleMaxLinesChange(lines)
                                        showTitleContextMenu = false
                                    },
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Reset Title") },
                                onClick = {
                                    onHeaderTitleMarqueeChange(false)
                                    onHeaderTitleMaxLinesChange(2)
                                    onHeaderTitleWidthDpChange(280f)
                                    onHeaderTitleBiasChange(0.5f)
                                    onHeaderTitleOffsetYDpChange(0f)
                                    showTitleContextMenu = false
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                // Song Count & Total Time (hold & drag to move!)
                var metaDragDelta by remember { mutableStateOf(Offset.Zero) }
                val animatedMetaDrag by animateOffsetAsState(
                    targetValue = metaDragDelta,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "headerMetaDrag",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .offset(y = headerMetaOffsetYDp.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "4 songs • 14 min",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(animatedMetaDrag.x.roundToInt(), animatedMetaDrag.y.roundToInt()) }
                            .pointerInput(headerMetaBias, headerMetaOffsetYDp) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { isAnyDragging = true },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        metaDragDelta += amount
                                    },
                                    onDragEnd = {
                                        isAnyDragging = false
                                        val dxDp = with(density) { metaDragDelta.x.toDp().value }
                                        val dyDp = with(density) { metaDragDelta.y.toDp().value }
                                        onHeaderMetaBiasChange((headerMetaBias + (dxDp / 180f)).coerceIn(0f, 1f))
                                        onHeaderMetaOffsetYDpChange(snapToGridDp((headerMetaOffsetYDp + dyDp).coerceIn(-80f, 80f)))
                                        metaDragDelta = Offset.Zero
                                    },
                                    onDragCancel = {
                                        isAnyDragging = false
                                        metaDragDelta = Offset.Zero
                                    },
                                )
                            },
                    )
                }

                // Action Buttons Area directly flush with no extra spacer (use Space element to add gaps)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    val canvasWidthDp = maxWidth.value
                    val resolvedPositions = resolveCollisionFreeLayoutDp(bodyElements, canvasWidthDp)
                    val totalHeightDp = (bodyElements.maxOfOrNull { el ->
                        (resolvedPositions[el.id]?.y ?: 0f) + el.heightDp
                    } ?: 48f).coerceAtLeast(48f)
                    val gridStepPx = with(density) { PLAYLIST_UI_GRID_DP.dp.toPx() }
                    val dotColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(totalHeightDp.dp),
                    ) {
                        if (isAnyDragging || selectedId != null) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                var x = 0f
                                while (x <= size.width) {
                                    var y = 0f
                                    while (y <= size.height) {
                                        drawCircle(color = dotColor, radius = 1.6f, center = Offset(x, y))
                                        y += gridStepPx
                                    }
                                    x += gridStepPx
                                }
                            }
                        }

                        bodyElements.forEach { element ->
                            key(element.id) {
                                val isSelected = selectedId == element.id
                                val isMenuOpen = contextMenuElementId == element.id

                                val elemWidthPx = with(density) { element.widthDp.dp.toPx() }
                                val elemHeightPx = with(density) { element.heightDp.dp.toPx() }
                                val maxX = (with(density) { canvasWidthDp.dp.toPx() } - elemWidthPx).coerceAtLeast(0f)
                                val maxY = (with(density) { totalHeightDp.dp.toPx() } - elemHeightPx).coerceAtLeast(0f)

                                val resolvedPosDp = resolvedPositions[element.id] ?: Offset.Zero
                                val resolvedPosPx = Offset(
                                    x = with(density) { resolvedPosDp.x.dp.toPx() },
                                    y = with(density) { resolvedPosDp.y.dp.toPx() },
                                )

                                var isDragging by remember { mutableStateOf(false) }
                                var dragOffset by remember { mutableStateOf(resolvedPosPx) }

                                val animatedOffset by animateOffsetAsState(
                                    targetValue = if (isDragging) dragOffset else resolvedPosPx,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                    label = "playlistElementSpring",
                                )

                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                x = animatedOffset.x.roundToInt(),
                                                y = animatedOffset.y.roundToInt(),
                                            )
                                        }
                                        .pointerInput(element.id, maxX, maxY) {
                                            detectTapGestures(
                                                onTap = {
                                                    selectedId = element.id
                                                    contextMenuElementId = null
                                                },
                                            )
                                        }
                                        .pointerInput(element.id, maxX, maxY) {
                                            var totalMoved = 0f
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    selectedId = element.id
                                                    contextMenuElementId = element.id
                                                    isDragging = true
                                                    isAnyDragging = true
                                                    totalMoved = 0f
                                                    dragOffset = resolvedPosPx
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    totalMoved += abs(dragAmount.x) + abs(dragAmount.y)
                                                    if (totalMoved > 8f && contextMenuElementId == element.id) {
                                                        contextMenuElementId = null
                                                    }
                                                    val nextY = (dragOffset.y + dragAmount.y).coerceIn(-400f, maxY + 40f)
                                                    dragOffset = Offset(
                                                        x = (dragOffset.x + dragAmount.x).coerceIn(0f, maxX),
                                                        y = nextY,
                                                    )
                                                    draggingToTopBar = element.type != PlaylistUiActionType.SPACER && nextY < -140f
                                                },
                                                onDragEnd = {
                                                    val dropIntoTopBar = element.type != PlaylistUiActionType.SPACER && dragOffset.y < -140f
                                                    draggingToTopBar = false
                                                    isDragging = false
                                                    isAnyDragging = false
                                                    if (dropIntoTopBar) {
                                                        updateElement(element.id) { it.copy(inTopBar = true) }
                                                    } else if (totalMoved > 8f) {
                                                        val snappedXDp = snapToGridDp(with(density) { dragOffset.x.toDp().value })
                                                        val snappedYDp = snapToGridDp(with(density) { dragOffset.y.coerceAtLeast(0f).toDp().value })
                                                        val maxXDp = (canvasWidthDp - element.widthDp).coerceAtLeast(0f)
                                                        updateElement(element.id) {
                                                            it.copy(
                                                                xFraction = if (maxXDp > 0f) (snappedXDp / maxXDp).coerceIn(0f, 1f) else 0f,
                                                                yFraction = (snappedYDp / 180f).coerceIn(0f, 1f),
                                                            )
                                                        }
                                                    }
                                                },
                                                onDragCancel = {
                                                    draggingToTopBar = false
                                                    isDragging = false
                                                    isAnyDragging = false
                                                },
                                            )
                                        },
                                ) {
                                    PlaylistUiElementContent(
                                        element = element,
                                        isEditMode = true,
                                        isSelected = isSelected,
                                    )

                                    if (isSelected) {
                                        val handleSize = 14.dp
                                        val handleColor = MaterialTheme.colorScheme.primary
                                        listOf(
                                            Alignment.TopStart to (-5).dp to (-5).dp to (-1f to -1f),
                                            Alignment.TopEnd to 5.dp to (-5).dp to (1f to -1f),
                                            Alignment.BottomStart to (-5).dp to 5.dp to (-1f to 1f),
                                            Alignment.BottomEnd to 5.dp to 5.dp to (1f to 1f),
                                        ).forEach { (alignX, dir) ->
                                            val (alignAndX, oy) = alignX
                                            val (alignment, ox) = alignAndX
                                            val (dxSign, dySign) = dir
                                            Box(
                                                modifier = Modifier
                                                    .align(alignment)
                                                    .offset(x = ox, y = oy)
                                                    .size(handleSize)
                                                    .clip(CircleShape)
                                                    .background(handleColor)
                                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                                    .pointerInput(element.id) {
                                                        detectDragGestures { change, dragAmount ->
                                                            change.consume()
                                                            val dwDp = with(density) { (dragAmount.x * dxSign).toDp().value }
                                                            val dhDp = with(density) { (dragAmount.y * dySign).toDp().value }
                                                            updateElement(element.id) {
                                                                it.copy(
                                                                    widthDp = snapToHalfGridDp((it.widthDp + dwDp).coerceIn(36f, 320f)),
                                                                    heightDp = snapToHalfGridDp((it.heightDp + dhDp).coerceIn(32f, 160f)),
                                                                )
                                                            }
                                                        }
                                                    },
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = isMenuOpen,
                                        onDismissRequest = { contextMenuElementId = null },
                                    ) {
                                        if (element.type != PlaylistUiActionType.SPACER) {
                                            DropdownMenuItem(
                                                text = { Text("Type: Icon only") },
                                                leadingIcon = { if (element.style == PlaylistUiButtonStyle.ICON_ONLY) Icon(painterResource(R.drawable.check), null) },
                                                onClick = {
                                                    updateElement(element.id) { it.copy(style = PlaylistUiButtonStyle.ICON_ONLY, widthDp = 48f, heightDp = 48f) }
                                                    contextMenuElementId = null
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Type: Icon + name (1 line)") },
                                                leadingIcon = { if (element.style == PlaylistUiButtonStyle.ICON_TEXT_ROW) Icon(painterResource(R.drawable.check), null) },
                                                onClick = {
                                                    updateElement(element.id) { it.copy(style = PlaylistUiButtonStyle.ICON_TEXT_ROW, widthDp = maxOf(it.widthDp, 112f), heightDp = 48f) }
                                                    contextMenuElementId = null
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Type: Icon + name (column)") },
                                                leadingIcon = { if (element.style == PlaylistUiButtonStyle.ICON_TEXT_COLUMN) Icon(painterResource(R.drawable.check), null) },
                                                onClick = {
                                                    updateElement(element.id) { it.copy(style = PlaylistUiButtonStyle.ICON_TEXT_COLUMN, widthDp = maxOf(it.widthDp, 72f), heightDp = maxOf(it.heightDp, 64f)) }
                                                    contextMenuElementId = null
                                                },
                                            )
                                            HorizontalDivider()
                                            DropdownMenuItem(
                                                text = { Text(if (element.useMonet) "Monet: On" else "Monet: Off") },
                                                leadingIcon = { Icon(painterResource(R.drawable.palette), null) },
                                                onClick = {
                                                    updateElement(element.id) { it.copy(useMonet = !it.useMonet) }
                                                    contextMenuElementId = null
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Move to Top Bar") },
                                                onClick = {
                                                    updateElement(element.id) { it.copy(inTopBar = true) }
                                                    contextMenuElementId = null
                                                },
                                            )
                                            HorizontalDivider()
                                        }
                                        DropdownMenuItem(
                                            text = { Text("Remove", color = MaterialTheme.colorScheme.error) },
                                            leadingIcon = { Icon(painterResource(R.drawable.delete), null, tint = MaterialTheme.colorScheme.error) },
                                            onClick = {
                                                elements.removeAll { it.id == element.id }
                                                if (selectedId == element.id) selectedId = null
                                                contextMenuElementId = null
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Real Seamless Song List (Sample Songs 1–4) flushed directly beneath action area
                listOf(
                    "Sample Song 1" to "Sample Artist • Sample Album",
                    "Sample Song 2" to "Sample Artist • Sample Album",
                    "Sample Song 3" to "Sample Artist • Sample Album",
                    "Sample Song 4" to "Sample Artist • Sample Album",
                ).forEachIndexed { idx, (title, subtitle) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(sampleColors[idx]),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            painter = painterResource(R.drawable.more_vert),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Subtle bottom controls bar (enable toggle + reset)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = customEnabled,
                            onCheckedChange = onCustomEnabledChange,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Enabled",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    TextButton(
                        onClick = {
                            elements.clear()
                            elements.addAll(defaultPlaylistUiElements())
                            selectedId = null
                            contextMenuElementId = null
                        },
                    ) {
                        Text("Reset Buttons")
                    }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add button or space") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PlaylistUiActionType.entries.forEach { actionType ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val newElement = PlaylistUiElement(
                                        type = actionType,
                                        style = PlaylistUiButtonStyle.ICON_ONLY,
                                        useMonet = actionType == PlaylistUiActionType.PLAY ||
                                            actionType == PlaylistUiActionType.SHUFFLE,
                                        xFraction = 0.4f,
                                        yFraction = 0.55f,
                                        widthDp = if (actionType == PlaylistUiActionType.SPACER) 64f else 48f,
                                        heightDp = 48f,
                                    )
                                    elements.add(newElement)
                                    selectedId = newElement.id
                                    showAddDialog = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(actionType.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = actionType.label,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Close")
                }
            },
        )
    }
}
