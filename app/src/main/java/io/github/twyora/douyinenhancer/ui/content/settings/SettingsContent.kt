package io.github.twyora.douyinenhancer.ui.content.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.twyora.douyinenhancer.R
import io.github.twyora.douyinenhancer.ui.components.PreferenceCategory
import io.github.twyora.douyinenhancer.ui.components.PreferenceItem
import io.github.twyora.douyinenhancer.ui.components.SwitchPreferenceItem

@Composable
fun SettingsContent(state: SettingsContentConfig, actions: SettingsContentActions, modifier: Modifier = Modifier) {
    LazyColumn(modifier) {
        item {
            SettingsContentSaveSection(state.saveState, actions.saveActions)
        }
        item {
            SettingsContentFeedSection(state.feedState, actions.feedActions)
        }
        item {
            SettingsContentUiSection(state.uiState, actions.uiActions)
        }
        item {
            SettingsContentConfigSection(actions.configActions)
        }
        item {
            SettingsContentModuleSection(state.moduleState, actions.moduleActions)
        }
    }
}

@Composable
fun SettingsContentSaveSection(
    saveState: SettingsContentSaveConfig,
    saveActions: SettingsContentSaveActions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        PreferenceCategory(stringResource(R.string.pref_category_save))

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_comment_image_title),
            summary = stringResource(R.string.pref_comment_image_summary),
            checked = saveState.purifyCommentImage
        ) {
            saveActions.onPurifyCommentImageChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_comment_emoji_title),
            summary = stringResource(R.string.pref_comment_emoji_summary),
            checked = saveState.unlockCommentEmoji
        ) {
            saveActions.onUnlockCommentEmojiChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_comment_audio_title),
            summary = stringResource(R.string.pref_comment_audio_summary),
            checked = saveState.downloadCommentAudio
        ) {
            saveActions.onDownloadCommentAudioChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_video_remove_watermark_title),
            summary = stringResource(R.string.pref_feed_video_remove_watermark_summary),
            checked = saveState.removeVideoWatermark
        ) {
            saveActions.onRemoveVideoWatermarkChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_download_bypass_title),
            summary = stringResource(R.string.pref_feed_download_bypass_summary),
            checked = saveState.bypassVideoDownload
        ) {
            saveActions.onBypassVideoDownloadChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_multi_image_remove_watermark_title),
            summary = stringResource(R.string.pref_feed_multi_image_remove_watermark_summary),
            checked = saveState.removeMultiImageWatermark
        ) {
            saveActions.onRemoveMultiImageWatermarkChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_save_unfilter_today_pub_download_title),
            summary = stringResource(R.string.pref_save_unfilter_today_pub_download_summary),
            checked = saveState.unfilterTodayPubDownload
        ) {
            saveActions.onUnfilterTodayPubDownloadChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_save_preserve_offline_cache_title),
            summary = stringResource(R.string.pref_save_preserve_offline_cache_summary),
            checked = saveState.preserveOfflineCache
        ) {
            saveActions.onPreserveOfflineCacheChange(it)
        }

        OfflineCacheCountPreferenceItem(
            limit = saveState.offlineCacheCountLimit,
            onLimitChange = {
                saveActions.onOfflineCacheCountLimitChange(it)
            }
        )
    }
}

@Composable
fun SettingsContentFeedSection(
    feedState: SettingsContentFeedConfig,
    feedActions: SettingsContentFeedActions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        PreferenceCategory(stringResource(R.string.pref_category_feed))

        PreferenceItem(
            title = stringResource(R.string.recommended_feed_filter_dialog_title)
        ) {
            feedActions.onNavigateToRecommendedFeedFilter()
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_disable_double_tap_digg_title),
            summary = stringResource(R.string.pref_feed_disable_double_tap_digg_summary),
            checked = feedState.disableDoubleTapDigg
        ) {
            feedActions.onDisableDoubleTapDiggChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_double_tap_open_comment_title),
            summary = stringResource(R.string.pref_feed_double_tap_open_comment_summary),
            checked = feedState.doubleTapOpenComment
        ) {
            feedActions.onDoubleTabOpenCommentChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_bypass_listen_aweme_restriction_title),
            summary = stringResource(R.string.pref_feed_bypass_listen_aweme_restriction_summary),
            checked = feedState.bypassListenAweme
        ) {
            feedActions.onBypassListenAwemeChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_preserve_aweme_revision_title),
            summary = stringResource(R.string.pref_feed_preserve_aweme_revision_summary),
            checked = feedState.preserveAwemeRevision
        ) {
            feedActions.onPreserveAwemeRevisionChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_force_progress_seek_bar_visible_title),
            summary = stringResource(R.string.pref_feed_force_progress_seek_bar_visible_summary),
            checked = feedState.forceProgressSeekBarVisible
        ) {
            feedActions.onForceProgressSeekBarVisibleChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_force_desc_time_visible_title),
            summary = stringResource(R.string.pref_feed_force_desc_time_visible_summary),
            checked = feedState.forceDescTimeVisible
        ) {
            feedActions.onForceDescTimeVisibleChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_refine_ip_attribution_title),
            summary = stringResource(R.string.pref_feed_refine_ip_attribution_summary),
            checked = feedState.refineIpAttribution
        ) {
            feedActions.onRefineIpAttributionChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_purify_share_link_title),
            summary = stringResource(R.string.pref_feed_purify_share_link_summary),
            checked = feedState.purifyShareLink
        ) {
            feedActions.onPurifyShareLinkChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_block_auto_replay_title),
            summary = stringResource(R.string.pref_feed_block_auto_replay_summary),
            checked = feedState.blockAutoReplay
        ) {
            feedActions.onBlockAutoReplayChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_toggle_autoplay_title),
            summary = stringResource(R.string.pref_toggle_autoplay_summary),
            checked = feedState.toggleAutoPlay
        ) {
            feedActions.onToggleAutoPlayChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_block_resume_playback_title),
            summary = stringResource(R.string.pref_feed_block_resume_playback_summary),
            checked = feedState.blockAutoResumePlayback
        ) {
            feedActions.onBlockResumePlaybackChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_keep_inherited_speed_title),
            summary = stringResource(R.string.pref_feed_keep_inherited_speed_summary),
            checked = feedState.keepInheritedSpeed
        ) {
            feedActions.onKeepInheritedSpeedChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_block_story_turn_profile_title),
            summary = stringResource(R.string.pref_feed_block_story_turn_profile_summary),
            checked = feedState.blockStoryTurnProfile
        ) {
            feedActions.onBlockStoryTurnProfileChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_feed_block_live_turn_profile_title),
            summary = stringResource(R.string.pref_feed_block_live_turn_profile_summary),
            checked = feedState.blockLiveTurnProfile
        ) {
            feedActions.onBlockLiveTurnProfileChange(it)
        }
    }
}

@Composable
fun SettingsContentUiSection(uiState: SettingsContentUiConfig, uiActions: SettingsContentUiActions, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        PreferenceCategory(stringResource(R.string.pref_category_ui))

        PreferenceItem(
            title = stringResource(R.string.playback_component_block_dialog_title),
            summary = stringResource(R.string.playback_component_block_dialog_summary)
        ) {
            uiActions.onNavigateToPlaybackComponent()
        }

        PreferenceItem(
            title = stringResource(R.string.bottom_tab_block_dialog_title),
            summary = stringResource(R.string.home_tab_block_summary)
        ) {
            uiActions.onNavigateToHomeTab()
        }

        PreferenceItem(
            title = stringResource(R.string.home_top_corner_entrance_dialog_title),
            summary = stringResource(R.string.home_top_corner_entrance_dialog_summary)
        ) {
            uiActions.onNavigateToHomeTopCornerEntrance()
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_ui_keep_danmaku_visible_title),
            summary = stringResource(R.string.pref_ui_keep_danmaku_visible_summary),
            checked = uiState.keepDanmakuVisible
        ) {
            uiActions.onKeepDanmakuVisibleChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_ui_hide_follow_button_title),
            summary = stringResource(R.string.pref_ui_hide_follow_button_summary),
            checked = uiState.hideFollowButton
        ) {
            uiActions.onHideFollowButtonChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_ui_keep_clean_mode_title),
            summary = stringResource(R.string.pref_ui_keep_clean_mode_summary),
            checked = uiState.keepCleanMode
        ) {
            uiActions.onKeepCleanModeChange(it)
        }

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_ui_immersive_bottom_bar_title),
            summary = stringResource(R.string.pref_ui_immersive_bottom_bar_summary),
            checked = uiState.immersiveBottomBar
        ) {
            uiActions.onImmersiveBottomBarChange(it)
        }
    }
}

@Composable
fun SettingsContentConfigSection(configActions: SettingsContentConfigActions, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        PreferenceCategory(stringResource(R.string.pref_category_backup))

        PreferenceItem(
            title = stringResource(R.string.pref_backup_export_title)
        ) {
            configActions.onExportConfig()
        }

        PreferenceItem(
            title = stringResource(R.string.pref_backup_import_title)
        ) {
            configActions.onImportConfig()
        }
    }
}

@Composable
fun SettingsContentModuleSection(
    moduleState: SettingsContentModuleConfig,
    moduleActions: SettingsContentModuleActions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (moduleState.hiddenFeature) {
            PreferenceCategory(stringResource(R.string.pref_category_misc))

            SwitchPreferenceItem(
                title = stringResource(R.string.pref_misc_enable_hidden_features_title),
                summary = stringResource(R.string.pref_misc_enable_hidden_features_summary),
                checked = true
            ) {
                moduleActions.onHiddenFeatureChange(it)
            }
        }

        PreferenceCategory(stringResource(R.string.pref_category_module))

        SwitchPreferenceItem(
            title = stringResource(R.string.pref_module_disable_verbose_logs_title),
            summary = stringResource(R.string.pref_module_disable_verbose_logs_summary),
            checked = moduleState.disableVerbose
        ) {
            moduleActions.onDisableVerboseChange(it)
        }

        PreferenceItem(
            title = stringResource(R.string.pref_module_invalid_hook_info_title),
            summary = stringResource(R.string.pref_module_invalid_hook_info_summary)
        ) {
            moduleActions.onResetMapping()
        }

        PreferenceItem(
            title = stringResource(R.string.pref_module_load_custom_hook_info_title),
            summary = stringResource(R.string.pref_module_load_custom_hook_info_summary)
        ) {
            moduleActions.onLoadCustomMapping()
        }

        PreferenceItem(
            title = stringResource(R.string.pref_module_reset_custom_hook_info_title),
            summary = stringResource(R.string.pref_module_reset_custom_hook_info_summary)
        ) {
            moduleActions.onClearCustomMapping()
        }
    }
}

@Composable
private fun OfflineCacheCountPreferenceItem(limit: Int, onLimitChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    var showEditorDialog by remember {
        mutableStateOf(false)
    }

    PreferenceItem(
        title = stringResource(R.string.pref_save_unlimited_offline_cache_count_title),
        modifier = modifier,
        onClick = {
            showEditorDialog = true
        }
    )

    if (showEditorDialog) {
        var draftLimit by remember {
            mutableStateOf(limit.toString())
        }

        AlertDialog(
            onDismissRequest = {
                showEditorDialog = false
            },
            title = {
                Text(text = stringResource(R.string.pref_save_unlimited_offline_cache_count_title))
            },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.pref_save_unlimited_offline_cache_count_hint),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = draftLimit,
                        onValueChange = {
                            draftLimit = it
                        },
                        modifier = Modifier.padding(top = 8.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        draftLimit.toIntOrNull()?.let {
                            onLimitChange(it)
                            showEditorDialog = false
                        }
                    }
                ) {
                    Text(text = stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEditorDialog = false
                    }
                ) {
                    Text(text = stringResource(android.R.string.cancel))
                }
            }
        )
    }
}

@Preview(locale = "zh")
@Composable
fun SettingsContentPreview() {
    SettingsContent(
        state = SettingsContentConfig(
            SettingsContentSaveConfig(
                purifyCommentImage = false,
                unlockCommentEmoji = false,
                downloadCommentAudio = false,
                removeVideoWatermark = false,
                bypassVideoDownload = false,
                removeMultiImageWatermark = false,
                unfilterTodayPubDownload = false,
                preserveOfflineCache = false,
                offlineCacheCountLimit = 0
            ),
            SettingsContentFeedConfig(
                disableDoubleTapDigg = false,
                doubleTapOpenComment = false,
                bypassListenAweme = false,
                preserveAwemeRevision = false,
                forceProgressSeekBarVisible = false,
                forceDescTimeVisible = false,
                refineIpAttribution = false,
                purifyShareLink = false,
                blockAutoReplay = false,
                toggleAutoPlay = false,
                blockAutoResumePlayback = false,
                keepInheritedSpeed = false,
                blockStoryTurnProfile = false,
                blockLiveTurnProfile = false
            ),
            SettingsContentUiConfig(
                keepDanmakuVisible = false,
                hideFollowButton = false,
                keepCleanMode = false,
                immersiveBottomBar = false
            ),
            SettingsContentModuleConfig(hiddenFeature = false, disableVerbose = false)
        ),
        actions = SettingsContentActions(
            saveActions = SettingsContentSaveActions(
                onPurifyCommentImageChange = {},
                onUnlockCommentEmojiChange = {},
                onDownloadCommentAudioChange = {},
                onRemoveVideoWatermarkChange = {},
                onBypassVideoDownloadChange = {},
                onRemoveMultiImageWatermarkChange = {},
                onUnfilterTodayPubDownloadChange = {},
                onPreserveOfflineCacheChange = {},
                onOfflineCacheCountLimitChange = {}
            ),
            feedActions = SettingsContentFeedActions(
                onNavigateToRecommendedFeedFilter = {},
                onDisableDoubleTapDiggChange = {},
                onDoubleTabOpenCommentChange = {},
                onBypassListenAwemeChange = {},
                onPreserveAwemeRevisionChange = {},
                onForceProgressSeekBarVisibleChange = {},
                onForceDescTimeVisibleChange = {},
                onRefineIpAttributionChange = {},
                onPurifyShareLinkChange = {},
                onBlockAutoReplayChange = {},
                onToggleAutoPlayChange = {},
                onBlockResumePlaybackChange = {},
                onKeepInheritedSpeedChange = {},
                onBlockStoryTurnProfileChange = {},
                onBlockLiveTurnProfileChange = {}
            ),
            uiActions = SettingsContentUiActions(
                onNavigateToPlaybackComponent = {},
                onNavigateToHomeTab = {},
                onNavigateToHomeTopCornerEntrance = {},
                onKeepDanmakuVisibleChange = {},
                onHideFollowButtonChange = {},
                onKeepCleanModeChange = {},
                onImmersiveBottomBarChange = {}
            ),
            configActions = SettingsContentConfigActions(
                onExportConfig = {},
                onImportConfig = {}
            ),
            moduleActions = SettingsContentModuleActions(
                onHiddenFeatureChange = {},
                onDisableVerboseChange = {},
                onResetMapping = {},
                onLoadCustomMapping = {},
                onClearCustomMapping = {}
            )
        )
    )
}
