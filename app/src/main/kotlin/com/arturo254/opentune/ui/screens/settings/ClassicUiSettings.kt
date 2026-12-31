/*
 * OpenTune Project Original (2026)
 * Arturo254 (github.com/Arturo254)
 * Licensed Under GPL-3.0 | see git history for contributors
 */

package com.arturo254.opentune.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arturo254.opentune.LocalPlayerAwareWindowInsets
import com.arturo254.opentune.R
import com.arturo254.opentune.constants.ClassicFlushedNavBarKey
import com.arturo254.opentune.constants.ClassicInlineLyricsKey
import com.arturo254.opentune.constants.NavBarShowLabelsKey
import com.arturo254.opentune.constants.PlaylistCardBackgroundDisabledIdsKey
import com.arturo254.opentune.constants.PlaylistCardBackgroundEnabledKey
import com.arturo254.opentune.constants.PlaylistHeroAnimationKey
import com.arturo254.opentune.constants.PlaylistHeroFromCardBgKey
import com.arturo254.opentune.constants.SlimNavBarKey
import com.arturo254.opentune.constants.TopBarSearchButtonKey
import com.arturo254.opentune.constants.UseNewLibraryDesignKey
import com.arturo254.opentune.ui.component.IconButton
import com.arturo254.opentune.ui.component.PreferenceEntry
import com.arturo254.opentune.ui.component.PreferenceGroupTitle
import com.arturo254.opentune.ui.component.SwitchPreference
import com.arturo254.opentune.ui.utils.backToMain
import com.arturo254.opentune.utils.rememberPreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassicUiSettings(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val context = LocalContext.current
    val (useNewLibraryDesign, onUseNewLibraryDesignChange) = rememberPreference(
        key = UseNewLibraryDesignKey,
        defaultValue = false,
    )
    val (playlistCardBgEnabled, onPlaylistCardBgEnabledChange) = rememberPreference(
        key = PlaylistCardBackgroundEnabledKey,
        defaultValue = true,
    )
    val (disabledBgIds, onDisabledBgIdsChange) = rememberPreference(
        key = PlaylistCardBackgroundDisabledIdsKey,
        defaultValue = emptySet(),
    )
    val (classicInlineLyrics, onClassicInlineLyricsChange) = rememberPreference(
        key = ClassicInlineLyricsKey,
        defaultValue = true,
    )
    val (playlistHeroAnimation, onPlaylistHeroAnimationChange) = rememberPreference(
        key = PlaylistHeroAnimationKey,
        defaultValue = true,
    )
    val (playlistHeroFromCardBg, onPlaylistHeroFromCardBgChange) = rememberPreference(
        key = PlaylistHeroFromCardBgKey,
        defaultValue = false,
    )
    val (slimNav, onSlimNavChange) = rememberPreference(
        key = SlimNavBarKey,
        defaultValue = false,
    )
    val (classicFlushedNavBar, onClassicFlushedNavBarChange) = rememberPreference(
        key = ClassicFlushedNavBarKey,
        defaultValue = false,
    )
    val (topBarSearchButton, onTopBarSearchButtonChange) = rememberPreference(
        key = TopBarSearchButtonKey,
        defaultValue = false,
    )
    val (navBarShowLabels, onNavBarShowLabelsChange) = rememberPreference(
        key = NavBarShowLabelsKey,
        defaultValue = true,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.classic_ui)) },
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
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .padding(innerPadding)
                .windowInsetsPadding(
                    LocalPlayerAwareWindowInsets.current.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                    )
                )
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(4.dp))

            PreferenceGroupTitle(title = stringResource(R.string.classic_ui_library_section))

            SwitchPreference(
                title = { Text(stringResource(R.string.classic_library_list)) },
                description = stringResource(R.string.classic_library_list_desc),
                icon = { Icon(painterResource(R.drawable.library_music), null) },
                checked = !useNewLibraryDesign,
                onCheckedChange = { useClassic -> onUseNewLibraryDesignChange(!useClassic) },
            )

            SwitchPreference(
                title = { Text(stringResource(R.string.playlist_card_bg_global)) },
                description = stringResource(R.string.playlist_card_bg_global_desc),
                icon = { Icon(painterResource(R.drawable.blur_on), null) },
                checked = playlistCardBgEnabled,
                onCheckedChange = onPlaylistCardBgEnabledChange,
            )

            PreferenceEntry(
                title = { Text(stringResource(R.string.playlist_card_bg_reset)) },
                description = if (disabledBgIds.isEmpty()) {
                    stringResource(R.string.playlist_card_bg_reset_desc_empty)
                } else {
                    stringResource(R.string.playlist_card_bg_reset_desc_count, disabledBgIds.size)
                },
                icon = { Icon(painterResource(R.drawable.sync), null) },
                onClick = {
                    onDisabledBgIdsChange(emptySet())
                    Toast.makeText(
                        context,
                        context.getString(R.string.playlist_card_bg_reset_done),
                        Toast.LENGTH_SHORT,
                    ).show()
                },
            )

            SwitchPreference(
                title = { Text(stringResource(R.string.classic_inline_lyrics)) },
                description = stringResource(R.string.classic_inline_lyrics_desc),
                icon = { Icon(painterResource(R.drawable.lyrics), null) },
                checked = classicInlineLyrics,
                onCheckedChange = onClassicInlineLyricsChange,
            )

            SwitchPreference(
                title = { Text(stringResource(R.string.playlist_hero_animation)) },
                description = stringResource(R.string.playlist_hero_animation_desc),
                icon = { Icon(painterResource(R.drawable.style), null) },
                checked = playlistHeroAnimation,
                onCheckedChange = onPlaylistHeroAnimationChange,
            )

            SwitchPreference(
                title = { Text(stringResource(R.string.playlist_hero_from_card_bg)) },
                description = stringResource(R.string.playlist_hero_from_card_bg_desc),
                icon = { Icon(painterResource(R.drawable.blur_on), null) },
                checked = playlistHeroFromCardBg,
                onCheckedChange = onPlaylistHeroFromCardBgChange,
            )

            PreferenceGroupTitle(title = stringResource(R.string.classic_ui_navbar_section))

            SwitchPreference(
                title = { Text(stringResource(R.string.classic_flushed_navbar)) },
                description = stringResource(R.string.classic_flushed_navbar_desc),
                icon = { Icon(painterResource(R.drawable.nav_bar), null) },
                checked = classicFlushedNavBar,
                onCheckedChange = onClassicFlushedNavBarChange,
            )

            SwitchPreference(
                title = { Text(stringResource(R.string.top_bar_search_button)) },
                description = stringResource(R.string.top_bar_search_button_desc),
                icon = { Icon(painterResource(R.drawable.search), null) },
                checked = topBarSearchButton,
                onCheckedChange = onTopBarSearchButtonChange,
            )

            SwitchPreference(
                title = { Text(stringResource(R.string.nav_bar_show_labels)) },
                description = stringResource(R.string.nav_bar_show_labels_desc),
                icon = { Icon(painterResource(R.drawable.nav_bar), null) },
                checked = navBarShowLabels,
                onCheckedChange = onNavBarShowLabelsChange,
            )

            SwitchPreference(
                title = { Text(stringResource(R.string.slim_navbar)) },
                description = stringResource(R.string.classic_slim_navbar_desc),
                icon = { Icon(painterResource(R.drawable.blur_on), null) },
                checked = slimNav,
                onCheckedChange = onSlimNavChange,
            )
        }
    }
}
