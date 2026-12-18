package com.klaver.commons.credits

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CreditsLoaderTest {
    private val generated = """
        {
          "app": {
            "license": "GPL-3.0-only",
            "text": "credits/app-license.txt",
            "sourceUrl": "https://github.com/klaver-apps/messages",
            "copyright": ["Copyright © 2026 Klaver", "Copyright © 2021–2026 the authors of Fossify Messages"],
            "origin": "Messages is a fork of Fossify Messages."
          },
          "licenses": {
            "Apache-2.0": { "name": "Apache License 2.0", "text": "credits/licenses/Apache-2.0.txt" },
            "GPL-3.0-only": { "name": "GNU General Public License v3.0", "text": "credits/licenses/GPL-3.0-only.txt" }
          },
          "components": [
            {
              "id": "org.fossify.messages",
              "name": "Fossify Messages",
              "author": "Fossify",
              "url": "https://github.com/FossifyOrg/Messages",
              "licenses": ["GPL-3.0-only"],
              "notice": "credits/notices/org.fossify.messages.txt",
              "modules": []
            },
            {
              "id": "androidx.compose.ui",
              "name": "androidx.compose.ui",
              "author": "The Android Open Source Project",
              "url": "https://developer.android.com/jetpack/androidx/releases/compose-ui",
              "licenses": ["Apache-2.0", "Unknown-1.0"],
              "notice": null,
              "modules": ["androidx.compose.ui:ui-android:1.7.6", "androidx.compose.ui:ui-text-android:1.7.6"],
              "extra": "ignored"
            }
          ]
        }
    """.trimIndent()

    @Test
    fun theGeneratedCreditsBecomeTheInfoOfTheScreen() {
        val info = CreditsLoader.parse(generated, appName = "Messages", origin = "")

        assertEquals("Messages", info.appName)
        assertEquals("Copyright © 2026 Klaver\nCopyright © 2021–2026 the authors of Fossify Messages", info.copyright)
        assertEquals("Messages is a fork of Fossify Messages.", info.origin)
        assertEquals(CreditsLicense("GNU General Public License v3.0", "credits/app-license.txt"), info.license)
        assertEquals("https://github.com/klaver-apps/messages", info.sourceUrl)
        assertEquals(listOf("org.fossify.messages", "androidx.compose.ui"), info.components.map { it.id })
        val compose = info.components[1]
        assertEquals(
            listOf(CreditsLicense("Apache License 2.0", "credits/licenses/Apache-2.0.txt"), CreditsLicense("Unknown-1.0", null)),
            compose.licenses,
        )
        assertNull(compose.noticeAsset)
        assertEquals(2, compose.modules.size)
        assertEquals("credits/notices/org.fossify.messages.txt", info.components[0].noticeAsset)
    }

    @Test
    fun theTranslatedOriginOfTheAppWinsOverTheGeneratedOne() {
        val info = CreditsLoader.parse(generated, appName = "Messages", origin = "Messages est un fork de Fossify Messages.")

        assertEquals("Messages est un fork de Fossify Messages.", info.origin)
    }

    @Test
    fun noOriginAtAll() {
        val info = CreditsLoader.parse(
            """{ "app": { "license": "MIT" }, "components": [] }""", appName = "Purr", origin = null
        )

        assertNull(info.origin)
        assertEquals(CreditsLicense("MIT", null), info.license)
        assertEquals("", info.copyright)
    }

    @Test(expected = IllegalStateException::class)
    fun anInvalidFileIsAnError() {
        CreditsLoader.parse("""{ "components": [] }""", appName = "Purr", origin = null)
    }
}
