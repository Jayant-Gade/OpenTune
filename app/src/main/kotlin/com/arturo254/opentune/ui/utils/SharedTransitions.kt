/*
 * OpenTune Project Original (2026)
 * Arturo254 (github.com/Arturo254)
 * Licensed Under GPL-3.0 | see git history for contributors
 */

@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.arturo254.opentune.ui.utils

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.arturo254.opentune.constants.PlaylistHeroAnimationKey
import com.arturo254.opentune.utils.rememberPreference

const val HERO_ENTER_DURATION_MS = 380
const val HERO_EXIT_DURATION_MS = 380
const val HERO_BOUNDS_DURATION_MS = 360
const val HERO_CONTENT_ENTER_DELAY_MS = 130
const val HERO_CONTENT_ENTER_DURATION_MS = 220
const val HERO_CONTENT_EXIT_DURATION_MS = 150

private val HeroEaseCurve = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
val LocalIsRouteActive = compositionLocalOf { true }

object PlaylistHeroTransitionState {
    var activePlaylistKey by mutableStateOf<String?>(null)
    var activeSourceInstanceId by mutableStateOf<String?>(null)

    fun begin(playlistKey: String, sourceInstanceId: String) {
        activePlaylistKey = playlistKey
        activeSourceInstanceId = sourceInstanceId
    }
}

@Composable
fun Modifier.playlistArtSharedElement(
    key: String?,
    sourceInstanceId: String? = null,
    cornerRadiusDp: Float = 16f,
): Modifier {
    if (key.isNullOrBlank()) return this
    val heroEnabled by rememberPreference(PlaylistHeroAnimationKey, true)
    if (!heroEnabled) return this

    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val animatedScope = LocalAnimatedVisibilityScope.current ?: return this
    return with(sharedScope) {
        this@playlistArtSharedElement.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "playlist_art_$key"),
            animatedVisibilityScope = animatedScope,
            enter = fadeIn(tween(durationMillis = 120)),
            exit = fadeOut(tween(durationMillis = 120)),
            boundsTransform = { _, _ ->
                tween(
                    durationMillis = HERO_BOUNDS_DURATION_MS,
                    easing = HeroEaseCurve,
                )
            },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
            ),
            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(cornerRadiusDp.dp)),
            zIndexInOverlay = 10f,
            renderInOverlayDuringTransition = true,
        )
    }
}

@Composable
fun Modifier.playlistTitleSharedElement(
    key: String?,
): Modifier {
    if (key.isNullOrBlank()) return this
    val heroEnabled by rememberPreference(PlaylistHeroAnimationKey, true)
    if (!heroEnabled) return this

    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val animatedScope = LocalAnimatedVisibilityScope.current ?: return this
    return with(sharedScope) {
        this@playlistTitleSharedElement.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "playlist_title_$key"),
            animatedVisibilityScope = animatedScope,
            enter = fadeIn(tween(durationMillis = 120)),
            exit = fadeOut(tween(durationMillis = 120)),
            boundsTransform = { _, _ ->
                tween(
                    durationMillis = HERO_BOUNDS_DURATION_MS,
                    easing = HeroEaseCurve,
                )
            },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
            ),
            zIndexInOverlay = 11f,
            renderInOverlayDuringTransition = true,
        )
    }
}

/**
 * Otraku-style delayed content fade for hero transitions:
 * - On enter: waits [HERO_CONTENT_ENTER_DELAY_MS] before fading in non-hero page content
 *   so the artwork launches cleanly in front of the stationary Library without glitching.
 * - On exit: fades out non-hero page content quickly ([HERO_CONTENT_EXIT_DURATION_MS])
 *   while the artwork glides back to the Library slot in the overlay.
 */
@Composable
fun Modifier.playlistHeroLateFade(): Modifier {
    val heroEnabled by rememberPreference(PlaylistHeroAnimationKey, true)
    if (!heroEnabled) return this

    val animatedScope = LocalAnimatedVisibilityScope.current ?: return this
    val alpha by animatedScope.transition.animateFloat(
        transitionSpec = {
            when {
                EnterExitState.PreEnter isTransitioningTo EnterExitState.Visible -> {
                    tween(
                        durationMillis = HERO_CONTENT_ENTER_DURATION_MS,
                        delayMillis = HERO_CONTENT_ENTER_DELAY_MS,
                        easing = FastOutSlowInEasing,
                    )
                }
                EnterExitState.Visible isTransitioningTo EnterExitState.PostExit -> {
                    tween(
                        durationMillis = HERO_CONTENT_EXIT_DURATION_MS,
                        easing = FastOutLinearInEasing,
                    )
                }
                else -> tween(durationMillis = HERO_CONTENT_ENTER_DURATION_MS)
            }
        },
        label = "playlist_hero_late_fade",
    ) { state ->
        when (state) {
            EnterExitState.PreEnter -> 0f
            EnterExitState.Visible -> 1f
            EnterExitState.PostExit -> 0f
        }
    }

    return this.graphicsLayer { this.alpha = alpha }
}
