package com.klaver.commons.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * The original customization screen (multiple themes, free color picker, font, icon size and color) no longer exists.
 * The class stays declared in the manifests of the apps and redirects to Settings › Appearance
 * ([AppearanceActivity]).
 */
@Deprecated("Ardoise : remplacée par AppearanceActivity (thème et couleur d'accent).")
class CustomizationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(this, AppearanceActivity::class.java))
        finish()
    }
}
