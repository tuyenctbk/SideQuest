package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SideQuest", appName)
  }

  @Test
  fun `verify 30 locales load formatted and non-formatted strings cleanly`() {
    val baseContext = ApplicationProvider.getApplicationContext<Context>()
    val localeTags = listOf(
      "en", "es", "de", "fr", "it", "pt", "nl", "pl", "sv", "tr",
      "ru", "ar", "hi", "id", "th", "vi", "ja", "ko", "zh-CN", "zh-TW",
      "uk", "cs", "el", "ro", "hu", "da", "fi", "nb", "ms", "bn"
    )
    assertEquals(30, localeTags.size)
    for (tag in localeTags) {
      val locale = java.util.Locale.forLanguageTag(tag)
      val config = android.content.res.Configuration(baseContext.resources.configuration)
      config.setLocale(locale)
      val localizedContext = baseContext.createConfigurationContext(config)

      val appName = localizedContext.getString(R.string.app_name)
      org.junit.Assert.assertTrue("Blank app_name in $tag", appName.isNotBlank())

      val nudge = localizedContext.getString(R.string.quota_soft_nudge_format, 80, 5, "4h 12m")
      val expectedPct = String.format(locale, "%1\$d%%", 80)
      org.junit.Assert.assertTrue("Expected $expectedPct in $tag: $nudge", nudge.contains(expectedPct))
      org.junit.Assert.assertTrue("Expected 4h 12m in $tag: $nudge", nudge.contains("4h 12m"))
      org.junit.Assert.assertFalse("Unexpected double %% in $tag: $nudge", nudge.contains("%%"))

      val adFree = localizedContext.getString(R.string.support_adfree_desc)
      org.junit.Assert.assertTrue(
        "Expected 100% in $tag: $adFree",
        adFree.contains("100%") || adFree.contains("১০০%") || adFree.contains("%100")
      )
      org.junit.Assert.assertFalse("Unexpected 100%% in $tag: $adFree", adFree.contains("%%"))

      val perk = localizedContext.getString(R.string.rank_pathfinder_perk)
      org.junit.Assert.assertTrue("Expected +10% in $tag: $perk", perk.contains("+10%"))

      val tonePreviewCd = localizedContext.getString(R.string.dm_tone_preview_cd_format, "Cozy")
      org.junit.Assert.assertTrue("Expected Cozy in $tag: $tonePreviewCd", tonePreviewCd.contains("Cozy"))
      org.junit.Assert.assertTrue(
        "Blank DM tone/length labels in $tag",
        localizedContext.getString(R.string.dm_tone_cozy).isNotBlank() &&
          localizedContext.getString(R.string.dm_length_concise).isNotBlank()
      )
    }
  }

  @Test
  fun `walkerPreferencesStore persists tone and narration length`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = com.example.model.WalkerPreferencesStore(context)
    val prefs = com.example.model.WalkerPreferences(
      distanceUnit = com.example.model.DistanceUnit.IMPERIAL,
      voiceSpeed = 1.25f,
      hapticsEnabled = false,
      storyTone = com.example.model.DmStoryTone.MYSTERIOUS,
      narrationLength = com.example.model.DmNarrationLength.RICH
    )
    store.save(prefs)
    val reloaded = store.load()
    assertEquals(com.example.model.DistanceUnit.IMPERIAL, reloaded.distanceUnit)
    assertEquals(1.25f, reloaded.voiceSpeed, 0.01f)
    assertEquals(false, reloaded.hapticsEnabled)
    assertEquals(com.example.model.DmStoryTone.MYSTERIOUS, reloaded.storyTone)
    assertEquals(com.example.model.DmNarrationLength.RICH, reloaded.narrationLength)
  }
}
