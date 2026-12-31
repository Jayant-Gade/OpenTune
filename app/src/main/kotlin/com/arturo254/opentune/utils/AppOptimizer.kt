/*
 * OpenTune Project Original (2026)
 * Arturo254 (github.com/Arturo254)
 * Licensed Under GPL-3.0 | see git history for contributors
 */

package com.arturo254.opentune.utils

import android.content.Context
import android.os.SystemClock
import androidx.palette.graphics.Palette
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.arturo254.opentune.constants.PlaylistUiCustomLayoutJsonKey
import com.arturo254.opentune.db.MusicDatabase
import com.arturo254.opentune.ui.component.PlaylistUiLayoutCodec
import com.arturo254.opentune.ui.theme.PlayerColorExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

data class OptimizeResult(
    val totalPlaylists: Int,
    val warmedThumbnails: Int,
    val warmedPalettes: Int,
    val elapsedMs: Long,
)

object AppOptimizer {
    private const val MAX_WARM_THUMBNAILS = 60

    /**
     * Pre-warms playlist cover thumbnails (into Coil's cache), pre-computes
     * playlist gradient palettes (into [PlayerColorExtractor]'s LRU cache),
     * and parses saved custom playlist UI layouts so opening playlists and
     * running hero transitions happen with minimal main-thread stall.
     */
    suspend fun warmUpLibrary(
        context: Context,
        database: MusicDatabase,
        fallbackColor: Int,
    ): OptimizeResult = withContext(Dispatchers.IO) {
        val startMs = SystemClock.elapsedRealtime()
        val playlists = runCatching {
            database.playlistsByCreateDateAsc().firstOrNull().orEmpty()
        }.getOrDefault(emptyList())

        val primaryThumbs = LinkedHashSet<String>()
        val extraThumbs = LinkedHashSet<String>()
        for (playlist in playlists) {
            val thumbs = playlist.thumbnails
            thumbs.firstOrNull()?.takeIf { it.isNotBlank() }?.let { primaryThumbs.add(it) }
            thumbs.drop(1).take(3).forEach { url ->
                if (url.isNotBlank()) extraThumbs.add(url)
            }
        }

        val allThumbs = (primaryThumbs + extraThumbs).take(MAX_WARM_THUMBNAILS)
        var warmedThumbnails = 0
        var warmedPalettes = 0
        val imageLoader = context.imageLoader

        for (url in allThumbs) {
            val needsPalette = url in primaryThumbs &&
                PlayerColorExtractor.getCachedGradientColors(url) == null

            val request = ImageRequest.Builder(context)
                .data(url)
                .size(PlayerColorExtractor.Config.IMAGE_SIZE, PlayerColorExtractor.Config.IMAGE_SIZE)
                .allowHardware(!needsPalette)
                .build()

            val result = runCatching { imageLoader.execute(request) }.getOrNull()
            if (result?.image != null) {
                warmedThumbnails++
                if (needsPalette) {
                    val bitmap = result.image?.toBitmap()
                    if (bitmap != null) {
                        val palette = withContext(Dispatchers.Default) {
                            runCatching {
                                Palette.from(bitmap)
                                    .maximumColorCount(PlayerColorExtractor.Config.MAX_COLOR_COUNT)
                                    .resizeBitmapArea(PlayerColorExtractor.Config.BITMAP_AREA)
                                    .generate()
                            }.getOrNull()
                        }
                        if (palette != null) {
                            val colors = PlayerColorExtractor.extractGradientColors(
                                palette = palette,
                                fallbackColor = fallbackColor,
                            )
                            PlayerColorExtractor.putCachedGradientColors(url, colors)
                            warmedPalettes++
                        }
                    }
                }
            }
        }

        // Pre-parse custom playlist layout JSON so first playlist open skips decoding
        runCatching {
            val raw = PreferenceStore.get(PlaylistUiCustomLayoutJsonKey)
            if (!raw.isNullOrBlank()) {
                PlaylistUiLayoutCodec.decode(raw)
            }
        }

        val elapsedMs = SystemClock.elapsedRealtime() - startMs
        OptimizeResult(
            totalPlaylists = playlists.size,
            warmedThumbnails = warmedThumbnails,
            warmedPalettes = warmedPalettes,
            elapsedMs = elapsedMs,
        )
    }
}
