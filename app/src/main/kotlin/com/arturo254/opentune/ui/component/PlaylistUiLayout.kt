/*
 * OpenTune Project Original (2026)
 * Arturo254 (github.com/Arturo254)
 * Licensed Under GPL-3.0 | see git history for contributors
 */

package com.arturo254.opentune.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.arturo254.opentune.R
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.roundToInt

enum class PlaylistUiActionType(
    val label: String,
    @DrawableRes val iconRes: Int,
) {
    PLAY("Play", R.drawable.play),
    SHUFFLE("Shuffle", R.drawable.shuffle),
    RADIO("Radio", R.drawable.radio),
    DOWNLOAD("Download", R.drawable.download),
    ADD_TO_QUEUE("Queue", R.drawable.queue_music),
    LIKE("Like", R.drawable.favorite_border),
    SEARCH("Search", R.drawable.search),
    EDIT("Edit", R.drawable.edit),
    SYNC("Sync", R.drawable.sync),
    MORE("More", R.drawable.more_vert),
    SPACER("Space", R.drawable.add),
}

enum class PlaylistUiButtonStyle(val label: String) {
    ICON_ONLY("Icon only"),
    ICON_TEXT_ROW("Icon + name (1 line)"),
    ICON_TEXT_COLUMN("Icon + name (column)"),
}

data class PlaylistUiElement(
    val id: String = UUID.randomUUID().toString(),
    val type: PlaylistUiActionType,
    val style: PlaylistUiButtonStyle = PlaylistUiButtonStyle.ICON_ONLY,
    val useMonet: Boolean = true,
    val xFraction: Float = 0.0f,
    val yFraction: Float = 0.0f,
    val widthDp: Float = 56f,
    val heightDp: Float = 48f,
    val inTopBar: Boolean = false,
)

const val PLAYLIST_UI_GRID_DP = 10f
const val PLAYLIST_UI_RESIZE_SNAP_DP = 5f
const val PLAYLIST_UI_GAP_DP = 8f
const val PLAYLIST_UI_MIN_GAP_DP = 2f

fun snapToHalfGridDp(valueDp: Float, stepDp: Float = PLAYLIST_UI_RESIZE_SNAP_DP): Float =
    (valueDp / stepDp).roundToInt() * stepDp

enum class PlaylistArtGridMode {
    MATRIX_2X2,
    MATRIX_2X1,
    MATRIX_1X2,
}

/**
 * Resolves the square-tile grid mode from desired width and height:
 * - Wide (w / h >= 1.45): 2x1 horizontal pair of square covers
 * - Tall (w / h <= 0.69): 1x2 vertical pair of square covers
 * - Otherwise: 2x2 square grid
 */
fun resolvePlaylistArtGridMode(widthDp: Float, heightDp: Float): PlaylistArtGridMode {
    val safeH = heightDp.coerceAtLeast(1f)
    val ratio = widthDp / safeH
    return when {
        ratio >= 1.45f -> PlaylistArtGridMode.MATRIX_2X1
        ratio <= 0.69f -> PlaylistArtGridMode.MATRIX_1X2
        else -> PlaylistArtGridMode.MATRIX_2X2
    }
}

/**
 * Snaps (widthDp, heightDp) to an exact square-tile ratio for the chosen grid mode.
 */
fun snapPlaylistArtSizeDp(widthDp: Float, heightDp: Float): Pair<Float, Float> {
    val w = snapToHalfGridDp(widthDp).coerceIn(100f, 360f)
    val h = snapToHalfGridDp(heightDp).coerceIn(100f, 360f)
    return when (resolvePlaylistArtGridMode(w, h)) {
        PlaylistArtGridMode.MATRIX_2X1 -> w to snapToHalfGridDp((w / 2f).coerceIn(80f, 180f))
        PlaylistArtGridMode.MATRIX_1X2 -> snapToHalfGridDp((h / 2f).coerceIn(80f, 180f)) to h
        PlaylistArtGridMode.MATRIX_2X2 -> {
            val side = snapToHalfGridDp(((w + h) / 2f).coerceIn(120f, 360f))
            side to side
        }
    }
}

fun snapToGridDp(valueDp: Float, gridDp: Float = PLAYLIST_UI_GRID_DP): Float =
    (valueDp / gridDp).roundToInt() * gridDp

/**
 * Collision-aware skyline layout resolver.
 * Each element keeps its horizontal position and width, and is placed at the highest Y
 * that does not collide with any overlapping element above it (respecting [gapDp]),
 * instead of forcing unrelated columns onto the same tall row baseline.
 */
fun resolveCollisionFreeLayoutDp(
    elements: List<PlaylistUiElement>,
    canvasWidthDp: Float,
    gapDp: Float = PLAYLIST_UI_GAP_DP,
): Map<String, Offset> {
    data class RectDp(val left: Float, val top: Float, val right: Float, val bottom: Float)

    val placed = ArrayList<RectDp>(elements.size)
    val positions = LinkedHashMap<String, Offset>(elements.size)

    val sorted = elements
        .filter { !it.inTopBar }
        .sortedWith(compareBy({ it.yFraction }, { it.xFraction }))

    // Adaptive gap: shrink down to PLAYLIST_UI_MIN_GAP_DP (2dp) when elements are tight horizontally
    val effectiveGapDp = if (sorted.size > 1) {
        val totalWidth = sorted.sumOf { it.widthDp.toDouble() }.toFloat()
        val approxFree = canvasWidthDp - totalWidth
        if (approxFree < gapDp) {
            (approxFree / (sorted.size - 1).coerceAtLeast(1)).coerceIn(PLAYLIST_UI_MIN_GAP_DP, gapDp)
        } else {
            gapDp
        }
    } else {
        gapDp
    }

    for (el in sorted) {
        val w = el.widthDp.coerceAtMost(canvasWidthDp.coerceAtLeast(36f))
        val h = el.heightDp
        val maxX = (canvasWidthDp - w).coerceAtLeast(0f)
        val rawX = (el.xFraction * maxX).coerceIn(0f, maxX)
        val snappedX = snapToGridDp(rawX).coerceIn(0f, maxX)

        val desiredY = snapToGridDp(el.yFraction * 180f).coerceAtLeast(0f)
        var candidateY = desiredY

        // Only push down for elements that actually overlap horizontally
        for (other in placed) {
            val overlapsX = (snappedX < other.right + effectiveGapDp) && (snappedX + w + effectiveGapDp > other.left)
            if (overlapsX && candidateY < other.bottom + effectiveGapDp && candidateY + h + effectiveGapDp > other.top) {
                candidateY = other.bottom + effectiveGapDp
            }
        }

        // Re-check once after shifting down so stacked tall items never collide
        for (other in placed) {
            val overlapsX = (snappedX < other.right + effectiveGapDp) && (snappedX + w + effectiveGapDp > other.left)
            if (overlapsX && candidateY < other.bottom + effectiveGapDp && candidateY + h + effectiveGapDp > other.top) {
                candidateY = other.bottom + effectiveGapDp
            }
        }

        placed.add(RectDp(snappedX, candidateY, snappedX + w, candidateY + h))
        positions[el.id] = Offset(snappedX, candidateY)
    }

    return positions
}

fun defaultPlaylistUiElements(): List<PlaylistUiElement> = listOf(
    PlaylistUiElement(
        id = "like",
        type = PlaylistUiActionType.LIKE,
        style = PlaylistUiButtonStyle.ICON_ONLY,
        useMonet = false,
        xFraction = 0.00f,
        yFraction = 0.15f,
        widthDp = 48f,
        heightDp = 48f,
    ),
    PlaylistUiElement(
        id = "play",
        type = PlaylistUiActionType.PLAY,
        style = PlaylistUiButtonStyle.ICON_TEXT_ROW,
        useMonet = true,
        xFraction = 0.17f,
        yFraction = 0.15f,
        widthDp = 110f,
        heightDp = 48f,
    ),
    PlaylistUiElement(
        id = "shuffle",
        type = PlaylistUiActionType.SHUFFLE,
        style = PlaylistUiButtonStyle.ICON_TEXT_ROW,
        useMonet = true,
        xFraction = 0.51f,
        yFraction = 0.15f,
        widthDp = 110f,
        heightDp = 48f,
    ),
    PlaylistUiElement(
        id = "download",
        type = PlaylistUiActionType.DOWNLOAD,
        style = PlaylistUiButtonStyle.ICON_ONLY,
        useMonet = false,
        xFraction = 0.85f,
        yFraction = 0.15f,
        widthDp = 48f,
        heightDp = 48f,
    ),
    PlaylistUiElement(
        id = "radio",
        type = PlaylistUiActionType.RADIO,
        style = PlaylistUiButtonStyle.ICON_TEXT_ROW,
        useMonet = true,
        xFraction = 0.00f,
        yFraction = 0.45f,
        widthDp = 360f,
        heightDp = 48f,
    ),
)

object PlaylistUiLayoutCodec {
    fun encode(elements: List<PlaylistUiElement>): String {
        val array = JSONArray()
        elements.forEach { el ->
            array.put(
                JSONObject().apply {
                    put("id", el.id)
                    put("type", el.type.name)
                    put("style", el.style.name)
                    put("useMonet", el.useMonet)
                    put("xFraction", el.xFraction.toDouble())
                    put("yFraction", el.yFraction.toDouble())
                    put("widthDp", el.widthDp.toDouble())
                    put("heightDp", el.heightDp.toDouble())
                    put("inTopBar", el.inTopBar)
                }
            )
        }
        return array.toString()
    }

    fun decode(json: String?): List<PlaylistUiElement> {
        if (json.isNullOrBlank()) return defaultPlaylistUiElements()
        return runCatching {
            val array = JSONArray(json)
            val result = ArrayList<PlaylistUiElement>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val type = runCatching {
                    PlaylistUiActionType.valueOf(obj.optString("type", "PLAY"))
                }.getOrDefault(PlaylistUiActionType.PLAY)
                val style = runCatching {
                    PlaylistUiButtonStyle.valueOf(obj.optString("style", "ICON_ONLY"))
                }.getOrDefault(PlaylistUiButtonStyle.ICON_ONLY)
                result.add(
                    PlaylistUiElement(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        type = type,
                        style = style,
                        useMonet = obj.optBoolean("useMonet", true),
                        xFraction = obj.optDouble("xFraction", 0.0).toFloat().coerceIn(0f, 1f),
                        yFraction = obj.optDouble("yFraction", 0.0).toFloat().coerceIn(0f, 1f),
                        widthDp = obj.optDouble("widthDp", 56.0).toFloat().coerceIn(36f, 320f),
                        heightDp = obj.optDouble("heightDp", 48.0).toFloat().coerceIn(32f, 160f),
                        inTopBar = obj.optBoolean("inTopBar", false),
                    )
                )
            }
            if (result.isEmpty()) defaultPlaylistUiElements() else result
        }.getOrDefault(defaultPlaylistUiElements())
    }
}

@Composable
fun PlaylistUiElementContent(
    element: PlaylistUiElement,
    isEditMode: Boolean = false,
    isSelected: Boolean = false,
    iconOverride: Int? = null,
    tintOverride: Color? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        element.type == PlaylistUiActionType.SPACER -> {
            if (isEditMode) MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
            else Color.Transparent
        }
        element.useMonet -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        tintOverride != null -> tintOverride
        element.useMonet -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val border = when {
        isEditMode && isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        isEditMode && element.type == PlaylistUiActionType.SPACER ->
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        else -> null
    }
    val cornerRadius = (minOf(element.widthDp, element.heightDp) / 2f).coerceIn(10f, 24f).dp
    val dashColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = border,
        modifier = modifier
            .size(width = element.widthDp.dp, height = element.heightDp.dp)
            .let { mod ->
                if (isEditMode) {
                    // Dotted outer border showing the minimum 2dp padding footprint
                    mod.drawBehind {
                        val padPx = PLAYLIST_UI_MIN_GAP_DP.dp.toPx()
                        drawRoundRect(
                            color = dashColor,
                            topLeft = Offset(-padPx, -padPx),
                            size = androidx.compose.ui.geometry.Size(size.width + padPx * 2f, size.height + padPx * 2f),
                            cornerRadius = CornerRadius(cornerRadius.toPx() + padPx, cornerRadius.toPx() + padPx),
                            style = Stroke(width = 1.6f, pathEffect = dashEffect),
                        )
                    }
                } else mod
            }
            .let { mod ->
                if (onClick != null && element.type != PlaylistUiActionType.SPACER) {
                    mod.clickable(onClick = onClick)
                } else mod
            },
    ) {
        if (element.type == PlaylistUiActionType.SPACER) {
            if (isEditMode) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Space",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        } else {
            val iconRes = iconOverride ?: element.type.iconRes
            when (element.style) {
                PlaylistUiButtonStyle.ICON_ONLY -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = element.type.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                PlaylistUiButtonStyle.ICON_TEXT_ROW -> {
                    val useTwoLines = element.widthDp < 96f
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = if (useTwoLines) 6.dp else 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = element.type.label,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(if (useTwoLines) 4.dp else 6.dp))
                        Text(
                            text = element.type.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor,
                            maxLines = if (useTwoLines) 2 else 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                PlaylistUiButtonStyle.ICON_TEXT_COLUMN -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = element.type.label,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = element.type.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistCustomActionBar(
    elements: List<PlaylistUiElement>,
    liked: Boolean = false,
    onAction: (PlaylistUiActionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        val canvasWidthDp = maxWidth.value
        val bodyElements = elements.filter { !it.inTopBar }
        val resolved = resolveCollisionFreeLayoutDp(bodyElements, canvasWidthDp)
        val totalHeightDp = bodyElements.maxOfOrNull { el ->
            val pos = resolved[el.id] ?: Offset.Zero
            pos.y + el.heightDp
        }?.coerceAtLeast(48f) ?: 48f

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeightDp.dp),
        ) {
            bodyElements.forEach { element ->
                if (element.type == PlaylistUiActionType.SPACER) return@forEach

                val posDp = resolved[element.id] ?: Offset.Zero
                val xPx = with(density) { posDp.x.dp.toPx() }.roundToInt()
                val yPx = with(density) { posDp.y.dp.toPx() }.roundToInt()

                val iconOverride = if (element.type == PlaylistUiActionType.LIKE && liked) R.drawable.favorite else null
                val tintOverride = if (element.type == PlaylistUiActionType.LIKE && liked) MaterialTheme.colorScheme.error else null

                PlaylistUiElementContent(
                    element = element,
                    isEditMode = false,
                    iconOverride = iconOverride,
                    tintOverride = tintOverride,
                    onClick = { onAction(element.type) },
                    modifier = Modifier.offset { IntOffset(xPx, yPx) },
                )
            }
        }
    }
}
