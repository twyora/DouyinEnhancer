package io.github.twyora.douyinenhancer

import io.github.twyora.douyinenhancer.config.kvstorage.TransientKVStorage
import io.github.twyora.douyinenhancer.config.provider.FeedConfigProvider
import io.github.twyora.douyinenhancer.config.provider.SaveConfigProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatAndPlaybackSettingsTest {
    private val storage = TransientKVStorage("settings")
    private val save = SaveConfigProvider(storage)
    private val feed = FeedConfigProvider(storage)

    @Test
    fun existingSettingsDoNotEnableNewFeatures() {
        save.downloadCommentAudio.value = true
        feed.setBlockAutoReplay(true)
        assertFalse(save.downloadChatAudio.value)
        assertFalse(feed.autoPlayOnStartup.value)
    }

    @Test
    fun playbackSwitchesDisableEachOtherInBothDirections() {
        feed.setBlockAutoReplay(true)
        assertTrue(feed.blockAutoReplay.value)
        feed.setAutoPlayOnStartup(true)
        assertFalse(feed.blockAutoReplay.value)
        assertTrue(feed.autoPlayOnStartup.value)

        feed.setBlockAutoReplay(true)
        val reloaded = FeedConfigProvider(storage)
        assertTrue(reloaded.blockAutoReplay.value)
        assertFalse(reloaded.autoPlayOnStartup.value)
    }

    @Test
    fun disablingEitherSwitchLeavesTheOtherUnchanged() {
        feed.setAutoPlayOnStartup(true)
        feed.setBlockAutoReplay(false)
        assertTrue(feed.autoPlayOnStartup.value)
        feed.setAutoPlayOnStartup(false)
        assertFalse(feed.blockAutoReplay.value)

        feed.setBlockAutoReplay(true)
        feed.setAutoPlayOnStartup(false)
        assertTrue(feed.blockAutoReplay.value)
        feed.setBlockAutoReplay(false)
        assertFalse(feed.autoPlayOnStartup.value)
        assertFalse(feed.blockAutoReplay.value)
    }

    @Test
    fun conflictingBackupKeepsAutoPlayWithoutRevivingBlockReplayLater() {
        storage.putAll(
            mapOf(
                FeedConfigProvider.FEED_BLOCK_AUTO_REPLAY to true,
                FeedConfigProvider.FEED_AUTO_PLAY_ON_STARTUP to true
            )
        )
        feed.resolvePlaybackConflict()
        assertTrue(feed.autoPlayOnStartup.value)
        assertFalse(feed.blockAutoReplay.value)
        feed.setAutoPlayOnStartup(false)
        assertFalse(FeedConfigProvider(storage).blockAutoReplay.value)
    }

    @Test
    fun chatAndPlaybackPersistIndependently() {
        save.downloadChatAudio.value = true
        assertFalse(feed.autoPlayOnStartup.value)
        feed.setAutoPlayOnStartup(true)

        val restored = TransientKVStorage("restored").apply { putAll(storage.getAll()) }
        val restoredSave = SaveConfigProvider(restored)
        val restoredFeed = FeedConfigProvider(restored)
        assertTrue(restoredSave.downloadChatAudio.value)
        assertTrue(restoredFeed.autoPlayOnStartup.value)
        assertFalse(restoredSave.downloadCommentAudio.value)
        assertFalse(restoredFeed.blockAutoReplay.value)

        restoredFeed.setAutoPlayOnStartup(false)
        assertTrue(restoredSave.downloadChatAudio.value)
    }
}
