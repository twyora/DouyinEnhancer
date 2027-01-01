package io.github.twyora.douyinenhancer.ui.content.settings.visiblity.home.tab

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.twyora.douyinenhancer.R
import io.github.twyora.douyinenhancer.ui.components.PreferenceCategory
import io.github.twyora.douyinenhancer.ui.components.SwitchPreferenceItem

@Composable
fun HomeTabVisibilityContent(config: HomeTabVisibilityConfig, actions: HomeTabVisibilityActions, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        item {
            PreferenceCategory(stringResource(R.string.top_tab_category))
        }
        item {
            SwitchPreferenceItem(
                title = stringResource(R.string.top_tab_main_switch_title),
                summary = stringResource(R.string.top_tab_main_switch_summary),
                checked = config.top.mainSwitch
            ) {
                actions.top.onMainSwitchChange(it)
            }
        }
        items(
            config.top.switches,
            key = {
                it.key
            }
        ) { item ->
            SwitchPreferenceItem(
                title = stringResource(item.title),
                checked = item.checked
            ) {
                actions.top.onSwitchChange(item.key, it)
            }
        }
        item {
            PreferenceCategory(stringResource(R.string.bottom_tab_category))
        }
        item {
            SwitchPreferenceItem(
                title = stringResource(R.string.bottom_tab_main_switch_title),
                summary = stringResource(R.string.bottom_tab_main_switch_summary),
                checked = config.bottom.mainSwitch
            ) {
                actions.bottom.onMainSwitchChange(it)
            }
        }
        items(
            config.bottom.switches,
            key = {
                it.key
            }
        ) { item ->
            SwitchPreferenceItem(
                title = stringResource(item.title),
                checked = item.checked
            ) {
                actions.bottom.onSwitchChange(item.key, it)
            }
        }
    }
}

@Preview
@Composable
private fun HomeTabVisibilityContentPreview() {
    val homeTopTabVisibilityCatalog: List<HomeTabVisibilityItem> = listOf(
        HomeTabVisibilityItem("top_tab_hide_homepage_hot_container", R.string.top_tab_hide_homepage_hot_container, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_follow", R.string.top_tab_hide_homepage_follow, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_familiar", R.string.top_tab_hide_homepage_familiar, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_mall", R.string.top_tab_hide_homepage_mall, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_groupon", R.string.top_tab_hide_homepage_groupon, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_tablive", R.string.top_tab_hide_homepage_tablive, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_theater", R.string.top_tab_hide_homepage_theater, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_pad_hot", R.string.top_tab_hide_homepage_pad_hot, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_nearby", R.string.top_tab_hide_homepage_nearby, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_hangout", R.string.top_tab_hide_homepage_hangout, false),
        HomeTabVisibilityItem("top_tab_hide_homepage_mediumvideo", R.string.top_tab_hide_homepage_mediumvideo, false)
    )
    val homeBottomTabVisibilityCatalog: List<HomeTabVisibilityItem> = listOf(
        HomeTabVisibilityItem("bottom_tab_hide_homepage_home", R.string.bottom_tab_hide_homepage_home, false),
        HomeTabVisibilityItem("bottom_tab_hide_homepage_mall", R.string.bottom_tab_hide_homepage_mall, false),
        HomeTabVisibilityItem("bottom_tab_hide_homepage_familiar", R.string.bottom_tab_hide_homepage_familiar, false),
        HomeTabVisibilityItem("bottom_tab_hide_homepage_publish", R.string.bottom_tab_hide_homepage_publish, false),
        HomeTabVisibilityItem("bottom_tab_hide_homepage_notification", R.string.bottom_tab_hide_homepage_notification, false),
        HomeTabVisibilityItem("bottom_tab_hide_homepage_profile", R.string.bottom_tab_hide_homepage_profile, false)
    )
    HomeTabVisibilityContent(
        config = HomeTabVisibilityConfig(
            top = HomeTopTabVisibilityConfig(
                mainSwitch = false,
                switches = homeTopTabVisibilityCatalog
            ),
            bottom = HomeBottomTabVisibilityConfig(
                mainSwitch = false,
                switches = homeBottomTabVisibilityCatalog
            )
        ),
        actions = HomeTabVisibilityActions(
            top = HomeTopTabVisibilityActions(
                onMainSwitchChange = {},
                onSwitchChange = { _, _ -> }
            ),
            bottom = HomeBottomTabVisibilityActions(
                onMainSwitchChange = {},
                onSwitchChange = { _, _ -> }
            )
        )
    )
}
