package com.klaver.commons.samples

import android.content.Context
import com.github.ajalt.reprint.core.Reprint
import com.klaver.commons.KlaverApp
import com.klaver.commons.credits.CreditsComponent
import com.klaver.commons.credits.CreditsInfo
import com.klaver.commons.credits.CreditsLicense
import com.klaver.commons.credits.CreditsProvider

class App : KlaverApp(), CreditsProvider {
    override fun onCreate() {
        super.onCreate()
        Reprint.initialize(this)
    }

    // Sample of « Crédits et licences » (CreditsActivity): texts left out (no asset in the samples)
    override fun credits(context: Context): CreditsInfo {
        val gpl = CreditsLicense("GNU General Public License v3.0", textAsset = null)
        val apache = CreditsLicense("Apache License 2.0", textAsset = null)
        return CreditsInfo(
            appName = getString(R.string.commons_app_name),
            copyright = "Copyright © 2026 the authors of Commons",
            origin = "A fork of Fossify Commons.",
            license = gpl,
            components = listOf(
                CreditsComponent("fossify-commons", "Fossify Commons", "Fossify", "https://github.com/FossifyOrg/Commons", listOf(gpl)),
                CreditsComponent(
                    "figtree", "Figtree", "The Figtree Project Authors", "https://github.com/erikdkennedy/figtree",
                    listOf(CreditsLicense("SIL Open Font License 1.1", textAsset = null)),
                ),
                CreditsComponent("material-symbols", "Material Symbols", "Google", "https://github.com/google/material-design-icons", listOf(apache)),
            ),
        )
    }
}
